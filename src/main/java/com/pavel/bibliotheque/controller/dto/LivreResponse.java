package com.pavel.bibliotheque.controller.dto;

import com.pavel.bibliotheque.domain.Livre;

public record LivreResponse(
        Long id,
        String titre,
        String auteur,
        String isbn,
        boolean disponible,
        String genre
) {

    public static LivreResponse from(Livre livre) {
        return new LivreResponse(
                livre.getId(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getIsbn(),
                livre.isDisponible(),
                livre.getGenre()
        );
    }
}
