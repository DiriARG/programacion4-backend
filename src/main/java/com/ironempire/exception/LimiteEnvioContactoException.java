package com.ironempire.exception;

public class LimiteEnvioContactoException extends RuntimeException {

    // Almacena el tiempo de espera calculado en LimitarEnviosContactoService.
    private final long segundosEspera;

    public LimiteEnvioContactoException(long segundosEspera) {

        super("Alcanzaste el límite de consultas. Intentá nuevamente en aproximadamente "
                + segundosEspera + " segundos.");

        /*
         * Se guarda en el atributo (private final long segundosEspera) de la clase
         * (LimiteEnvioContactoException) el valor recibido como parámetro.
         */
        this.segundosEspera = segundosEspera;
    }

    /*
     * Permite al GlobalExceptionHandler recuperar los segundos de espera para
     * incluirlos en el encabezado HTTP Retry-After.
     */
    public long getSegundosEspera() {
        // Devuelve el valor almacenado en el atributo de la clase.
        return segundosEspera;
    }
}
