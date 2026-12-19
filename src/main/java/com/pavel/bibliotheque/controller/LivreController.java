package com.pavel.bibliotheque.controller;

import com.pavel.bibliotheque.service.LivreService;
import com.pavel.bibliotheque.controller.dto.LivreRequest;
import com.pavel.bibliotheque.controller.dto.LivreResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/livres")
public class LivreController {

    private final LivreService livreService;

    public LivreController(LivreService livreService) {
        this.livreService = livreService;
    }

    @GetMapping
    public List<LivreResponse> rechercher(
            @RequestParam(required = false) String titre,
            @RequestParam(required = false) String auteur,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(required = false) String genre

            ) {
        return livreService.rechercher(titre, auteur, disponible, genre)
                .stream()
                .map(LivreResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public LivreResponse obtenir(@PathVariable Long id) {
        return LivreResponse.from(livreService.obtenir(id));
    }

    @PostMapping
    public ResponseEntity<LivreResponse> creer(@Valid @RequestBody LivreRequest request) {
        LivreResponse response = LivreResponse.from(livreService.creer(request));
        return ResponseEntity.created(URI.create("/api/livres/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public LivreResponse mettreAJour(@PathVariable Long id, @Valid @RequestBody LivreRequest request) {
        return LivreResponse.from(livreService.mettreAJour(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        livreService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
