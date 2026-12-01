package com.ironempire.dto.request.turno;

import com.ironempire.enums.DiaSemana;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultarTurnosRequest {

    private Boolean activo;

    private String busqueda;

    private DiaSemana diaSemana;

    @Positive(message = "El ID del profesor debe ser mayor que cero.")
    private Long profesorId;

    @Min(value = 0, message = "La página no puede ser negativa.")
    private int page = 0;

    @Min(value = 1, message = "El tamaño de página debe ser como mínimo 1.")
    @Max(value = 100, message = "El tamaño de página no puede superar los 100 registros.")
    private int size = 10;
}