package com.ironempire.service.contacto;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ironempire.exception.LimiteEnvioContactoException;

import com.github.benmanes.caffeine.cache.Cache;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LimitarEnviosContactoService {

    /*
     * Caché administrada por Caffeine que almacena los buckets de Bucket4j
     * asociados a cada dirección IP.
     * La IP se utiliza como clave y el bucket correspondiente se almacena como
     * valor ej:
     * Clave (String) Valor (Bucket)
     * 192.168.1.10   Bucket de esa IP
     * Cada bucket mantiene su propio estado: tokens disponibles, tokens consumidos
     * y tiempos de reposición.
     */
    private final Cache<String, Bucket> bucketsContacto;

    @Value("${contacto.rate-limit.capacidad:3}")
    private long capacidad;

    @Value("${contacto.rate-limit.tokens-recarga:3}")
    private long tokensRecarga;

    @Value("${contacto.rate-limit.periodo-recarga:10m}")
    private Duration periodoRecarga;

    public void verificarLimite(String direccionIp) {

        String clave = StringUtils.hasText(direccionIp)
                ? direccionIp
                : "IP_DESCONOCIDA";

        /*
         * Se obtiene el bucket de la IP o se crea uno si todavía no existe.
         * El método get() de Caffeine admite dos argumentos:
         * 1 - La clave que se busca.
         * 2 - Una función que indica cómo obtener o crear el valor si esa clave todavía
         * no existe.
         * En este caso se hace referencia al método crearBucket().
         */
        Bucket bucket = bucketsContacto.get(clave, this::crearBucket);

        /*
         * Se intenta consumir un token del bucket. "ConsumptionProbe" devuelve
         * información sobre el resultado, incluyendo si se consumió el token
         * (isConsumed()), cuántos y cuánto debe esperarse para consumir otro
         * (getNanosToWaitForRefill()).
         */
        ConsumptionProbe resultado = bucket.tryConsumeAndReturnRemaining(1);

        // Si no hay tokens disponibles...
        if (!resultado.isConsumed()) {

            long nanosEspera = resultado.getNanosToWaitForRefill();

            /*
             * Se convierte el tiempo de espera de nanosegundos a segundos,
             * redondeando hacia arriba para evitar que el cliente reintente antes de que se
             * haya recuperado el token.
             */
            long segundosEspera = TimeUnit.NANOSECONDS.toSeconds(nanosEspera);

            /*
             * 1 segundo = 1_000_000_000 nanosegundos. Ej:
             * nanosEspera es 2_500_000_000 (2,5 seg), el toSeconds corta el .5 y da 2.
             * 2_500_000_000 % 1_000_000_000 = 500_000_000 (es !=0, sobra medio seg).
             * Por lo tanto al entrar al if a "segundosEspera++" pasa de 2 a 3.
             */
            if (nanosEspera % 1_000_000_000L != 0) {
                segundosEspera++;
            }

            // Asegura informar al menos 1 segundo de espera (nunca 0).
            throw new LimiteEnvioContactoException(
                    Math.max(segundosEspera, 1));
        }
    }

    /*
     * El parámetro "direccionIp" no se utiliza dentro del método, pero es necesario
     * recibirlo porque Caffeine, al utilizar get(clave, función), espera una
     * función que reciba la clave (String) y devuelva el valor que se debe crear
     * (Bucket).
     * Por eso, este método recibe la dirección IP, aunque no necesite utilizarla
     * para construir el bucket.
     */
    private Bucket crearBucket(String direccionIp) {

        return Bucket.builder()
                .addLimit(limite -> limite
                        .capacity(capacidad)
                        // Repone gradualmente los tres tokens en el período de 10m, 1 token cada 200 seg.
                        .refillGreedy(tokensRecarga, periodoRecarga))
                .build();
    }
}