package com.pavel.bibliotheque.controller;

import com.pavel.bibliotheque.service.EmpruntService;
import com.pavel.bibliotheque.controller.dto.EmpruntRequest;
import com.pavel.bibliotheque.controller.dto.EmpruntResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EmpruntController {

    private final EmpruntService empruntService;

    public EmpruntController(EmpruntService empruntService) {
        this.empruntService = empruntService;
    }

    @PostMapping("/livres/{livreId}/emprunts")
    public EmpruntResponse emprunter(@PathVariable Long livreId, @Valid @RequestBody EmpruntRequest request) {
        return EmpruntResponse.from(empruntService.emprunter(livreId, request));
    }

    @PostMapping("/livres/{livreId}/retour")
    public EmpruntResponse retourner(@PathVariable Long livreId) {
        return EmpruntResponse.from(empruntService.retourner(livreId));
    }

    @GetMapping("/emprunts")
    public List<EmpruntResponse> historique(@RequestParam(required = false) Long livreId) {
        return empruntService.historique(livreId)
                .stream()
                .map(EmpruntResponse::from)
                .toList();
    }
}
