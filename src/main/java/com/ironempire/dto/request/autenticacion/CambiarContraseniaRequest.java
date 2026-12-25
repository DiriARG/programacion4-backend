package com.ironempire.dto.request.autenticacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CambiarContraseniaRequest {

    @NotBlank(message = "La contraseña actual es obligatoria.")
    @Size(max = 64, message = "La contraseña actual no puede superar los 64 caracteres.")
    private String contraseniaActual;

    @NotBlank(message = "La nueva contraseña es obligatoria.")
    @Size(min = 8, max = 64, message = "La nueva contraseña debe tener entre 8 y 64 caracteres.")
    private String nuevaContrasenia;

    @NotBlank(message = "La confirmación de la nueva contraseña es obligatoria.")
    @Size(max = 64, message = "La confirmación no puede superar los 64 caracteres.")
    private String confirmarNuevaContrasenia;
}