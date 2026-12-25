package com.ironempire.controller.autenticacion;

import com.ironempire.dto.request.autenticacion.CambiarContraseniaRequest;
import com.ironempire.service.autenticacion.CambiarContraseniaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/cambiar-contrasenia")
@RequiredArgsConstructor
public class CambiarContraseniaController {

    private final CambiarContraseniaService cambiarContraseniaService;

    @PatchMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> cambiarContrasenia(
            @Valid @RequestBody CambiarContraseniaRequest request, Principal principal) {

        String email = principal.getName();

        cambiarContraseniaService.cambiarContrasenia(request, email);

        return ResponseEntity.noContent().build();
    }
}
