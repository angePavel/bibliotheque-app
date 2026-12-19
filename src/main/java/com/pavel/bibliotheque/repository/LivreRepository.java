package com.pavel.bibliotheque.repository;

import com.pavel.bibliotheque.domain.Livre;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LivreRepository extends JpaRepository<Livre, Long>, JpaSpecificationExecutor<Livre> {

    static Specification<Livre> titreContient(String titre) {
        return (root, query, criteriaBuilder) -> titre == null || titre.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.like(criteriaBuilder.lower(root.get("titre")), "%" + titre.toLowerCase() + "%");
    }

    static Specification<Livre> auteurContient(String auteur) {
        return (root, query, criteriaBuilder) -> auteur == null || auteur.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.like(criteriaBuilder.lower(root.get("auteur")), "%" + auteur.toLowerCase() + "%");
    }

    static Specification<Livre> disponibilite(Boolean disponible) {
        return (root, query, criteriaBuilder) -> disponible == null
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(root.get("disponible"), disponible);
    }

    static Specification<Livre> genreContient(String genre) {
        return (root, query, criteriaBuilder) -> genre == null || genre.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.like(criteriaBuilder.lower(root.get("genre")), "%" + genre.toLowerCase() + "%");
    }
}
