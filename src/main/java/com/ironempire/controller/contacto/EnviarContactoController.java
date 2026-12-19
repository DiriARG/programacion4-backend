package com.ironempire.controller.contacto;

import com.ironempire.dto.request.contacto.EnviarContactoRequest;
import com.ironempire.service.contacto.EnviarContactoService;
import com.ironempire.service.contacto.LimitarEnviosContactoService;

import jakarta.servlet.http.HttpServletRequest;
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
    private final LimitarEnviosContactoService limitarEnviosContactoService;

    @PostMapping
    public ResponseEntity<Void> enviarContacto(
            @Valid @RequestBody EnviarContactoRequest request,
            HttpServletRequest httpRequest) {

        /*
         * HttpServletRequest contiene los datos de la petición HTTP entrante
         * (IP de origen, cabeceras, rutas, etc.). Acá se utiliza únicamente para
         * extraer la dirección IP del cliente con "getRemoteAddr()".
         */
        String direccionIp = httpRequest.getRemoteAddr();

        /*
         * Se le pasa la IP al servicio.
         * Si hay tokens, "verificarLimite" consume 1 y sigue su camino pasando a
         * enviarContacto.
         * Si no hay tokens, "verificarLimite" lanza "LimiteEnvioContactoException" y se
         * corta la ejecución del controller.
         */
        limitarEnviosContactoService.verificarLimite(direccionIp);

        enviarContactoService.enviarContacto(request);

        /*
         * Se devuelve un HTTP 204 (No Content) porque el correo se envió correctamente
         * y no es necesario devolver contenido al front.
         */
        return ResponseEntity.noContent().build();
    }
}