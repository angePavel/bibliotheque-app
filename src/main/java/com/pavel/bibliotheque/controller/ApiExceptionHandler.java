package com.pavel.bibliotheque.controller;

import com.pavel.bibliotheque.service.RegleMetierException;
import com.pavel.bibliotheque.service.RessourceIntrouvableException;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    public static final String TIMESTAMP = "timestamp";

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail gererIntrouvable(RessourceIntrouvableException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Ressource introuvable");
        problem.setProperty(TIMESTAMP, OffsetDateTime.now());
        return problem;
    }

    @ExceptionHandler(RegleMetierException.class)
    public ProblemDetail gererRegleMetier(RegleMetierException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problem.setTitle("Regle metier non respectee");
        problem.setProperty(TIMESTAMP, OffsetDateTime.now());
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail gererValidation(MethodArgumentNotValidException exception) {
        Map<String, String> erreurs = new HashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> erreurs.put(error.getField(), error.getDefaultMessage()));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "La requete est invalide");
        problem.setTitle("Erreur de validation");
        problem.setProperty("errors", erreurs);
        problem.setProperty(TIMESTAMP, OffsetDateTime.now());
        return problem;
    }
}
