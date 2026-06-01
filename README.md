# Bibliotheque API

API REST Spring Boot pour gerer des livres, leurs emprunts et l'historique.

## Stack

- Java 21
- Spring Boot 3.3.5
- Maven
- PostgreSQL
- Spring Data JPA

## Configuration PostgreSQL

Creer une base PostgreSQL :

```sql
CREATE DATABASE bibliotheque;
```

Par defaut, l'application utilise :

```yaml
spring.datasource.url: jdbc:postgresql://localhost:5432/bibliotheque
spring.datasource.username: postgres
spring.datasource.password: postgres
```

Ces valeurs sont modifiables avec les variables d'environnement `DB_URL`, `DB_USERNAME` et `DB_PASSWORD`, ou directement dans `src/main/resources/application.yml`.

## Lancer l'application

```bash
mvn spring-boot:run
```

L'API est disponible sur `http://localhost:8080`.

## Endpoints principaux

### Livres

- `GET /api/livres` : liste et recherche des livres.
- `GET /api/livres/{id}` : detail d'un livre.
- `POST /api/livres` : creer un livre.
- `PUT /api/livres/{id}` : mettre a jour un livre.
- `DELETE /api/livres/{id}` : supprimer un livre.

Filtres disponibles sur `GET /api/livres` :

- `titre`
- `auteur`
- `disponible`

Exemple :

```bash
curl "http://localhost:8080/api/livres?titre=clean&disponible=true"
```

### Emprunts

- `POST /api/livres/{livreId}/emprunts` : emprunter un livre.
- `POST /api/livres/{livreId}/retour` : retourner un livre.
- `GET /api/emprunts` : historique complet.
- `GET /api/emprunts?livreId=1` : historique d'un livre.

## Exemples curl

Creer un livre :

```bash
curl -X POST http://localhost:8080/api/livres \
  -H "Content-Type: application/json" \
  -d '{"titre":"Clean Code","auteur":"Robert C. Martin","isbn":"9780132350884"}'
```

Emprunter un livre :

```bash
curl -X POST http://localhost:8080/api/livres/1/emprunts \
  -H "Content-Type: application/json" \
  -d '{"emprunteur":"Alice Dupont"}'
```

Retourner un livre :

```bash
curl -X POST http://localhost:8080/api/livres/1/retour
```
