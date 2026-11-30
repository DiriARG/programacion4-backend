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
@RequestMapping("/api/usuarios/admin-gestion")
@RequiredArgsConstructor
public class ConsultarAdministradoresGestionController {

    private final ConsultarUsuarioService consultarUsuarioService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN_GENERAL')")
    public ResponseEntity<UsuarioListadoPageResponse> consultarAdministradoresGestion(
            @Valid @ModelAttribute ConsultarUsuariosRequest filtros) {

        UsuarioListadoPageResponse response = consultarUsuarioService.consultarAdministradoresGestion(filtros);

        return ResponseEntity.ok(response);
    }
}