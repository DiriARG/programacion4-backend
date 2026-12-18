package com.ironempire.exception;

public class ErrorEnvioCorreoException extends RuntimeException {

    /*
     * Sobrecarga de constructores: Una clase tiene dos o más constructores con el
     * mismo nombre pero con diferentes parámetros.
     * Ambos se usa en "EnviarContactoService": el primero para fallos de
     * configuración y el segundo para envolver un "MailException" conservando su
     * causa.
     */
    public ErrorEnvioCorreoException(String mensaje) {
        super(mensaje);
    }

    public ErrorEnvioCorreoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}