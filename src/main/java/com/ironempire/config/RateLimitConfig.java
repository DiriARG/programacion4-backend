package com.ironempire.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.github.bucket4j.Bucket;

@Configuration
public class RateLimitConfig {

    @Bean
    public Cache<String, Bucket> bucketsContacto(
            @Value("${contacto.rate-limit.cache.tamanio-maximo:10000}") long tamanioMaximo,
            @Value("${contacto.rate-limit.cache.expiracion-inactividad:1h}") Duration expiracionInactividad) {

        return Caffeine.newBuilder()
                .maximumSize(tamanioMaximo)
                .expireAfterAccess(expiracionInactividad)
                .build();
    }
}