package com.pavel.bibliotheque.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmpruntRequest(
        @NotBlank(message = "L'emprunteur est obligatoire")
        @Size(max = 255, message = "L'emprunteur ne doit pas depasser 255 caracteres")
        String emprunteur
) {
}
