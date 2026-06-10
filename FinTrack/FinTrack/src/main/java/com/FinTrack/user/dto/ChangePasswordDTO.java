package com.FinTrack.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePasswordDTO {

    @NotBlank(message = "La contrasena actual es obligatoria.")
    private String currentPassword;

    @NotBlank(message = "La nueva contrasena es obligatoria.")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$",
        message = "La contrasena debe tener minimo 8 caracteres, una mayuscula, un numero y un caracter especial."
    )
    private String newPassword;
}