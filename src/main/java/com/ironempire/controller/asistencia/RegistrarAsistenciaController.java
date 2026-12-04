package com.ironempire.controller.asistencia;

import com.ironempire.dto.request.asistencia.RegistrarAsistenciasRequest;
import com.ironempire.dto.response.asistencia.AsistenciaResponse;
import com.ironempire.service.asistencia.RegistrarAsistenciaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/asistencias")
@RequiredArgsConstructor
public class RegistrarAsistenciaController {

    private final RegistrarAsistenciaService registrarAsistenciaService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN_GESTION', 'ADMIN_GENERAL', 'PROFESOR')")
    public ResponseEntity<List<AsistenciaResponse>> registrarAsistencias(
            @Valid @RequestBody RegistrarAsistenciasRequest request,
            Principal principal) {

        String email = principal.getName();

        List<AsistenciaResponse> response = registrarAsistenciaService.registrarAsistencias(request, email);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}