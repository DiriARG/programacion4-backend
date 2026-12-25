package com.ironempire.exception;

import org.springframework.security.authentication.BadCredentialsException;

public class ContraseniaActualIncorrectaException extends BadCredentialsException {

    public ContraseniaActualIncorrectaException() {
        super("La contraseña actual ingresada no es correcta.");
    }
}