package com.pavel.bibliotheque.service;

import com.pavel.bibliotheque.domain.Livre;
import com.pavel.bibliotheque.repository.EmpruntRepository;
import com.pavel.bibliotheque.repository.LivreRepository;
import com.pavel.bibliotheque.controller.dto.LivreRequest;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LivreService {

    private static final Logger log = LoggerFactory.getLogger(LivreService.class);

    private final LivreRepository livreRepository;
    private final EmpruntRepository empruntRepository;

    public LivreService(LivreRepository livreRepository, EmpruntRepository empruntRepository) {
        this.livreRepository = livreRepository;
        this.empruntRepository = empruntRepository;
    }

    @Transactional(readOnly = true)
    public List<Livre> rechercher(String titre, String auteur, Boolean disponible, String genre) {
        log.debug("Recherche de livres - titre: {}, auteur: {}, disponible: {}, genre: {}", titre, auteur, disponible, genre);
        Specification<Livre> specification = Specification.allOf(LivreRepository.titreContient(titre)
                .and(LivreRepository.auteurContient(auteur))
                .and(LivreRepository.disponibilite(disponible))
                .and(LivreRepository.genreContient(genre)));

        List<Livre> resultats = livreRepository.findAll(specification);
        log.info("Recherche terminée : {} livre(s) trouvé(s)", resultats.size());
        return resultats;
    }

    @Transactional(readOnly = true)
    public Livre obtenir(Long id) {
        log.debug("Récupération du livre id={}", id);
        return trouverLivre(id);
    }

    public Livre creer(LivreRequest request) {
        log.info("Création d'un livre - titre: {}, auteur: {}, isbn: {}",
                request.titre(), request.auteur(), request.isbn());
        Livre livre = new Livre(request.titre(), request.auteur(), request.isbn(), request.genre());
        Livre sauvegarde = livreRepository.save(livre);
        log.info("Livre créé avec succès - id={}", sauvegarde.getId());
        return sauvegarde;
    }

    public Livre mettreAJour(Long id, LivreRequest request) {
        log.info("Mise à jour du livre id={}", id);
        Livre livre = trouverLivre(id);
        livre.setTitre(request.titre());
        livre.setAuteur(request.auteur());
        livre.setIsbn(request.isbn());
        livre.setGenre(request.genre());
        livreRepository.save(livre);
        log.info("Livre id={} mis à jour avec succès", id);
        return livre;
    }

    public void supprimer(Long id) {
        log.info("Tentative de suppression du livre id={}", id);
        Livre livre = trouverLivre(id);
        empruntRepository.findByLivreIdAndDateRetourIsNull(id)
                .ifPresent(emprunt -> {
                    log.warn("Suppression refusée - livre id={} actuellement emprunté", id);
                    throw new RegleMetierException("Impossible de supprimer un livre actuellement emprunte");
                });
        livreRepository.delete(livre);
        log.info("Livre id={} supprimé avec succès", id);
    }

    Livre trouverLivre(Long id) {
        return livreRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Livre introuvable - id={}", id);
                    return new RessourceIntrouvableException("Livre introuvable avec l'id " + id);
                });
    }
}