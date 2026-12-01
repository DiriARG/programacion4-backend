package com.ironempire.controller.plan;

import com.ironempire.dto.request.plan.ConsultarPlanesRequest;
import com.ironempire.dto.response.plan.PlanListadoPageResponse;
import com.ironempire.service.plan.ConsultarPlanService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/planes")
@RequiredArgsConstructor
public class ConsultarTodosLosPlanesController {

    private final ConsultarPlanService consultarPlanService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN_GENERAL')")
    public ResponseEntity<PlanListadoPageResponse> consultarTodosLosPlanes(
            @Valid @ModelAttribute ConsultarPlanesRequest filtros) {

        PlanListadoPageResponse response = consultarPlanService.consultarTodosLosPlanes(filtros);

        return ResponseEntity.ok(response);
    }
}