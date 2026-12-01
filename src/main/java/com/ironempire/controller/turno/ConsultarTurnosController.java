package com.ironempire.controller.turno;

import com.ironempire.dto.request.turno.ConsultarTurnosRequest;
import com.ironempire.dto.response.turno.TurnoListadoPageResponse;
import com.ironempire.service.turno.ConsultarTurnoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/turnos")
@RequiredArgsConstructor
public class ConsultarTurnosController {

    private final ConsultarTurnoService consultarTurnoService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_GESTION', 'ADMIN_GENERAL')")
    public ResponseEntity<TurnoListadoPageResponse> consultarTurnos(
            @Valid @ModelAttribute ConsultarTurnosRequest filtros) {

        TurnoListadoPageResponse response = consultarTurnoService.consultarTurnos(filtros);

        return ResponseEntity.ok(response);
    }
}