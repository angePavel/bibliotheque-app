package com.pavel.bibliotheque.controller.dto;

import com.pavel.bibliotheque.domain.Emprunt;
import java.time.OffsetDateTime;

public record EmpruntResponse(
        Long id,
        Long livreId,
        String titreLivre,
        String emprunteur,
        OffsetDateTime dateEmprunt,
        OffsetDateTime dateRetour,
        boolean retourne
) {

    public static EmpruntResponse from(Emprunt emprunt) {
        return new EmpruntResponse(
                emprunt.getId(),
                emprunt.getLivre().getId(),
                emprunt.getLivre().getTitre(),
                emprunt.getEmprunteur(),
                emprunt.getDateEmprunt(),
                emprunt.getDateRetour(),
                emprunt.isRetourne()
        );
    }
}
