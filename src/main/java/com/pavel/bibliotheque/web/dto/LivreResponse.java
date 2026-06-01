package com.pavel.bibliotheque.web.dto;

import com.pavel.bibliotheque.domain.Livre;

public record LivreResponse(
        Long id,
        String titre,
        String auteur,
        String isbn,
        boolean disponible
) {

    public static LivreResponse from(Livre livre) {
        return new LivreResponse(
                livre.getId(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getIsbn(),
                livre.isDisponible()
        );
    }
}
