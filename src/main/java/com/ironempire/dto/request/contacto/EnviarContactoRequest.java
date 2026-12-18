package com.ironempire.dto.request.contacto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnviarContactoRequest {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 2, max = 80, message = "El nombre debe tener entre 2 y 80 caracteres.")
    private String nombre;

    @Size(max = 25, message = "El teléfono no puede superar los 25 caracteres.")
    @Pattern(regexp = "^[0-9+().\\s-]*$", message = "Ingresá un número de teléfono válido.")
    private String telefono;

    @NotBlank(message = "El email es obligatorio.")
    @Email(message = "Ingresá un email válido.")
    @Size(max = 254, message = "El email no puede superar los 254 caracteres.")
    private String email;

    @NotBlank(message = "El mensaje es obligatorio.")
    @Size(min = 10, max = 1000, message = "El mensaje debe tener entre 10 y 1000 caracteres.")
    private String mensaje;
}