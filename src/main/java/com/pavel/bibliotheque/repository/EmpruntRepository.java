package com.pavel.bibliotheque.repository;

import com.pavel.bibliotheque.domain.Emprunt;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    @EntityGraph(attributePaths = "livre")
    Optional<Emprunt> findByLivreIdAndDateRetourIsNull(Long livreId);

    @EntityGraph(attributePaths = "livre")
    List<Emprunt> findByLivreIdOrderByDateEmpruntDesc(Long livreId);

    @EntityGraph(attributePaths = "livre")
    List<Emprunt> findAllByOrderByDateEmpruntDesc();
}
