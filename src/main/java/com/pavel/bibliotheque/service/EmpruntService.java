package com.pavel.bibliotheque.service;

import com.pavel.bibliotheque.domain.Emprunt;
import com.pavel.bibliotheque.domain.Livre;
import com.pavel.bibliotheque.repository.EmpruntRepository;
import com.pavel.bibliotheque.controller.dto.EmpruntRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmpruntService {

    private final EmpruntRepository empruntRepository;
    private final LivreService livreService;

    public EmpruntService(EmpruntRepository empruntRepository, LivreService livreService) {
        this.empruntRepository = empruntRepository;
        this.livreService = livreService;
    }

    public Emprunt emprunter(Long livreId, EmpruntRequest request) {
        Livre livre = livreService.trouverLivre(livreId);
        if (!livre.isDisponible()) {
            throw new RegleMetierException("Ce livre n'est pas disponible");
        }
        livre.setDisponible(false);
        return empruntRepository.save(new Emprunt(livre, request.emprunteur()));
    }

    public Emprunt retourner(Long livreId) {
        Livre livre = livreService.trouverLivre(livreId);
        Emprunt emprunt = empruntRepository.findByLivreIdAndDateRetourIsNull(livreId)
                .orElseThrow(() -> new RegleMetierException("Aucun emprunt actif pour ce livre"));

        emprunt.retourner();
        livre.setDisponible(true);
        return emprunt;
    }

    @Transactional(readOnly = true)
    public List<Emprunt> historique(Long livreId) {
        if (livreId == null) {
            return empruntRepository.findAllByOrderByDateEmpruntDesc();
        }
        livreService.trouverLivre(livreId);
        return empruntRepository.findByLivreIdOrderByDateEmpruntDesc(livreId);
    }
}
