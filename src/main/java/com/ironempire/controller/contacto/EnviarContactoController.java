package com.ironempire.controller.contacto;

import com.ironempire.dto.request.contacto.EnviarContactoRequest;
import com.ironempire.service.contacto.EnviarContactoService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contacto")
@RequiredArgsConstructor
public class EnviarContactoController {

    private final EnviarContactoService enviarContactoService;

    @PostMapping
    public ResponseEntity<Void> enviarContacto(
            @Valid @RequestBody EnviarContactoRequest request) {

        enviarContactoService.enviarContacto(request);

        /*
         * Se devuelve un HTTP 204 (No content) porque el correo se envió correctamente
         * y no es necesario devolver contenido al front.
         */
        return ResponseEntity.noContent().build();
    }
}