package com.pavel.bibliotheque.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LivreRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 255, message = "Le titre ne doit pas depasser 255 caracteres")
        String titre,

        @NotBlank(message = "L'auteur est obligatoire")
        @Size(max = 255, message = "L'auteur ne doit pas depasser 255 caracteres")
        String auteur,

        @Size(max = 20, message = "L'ISBN ne doit pas depasser 20 caracteres")
        String isbn,

        @Size(max = 20, message = "Le genre ne doit pas depasser 255 caracteres")
        String genre
) {
}
