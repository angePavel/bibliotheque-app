CREATE TABLE livres (
                        id         BIGSERIAL    PRIMARY KEY,
                        titre      VARCHAR(255) NOT NULL,
                        auteur     VARCHAR(255) NOT NULL,
                        isbn       VARCHAR(20),
                        disponible BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE emprunts (
                          id           BIGSERIAL    PRIMARY KEY,
                          livre_id     BIGINT       NOT NULL,
                          emprunteur   VARCHAR(255) NOT NULL,
                          date_emprunt TIMESTAMPTZ  NOT NULL,
                          date_retour  TIMESTAMPTZ,

                          CONSTRAINT fk_emprunt_livre
                              FOREIGN KEY (livre_id) REFERENCES livres(id)
);