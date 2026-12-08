package com.ironempire.service.rutina;

import com.ironempire.dto.request.rutina.CrearRutinasRequest;
import com.ironempire.dto.response.rutina.RutinaResponse;
import com.ironempire.enums.Rol;
import com.ironempire.exception.RecursoInvalidoException;
import com.ironempire.exception.RecursoNoEncontradoException;
import com.ironempire.mapper.RutinaMapper;
import com.ironempire.model.Ejercicio;
import com.ironempire.model.Rutina;
import com.ironempire.model.RutinaEjercicio;
import com.ironempire.model.Usuario;
import com.ironempire.repository.JpaEjercicioRepository;
import com.ironempire.repository.JpaRutinaEjercicioRepository;
import com.ironempire.repository.JpaRutinaRepository;
import com.ironempire.repository.JpaUsuarioRepository;
import com.ironempire.service.usuario.ValidarUsuarioService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CrearRutinaService {

    private final JpaUsuarioRepository usuarioRepository;
    private final JpaRutinaRepository rutinaRepository;
    private final JpaEjercicioRepository ejercicioRepository;
    private final JpaRutinaEjercicioRepository rutinaEjercicioRepository;
    private final ValidarUsuarioService validarUsuarioService;
    private final RutinaMapper rutinaMapper;

    @Transactional
    public List<RutinaResponse> crearRutinas(CrearRutinasRequest request, String email) {

        Usuario profesor = usuarioRepository.findByEmail(email)
                .orElseThrow(
                        () -> new RecursoNoEncontradoException("No se encontró el perfil del profesor autenticado."));

        if (profesor.getRol() != Rol.PROFESOR) {
            throw new RecursoInvalidoException("El usuario autenticado no es un profesor.");
        }

        validarAlumnosSinRepetir(request.getAlumnoIds());

        /*
         * Se valida que todos los alumnos seleccionados existan, tengan el rol ALUMNO y
         * se encuentren activos.
         */
        List<Usuario> alumnos = new ArrayList<>();

        for (Long alumnoId : request.getAlumnoIds()) {

            Usuario alumno = validarUsuarioService.validarUsuario(
                    alumnoId,
                    Rol.ALUMNO,
                    "alumno");

            if (!Boolean.TRUE.equals(alumno.getActivo())) {

                String identificacionAlumno = alumno.getNombre()
                        + " " + alumno.getApellido()
                        + " (DNI " + alumno.getDni() + ")";

                throw new RecursoInvalidoException(
                        "No se puede crear una rutina para el alumno "
                                + identificacionAlumno
                                + " porque se encuentra inactivo.");
            }

            alumnos.add(alumno);
        }

        // Se obtienen los IDs de los ejercicios solicitados en el request.
        List<Long> ejercicioIds = request.getEjercicios().stream()
                .map(ejercicio -> ejercicio.getEjercicioId())
                /*
                 * Se elimina los IDs repetidos de la lista (1 mismo ejercicio en dos días
                 * diferentes).
                 */
                .distinct()
                .toList();

        // Recupera del catálogo los ejercicios cuyos IDs se solicitaron.
        Map<Long, Ejercicio> ejerciciosPorId = ejercicioRepository
                .findAllById(ejercicioIds)
                // Permite procesar cada ejercicio recuperado individualmente.
                .stream()
                // Acumula los resultados del stream y construye un Map (clave-valor).
                .collect(Collectors.toMap(
                        // Se utiliza el ID del ejercicio como clave del Map.
                        ejercicio -> ejercicio.getId(),
                        // Utiliza el propio objeto Ejercicio como valor del Map.
                        Function.identity()));

        // Se revisa cada ID de ejercicioIds uno por uno para validar que exista y esté
        // activo.
        for (Long ejercicioId : ejercicioIds) {

            Ejercicio ejercicio = ejerciciosPorId.get(ejercicioId);

            if (ejercicio == null) {
                throw new RecursoNoEncontradoException(
                        "No se encontró un ejercicio con el ID: " + ejercicioId);
            }

            if (!Boolean.TRUE.equals(ejercicio.getActivo())) {
                throw new RecursoInvalidoException(
                        "El ejercicio con ID " + ejercicioId
                                + " está inactivo y no puede incorporarse a una rutina.");
            }
        }

        // Se crea una rutina independiente para cada alumno.
        List<RutinaResponse> respuestas = new ArrayList<>();

        for (Usuario alumno : alumnos) {

            /*
             * Desactiva la rutina anterior para conservar una única rutina activa. El
             * método del repositorio devuelve un Optional por lo tanto se puede o no
             * encontrar una rutina activa, si no encuentra no hace nada y el service
             * continúa.
             */
            rutinaRepository.findByAlumnoIdAndActivaTrue(alumno.getId())
                    .ifPresent(rutinaActiva -> {
                        rutinaActiva.setActiva(false);
                        rutinaRepository.save(rutinaActiva);
                    });

            Rutina nuevaRutina = new Rutina();
            nuevaRutina.setAlumno(alumno);
            nuevaRutina.setProfesor(profesor);
            nuevaRutina.setNombre(request.getNombre());
            nuevaRutina.setFechaCreacion(LocalDate.now());
            nuevaRutina.setActiva(true);

            Rutina rutinaGuardada = rutinaRepository.save(nuevaRutina);

            /*
             * Construye una asociación RutinaEjercicio por cada ejercicio recibido en la
             * petición.
             */
            List<RutinaEjercicio> asociaciones = request.getEjercicios()
                    .stream()
                    .map(ejercicioRequest -> {

                        RutinaEjercicio asociacion = new RutinaEjercicio();

                        asociacion.setRutina(rutinaGuardada);
                        asociacion.setEjercicio(ejerciciosPorId.get(ejercicioRequest.getEjercicioId()));
                        asociacion.setSeries(ejercicioRequest.getSeries());
                        asociacion.setRepeticiones(ejercicioRequest.getRepeticiones());
                        asociacion.setPeso(ejercicioRequest.getPeso());
                        asociacion.setDiaSemana(ejercicioRequest.getDiaSemana());
                        asociacion.setOrden(ejercicioRequest.getOrden());

                        return asociacion;
                    })
                    .toList();

            List<RutinaEjercicio> asociacionesGuardadas = rutinaEjercicioRepository.saveAll(asociaciones);

            respuestas.add(
                    rutinaMapper.convertirAResponse(
                            rutinaGuardada,
                            asociacionesGuardadas));
        }

        return respuestas;
    }

    private void validarAlumnosSinRepetir(List<Long> alumnoIds) {

        Set<Long> idsUnicos = new HashSet<>(alumnoIds);

        if (idsUnicos.size() != alumnoIds.size()) {
            throw new RecursoInvalidoException("No se puede seleccionar el mismo alumno más de una vez.");
        }
    }
}