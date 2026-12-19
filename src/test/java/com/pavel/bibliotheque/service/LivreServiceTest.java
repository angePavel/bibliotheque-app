package com.pavel.bibliotheque.service;

import com.pavel.bibliotheque.domain.Emprunt;
import com.pavel.bibliotheque.domain.Livre;
import com.pavel.bibliotheque.repository.EmpruntRepository;
import com.pavel.bibliotheque.repository.LivreRepository;
import com.pavel.bibliotheque.controller.dto.LivreRequest;
import org.assertj.core.api.ThrowableAssert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional  // chaque test s'exécute dans une transaction rollbackée → base propre après chaque test
class LivreServiceTest {

    @Autowired
    private LivreService livreService;

    @Autowired
    private LivreRepository livreRepository;

    @Autowired
    private EmpruntRepository empruntRepository;

    // Données réutilisables entre les tests
    private Livre livreExistant;

    @BeforeEach
    void setUp() {
        // On insère un livre de base avant chaque test
        // @Transactional garantit que c'est rollbacké après — pas besoin de nettoyer manuellement
        livreExistant = livreRepository.save(new Livre("Clean Code", "Robert Martin", "978-0132350884","science"));
    }

    // ─────────────────────────────────────────────────────────────────
    // CRÉER
    // ─────────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("creer()")
    class Creer {

        @Test
        @DisplayName("devrait persister le livre et retourner un id")
        void devrait_persister_et_retourner_id() {
            LivreRequest request = new LivreRequest("The Pragmatic Programmer", "David Thomas", "978-0135957059", "science");

            Livre cree = livreService.creer(request);

            assertThat(cree.getId()).isNotNull();
            assertThat(cree.getTitre()).isEqualTo("The Pragmatic Programmer");
            assertThat(cree.getAuteur()).isEqualTo("David Thomas");
            assertThat(cree.getIsbn()).isEqualTo("978-0135957059");
        }

        @Test
        @DisplayName("devrait créer le livre comme disponible par défaut")
        void devrait_etre_disponible_par_defaut() {
            LivreRequest request = new LivreRequest("Refactoring", "Martin Fowler", null, null);

            Livre cree = livreService.creer(request);

            assertThat(cree.isDisponible()).isTrue();
        }

        @Test
        @DisplayName("devrait persister sans ISBN si null")
        void devrait_accepter_isbn_null() {
            LivreRequest request = new LivreRequest("Domain-Driven Design", "Eric Evans", null, null);

            Livre cree = livreService.creer(request);

            assertThat(cree.getId()).isNotNull();
            assertThat(cree.getIsbn()).isNull();
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // OBTENIR
    // ─────────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("obtenir()")
    class Obtenir {

        @Test
        @DisplayName("devrait retourner le livre quand l'id existe")
        void devrait_retourner_le_livre() {
            Livre trouve = livreService.obtenir(livreExistant.getId());

            assertThat(trouve.getId()).isEqualTo(livreExistant.getId());
            assertThat(trouve.getTitre()).isEqualTo("Clean Code");
        }

        @Test
        @DisplayName("devrait lever RessourceIntrouvableException si l'id est inconnu")
        void devrait_lever_exception_si_introuvable() {
            assertThatThrownBy(() -> livreService.obtenir(999L))
                    .isInstanceOf(RessourceIntrouvableException.class)
                    .hasMessageContaining("999");
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // RECHERCHER
    // ─────────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("rechercher()")
    class Rechercher {

        @BeforeEach
        void ajouterLivresSupplementaires() {
            livreRepository.save(new Livre("Clean Architecture", "Robert Martin", "978-0134494166","science"));
            livreRepository.save(new Livre("Design Patterns", "Gang of Four", "978-0201633610", "science"));
        }

        @Test
        @DisplayName("devrait retourner tous les livres si aucun filtre")
        void devrait_retourner_tous_les_livres_sans_filtre() {
            List<Livre> resultats = livreService.rechercher(null, null, null, null);

            // 1 du setUp global + 2 ajoutés ici, mais on vérifie >= 3 pour être robuste
            assertThat(resultats).hasSizeGreaterThanOrEqualTo(3);
        }

        @Test
        @DisplayName("devrait filtrer par titre (insensible à la casse)")
        void devrait_filtrer_par_titre() {
            List<Livre> resultats = livreService.rechercher("clean", null, null, null);

            // On vérifie le contenu, pas le nombre exact
            assertThat(resultats)
                    .extracting(Livre::getTitre)
                    .contains("Clean Code", "Clean Architecture")
                    .allMatch(titre -> titre.toLowerCase().contains("clean"));
        }

        @Test
        @DisplayName("devrait filtrer par auteur")
        void devrait_filtrer_par_auteur() {
            List<Livre> resultats = livreService.rechercher(null, "Robert Martin", null, null);

            assertThat(resultats)
                    .extracting(Livre::getAuteur)
                    .containsOnly("Robert Martin");
        }

        @Test
        @DisplayName("devrait filtrer par disponibilité")
        void devrait_filtrer_par_disponibilite() {
            livreExistant.setDisponible(false);
            livreRepository.save(livreExistant);

            List<Livre> indisponibles = livreService.rechercher(null, null, false, null);

            // On vérifie que le livre indisponible est bien dans les résultats
            assertThat(indisponibles)
                    .extracting(Livre::getId)
                    .contains(livreExistant.getId());

            // Et qu'aucun disponible n'est dans les résultats
            assertThat(indisponibles)
                    .allMatch(l -> !l.isDisponible());
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // METTRE À JOUR
    // ─────────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("mettreAJour()")
    class MettreAJour {

        @Test
        @DisplayName("devrait mettre à jour les champs du livre")
        void devrait_mettre_a_jour_les_champs() {
            LivreRequest request = new LivreRequest("Clean Code 2nd Edition", "Robert C. Martin", "nouveau-isbn", null);

            Livre misAJour = livreService.mettreAJour(livreExistant.getId(), request);

            assertThat(misAJour.getTitre()).isEqualTo("Clean Code 2nd Edition");
            assertThat(misAJour.getAuteur()).isEqualTo("Robert C. Martin");
            assertThat(misAJour.getIsbn()).isEqualTo("nouveau-isbn");
        }

        @Test
        @DisplayName("devrait lever RessourceIntrouvableException si l'id est inconnu")
        void devrait_lever_exception_si_introuvable() {
            LivreRequest request = new LivreRequest("Titre", "Auteur", null, null);

            assertThatThrownBy(() -> livreService.mettreAJour(999L, request))
                    .isInstanceOf(RessourceIntrouvableException.class)
                    .hasMessageContaining("999");
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // SUPPRIMER
    // ─────────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("supprimer()")
    class Supprimer {

        @Test
        @DisplayName("devrait supprimer un livre disponible")
        void devrait_supprimer_un_livre_disponible() {
            Long id = livreExistant.getId();

            livreService.supprimer(id);

            assertThat(livreRepository.findById(id)).isEmpty();
        }

        @Test
        @DisplayName("devrait lever RegleMetierException si le livre est actuellement emprunté")
        void devrait_refuser_suppression_si_emprunte() {
            empruntRepository.save(new Emprunt(livreExistant, "Jean Dupont"));
            Long idLivre = livreExistant.getId();

            ThrowableAssert.ThrowingCallable suppression = () -> livreService.supprimer(idLivre);

            assertThatThrownBy(suppression)
                    .isInstanceOf(RegleMetierException.class)
                    .hasMessageContaining("emprunte");
        }

        @Test
        @DisplayName("devrait autoriser la suppression si l'emprunt est rendu")
        void devrait_autoriser_suppression_si_emprunt_rendu() {
            // Emprunt créé puis retourné
            Emprunt emprunt = new Emprunt(livreExistant, "Jean Dupont");
            emprunt.retourner();
            empruntRepository.save(emprunt);

            // Ne doit pas lever d'exception
            assertThatNoException().isThrownBy(() -> livreService.supprimer(livreExistant.getId()));
            assertThat(livreRepository.findById(livreExistant.getId())).isEmpty();
        }

        @Test
        @DisplayName("devrait lever RessourceIntrouvableException si l'id est inconnu")
        void devrait_lever_exception_si_introuvable() {
            assertThatThrownBy(() -> livreService.supprimer(999L))
                    .isInstanceOf(RessourceIntrouvableException.class)
                    .hasMessageContaining("999");
        }
    }
}