package com.FinTrack.auth.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDTO {

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres.")
    private String fullName;

    @NotBlank(message = "El email es obligatorio.")
    @Email(message = "El formato del email no es valido.")
    private String email;

    @NotBlank(message = "La contrasena es obligatoria.")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$",
        message = "La contrasena debe tener minimo 8 caracteres, una mayuscula, un numero y un caracter especial."
    )
    private String password;
}