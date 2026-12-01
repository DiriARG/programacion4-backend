package com.ironempire.controller.usuario;

import com.ironempire.dto.response.usuario.ProfesorConTurnosResponse;
import com.ironempire.service.usuario.ConsultarUsuarioService;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios/profesores/con-turnos")
@RequiredArgsConstructor
public class ConsultarProfesoresConTurnosController {

    private final ConsultarUsuarioService consultarUsuarioService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_GESTION', 'ADMIN_GENERAL')")
    public ResponseEntity<List<ProfesorConTurnosResponse>> consultarProfesoresConTurnos() {

        List<ProfesorConTurnosResponse> response = consultarUsuarioService.consultarProfesoresConTurnos();

        return ResponseEntity.ok(response);
    }
}
