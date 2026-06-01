package com.pavel.bibliotheque.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "emprunts")
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;

    @Column(nullable = false)
    private String emprunteur;

    @Column(nullable = false)
    private OffsetDateTime dateEmprunt;

    private OffsetDateTime dateRetour;

    protected Emprunt() {
    }

    public Emprunt(Livre livre, String emprunteur) {
        this.livre = livre;
        this.emprunteur = emprunteur;
        this.dateEmprunt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Livre getLivre() {
        return livre;
    }

    public String getEmprunteur() {
        return emprunteur;
    }

    public OffsetDateTime getDateEmprunt() {
        return dateEmprunt;
    }

    public OffsetDateTime getDateRetour() {
        return dateRetour;
    }

    public boolean isRetourne() {
        return dateRetour != null;
    }

    public void retourner() {
        this.dateRetour = OffsetDateTime.now();
    }
}
