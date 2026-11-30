package com.ironempire.controller.usuario;

import com.ironempire.dto.request.usuario.ConsultarUsuariosRequest;
import com.ironempire.dto.response.usuario.UsuarioListadoPageResponse;
import com.ironempire.service.usuario.ConsultarUsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios/alumnos")
@RequiredArgsConstructor
public class ConsultarAlumnosController {

    private final ConsultarUsuarioService consultarUsuarioService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_GESTION', 'ADMIN_GENERAL')")
    public ResponseEntity<UsuarioListadoPageResponse> consultarAlumnos(
            @Valid @ModelAttribute ConsultarUsuariosRequest filtros) {

        UsuarioListadoPageResponse response = consultarUsuarioService.consultarAlumnos(filtros);

        return ResponseEntity.ok(response);
    }
}