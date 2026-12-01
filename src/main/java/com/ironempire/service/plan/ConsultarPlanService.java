package com.ironempire.service.plan;

import com.ironempire.dto.request.plan.ConsultarPlanesRequest;
import com.ironempire.dto.response.plan.PlanListadoPageResponse;
import com.ironempire.dto.response.plan.PlanResponse;
import com.ironempire.exception.RecursoNoEncontradoException;
import com.ironempire.mapper.PlanMapper;
import com.ironempire.model.Plan;
import com.ironempire.repository.JpaPlanRepository;
import com.ironempire.specification.PlanSpecification;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultarPlanService {

    private final JpaPlanRepository planRepository;
    private final PlanMapper planMapper;

    @Transactional(readOnly = true)
    public List<PlanResponse> consultarPlanesActivos() {

        // Se recuperan los planes que estén activos.
        List<Plan> planesActivos = planRepository.findByActivoTrue();

        /*
         * Recorre la lista de entidades Plan, transforma cada una en un DTO
         * PlanResponse usando el mapper convertirAResponse, y devuelve una nueva lista
         * con esos resultados.
         */
        return planesActivos.stream()
                .map(planMapper::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PlanListadoPageResponse consultarTodosLosPlanes(ConsultarPlanesRequest filtros) {

        Specification<Plan> specification = PlanSpecification.conFiltros(filtros);

        Sort orden = Sort.by(
                Sort.Order.asc("nombre"),
                Sort.Order.asc("id"));

        Pageable pageable = PageRequest.of(
                filtros.getPage(),
                filtros.getSize(),
                orden);

        Page<Plan> pagina = planRepository.findAll(specification, pageable);

        Page<PlanResponse> paginaResponse = pagina.map(planMapper::convertirAResponse);

        return new PlanListadoPageResponse(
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
    public PlanResponse consultarPlanPorId(Long id) {

        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un plan con el ID: " + id));

        return planMapper.convertirAResponse(plan);
    }

}