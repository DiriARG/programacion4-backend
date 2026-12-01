package com.ironempire.service.turno;

import com.ironempire.dto.request.turno.ConsultarTurnosRequest;
import com.ironempire.dto.response.turno.AlumnoInscriptoResponse;
import com.ironempire.dto.response.turno.TurnoListadoPageResponse;
import com.ironempire.dto.response.turno.TurnoListadoResponse;
import com.ironempire.dto.response.turno.TurnoResponse;
import com.ironempire.exception.RecursoNoEncontradoException;
import com.ironempire.mapper.TurnoMapper;
import com.ironempire.model.AlumnoTurno;
import com.ironempire.model.Turno;
import com.ironempire.repository.JpaAlumnoTurnoRepository;
import com.ironempire.repository.JpaTurnoRepository;
import com.ironempire.specification.TurnoSpecification;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultarTurnoService {

    private final JpaTurnoRepository turnoRepository;
    private final JpaAlumnoTurnoRepository alumnoTurnoRepository;
    private final TurnoMapper turnoMapper;

    @Transactional(readOnly = true)
    public TurnoListadoPageResponse consultarTurnos(ConsultarTurnosRequest filtros) {
        /*
         * Se combinan los filtros solicitados con el ordenamiento personalizado.
         * El orden por día de la semana se hace en TurnoSpecification porque requiere
         * una expresión CASE (no se puede realizar con un Sort, ordena el enum
         * alfabéticamente) que asigna un valor numérico a cada dia, permitiendo
         * respetar el orden natural de la semana.
         */
        Specification<Turno> specification = TurnoSpecification.conFiltros(filtros)
                .and(TurnoSpecification.ordenarPorDiaNatural());

        Pageable pageable = PageRequest.of(
                filtros.getPage(),
                filtros.getSize());

        Page<Turno> pagina = turnoRepository.findAll(specification, pageable);

        Page<TurnoListadoResponse> paginaResponse = pagina.map(turnoMapper::convertirAListadoResponse);

        return new TurnoListadoPageResponse(
                paginaResponse.getContent(),
                paginaResponse.getNumber(),
                paginaResponse.getSize(),
                paginaResponse.getTotalElements(),
                paginaResponse.getTotalPages(),
                paginaResponse.isFirst(),
                paginaResponse.isLast(),
                paginaResponse.isEmpty());
    }

    @Transactional(readOnly = true)
    public TurnoResponse consultarTurno(Long id) {

        Turno turno = turnoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró un turno con el ID: " + id));

        // Busca las inscripciones correspondientes a un turno.
        List<AlumnoInscriptoResponse> alumnos = alumnoTurnoRepository.findByTurnoId(id)
                .stream()
                // Obtiene el Usuario (alumno) de cada relación ALUMNO_TURNO.
                .map(AlumnoTurno::getAlumno)
                // Convierte cada Usuario en el DTO del alumno inscripto.
                .map(alumno -> new AlumnoInscriptoResponse(
                        alumno.getId(),
                        alumno.getNombre(),
                        alumno.getApellido(),
                        alumno.getDni()))
                // Junta todos los DTO en una lista.
                .toList();

        // Combina la información del turno con sus alumnos para construir el detalle.
        return turnoMapper.convertirAResponse(turno, alumnos);
    }
}