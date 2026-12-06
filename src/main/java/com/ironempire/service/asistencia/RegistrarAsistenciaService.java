package com.ironempire.service.asistencia;

import com.ironempire.dto.request.asistencia.RegistrarAsistenciasRequest;
import com.ironempire.dto.response.asistencia.AsistenciaResponse;
import com.ironempire.enums.Rol;
import com.ironempire.exception.RecursoExistenteException;
import com.ironempire.exception.RecursoInvalidoException;
import com.ironempire.exception.RecursoNoEncontradoException;
import com.ironempire.mapper.AsistenciaMapper;
import com.ironempire.model.Asistencia;
import com.ironempire.model.Turno;
import com.ironempire.model.Usuario;
import com.ironempire.repository.JpaAlumnoTurnoRepository;
import com.ironempire.repository.JpaAsistenciaRepository;
import com.ironempire.repository.JpaTurnoRepository;
import com.ironempire.repository.JpaUsuarioRepository;
import com.ironempire.service.usuario.ValidarUsuarioService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RegistrarAsistenciaService {

    private final JpaAsistenciaRepository asistenciaRepository;
    private final JpaUsuarioRepository usuarioRepository;
    private final JpaTurnoRepository turnoRepository;
    private final JpaAlumnoTurnoRepository alumnoTurnoRepository;
    private final ValidarUsuarioService validarUsuarioService;
    private final AsistenciaMapper asistenciaMapper;

    @Transactional
    public List<AsistenciaResponse> registrarAsistencias(RegistrarAsistenciasRequest request, String email) {

        Usuario usuarioAutenticado = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario autenticado."));

        validarAlumnosSinRepetir(request.getAlumnoIds());

        // El turno es opcional: null representa un entrenamiento libre.
        Turno turno = null;

        // Validaciones generales del turno, si se proporciona uno.
        if (request.getTurnoId() != null) {

            turno = turnoRepository.findById(request.getTurnoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No se encontró un turno con el ID: " + request.getTurnoId()));

            if (!turno.getActivo()) {
                throw new RecursoInvalidoException("El turno se encuentra inactivo.");
            }

            /*
             * Si registra un profesor, el turno debe pertenecerle.
             * Los administradores pueden registrar asistencias en cualquier turno.
             */
            if (usuarioAutenticado.getRol() == Rol.PROFESOR
                    && !Objects.equals(
                            turno.getProfesor().getId(),
                            usuarioAutenticado.getId())) {

                throw new RecursoInvalidoException("El turno no pertenece al profesor autenticado.");
            }

            // La fecha debe corresponder al día de la semana del turno.
            if (!correspondeDiaDelTurno(request.getFecha(), turno)) {
                throw new RecursoInvalidoException(
                        "La fecha de asistencia no corresponde al día de la semana del turno.");
            }

            /*
             * La asistencia se permite registrarse desde 30 minutos antes del inicio de la
             * clase hasta la finalización del turno, ambos límites inclusives.
             */
            LocalTime horaMinima = turno.getHoraInicio().minusMinutes(30);

            if (request.getHora().isBefore(horaMinima) || request.getHora().isAfter(turno.getHoraFin())) {

                throw new RecursoInvalidoException(
                        "La hora de asistencia debe encontrarse entre 30 minutos antes del inicio y el fin del turno.");
            }
        }

        /*
         * Se calcula el intervalo correspondiente al minuto de la asistencia. Así se
         * evita duplicados en la misma fecha y hora con precisión de minutos.
         */
        LocalTime horaInicioMinuto = request.getHora().withSecond(0).withNano(0);

        LocalTime horaFinMinuto = horaInicioMinuto.withSecond(59).withNano(999_999_999);

        List<Asistencia> asistenciasAGuardar = new ArrayList<>();

        /*
         * Cada alumno debe cumplir individualmente las siguientes validaciones para
         * registrar su asistencia.
         */
        for (Long alumnoId : request.getAlumnoIds()) {

            Usuario alumno = validarUsuarioService.validarUsuario(
                    alumnoId,
                    Rol.ALUMNO,
                    "alumno");

            String identificacionAlumno = alumno.getNombre()
                    + " " + alumno.getApellido()
                    + " (DNI " + alumno.getDni() + ")";

            // Solo se pueden registrar nuevas asistencias para alumnos activos.
            if (!alumno.getActivo()) {
                throw new RecursoInvalidoException("El alumno " + identificacionAlumno + " se encuentra inactivo.");
            }

            /*
             * Si se seleccionó un turno, cada alumno debe estar inscripto
             * en ese turno.
             */
            if (turno != null
                    && !alumnoTurnoRepository.existsByAlumnoIdAndTurnoId(
                            alumno.getId(),
                            turno.getId())) {

                throw new RecursoInvalidoException(
                        "El alumno " + identificacionAlumno
                                + " no se encuentra inscripto en el turno indicado.");
            }

            if (asistenciaRepository.existeAsistenciaEnMismoMinuto(
                    alumno.getId(),
                    request.getFecha(),
                    horaInicioMinuto,
                    horaFinMinuto)) {

                throw new RecursoExistenteException(
                        "El alumno " + identificacionAlumno
                                + " ya tiene una asistencia registrada para esa fecha y hora.");
            }

            // Se construye la asistencia con los datos validados.
            Asistencia asistencia = new Asistencia();

            asistencia.setAlumno(alumno);
            asistencia.setTurno(turno);
            asistencia.setRegistradoPor(usuarioAutenticado);
            asistencia.setFecha(request.getFecha());
            asistencia.setHora(request.getHora());

            asistenciasAGuardar.add(asistencia);
        }

        /*
         * Se guardan todas las asistencias individuales en una única operación una vez
         * que todos los alumnos superaron las validaciones.
         */
        List<Asistencia> asistenciasGuardadas = asistenciaRepository.saveAll(asistenciasAGuardar);

        return asistenciasGuardadas.stream()
                .map(asistenciaMapper::convertirAResponse)
                .toList();
    }

    private void validarAlumnosSinRepetir(List<Long> alumnoIds) {

        Set<Long> idsUnicos = new HashSet<>(alumnoIds);

        if (idsUnicos.size() != alumnoIds.size()) {
            throw new RecursoInvalidoException("No se puede seleccionar el mismo alumno más de una vez.");
        }
    }

    /*
     * Valida si el día de la semana de la fecha ingresada coincide con el día
     * programado para el turno.
     */
    private boolean correspondeDiaDelTurno(LocalDate fecha, Turno turno) {

        // Obtiene el nombre completo del día de la semana en español Argentina.
        String diaFecha = fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-AR"));

        String diaFechaNormalizado = normalizarDia(diaFecha);
        String diaTurnoNormalizado = normalizarDia(turno.getDiaSemana().name());

        return diaFechaNormalizado.equals(diaTurnoNormalizado);
    }

    /*
     * Normaliza el nombre del día, eliminando las marcas diacríticas (como las
     * tildes) y convirtiéndolo a mayúsculas.
     */
    private String normalizarDia(String dia) {
        return Normalizer
                .normalize(dia, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
    }
}