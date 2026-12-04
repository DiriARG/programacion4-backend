package com.ironempire.dto.request.asistencia;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistrarAsistenciasRequest {

    @NotEmpty(message = "Debe seleccionar al menos un alumno.")
    private List<@NotNull(message = "El ID del alumno es obligatorio.") @Positive(message = "El ID del alumno debe ser mayor que cero.") Long> alumnoIds;

    private Long turnoId;

    @NotNull(message = "La fecha de la asistencia es obligatoria")
    @PastOrPresent(message = "La fecha de la asistencia no puede ser posterior a la fecha actual.")
    private LocalDate fecha;

    @NotNull(message = "La hora de la asistencia es obligatoria")
    private LocalTime hora;
}