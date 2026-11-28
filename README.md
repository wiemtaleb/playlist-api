# Playlist API

API REST de gestion de playlists musicales : Java 17, Spring Boot 4, PostgreSQL.

- Frontend : https://github.com/wiemtaleb/playlist-ui
- Application en ligne : [URL, à ajouter après déploiement]
- Documentation interactive (Swagger) : `http://localhost:8080/swagger-ui.html`

## Fonctionnalités

- CRUD des playlists ; ajout, retrait et réordonnancement des chansons
- 3 stratégies de mélange choisies à l'exécution : `RANDOM`, `SMART` (jamais deux titres du même artiste à la suite quand c'est possible), `GENRE_BALANCED` (genres répartis sur toute la liste)
- Recommandations selon le contenu de la playlist et la compatibilité entre genres
- Export `JSON`, `M3U` et `CSV`
- Lecteur global : une seule instance partagée, thread-safe
- Démarrage rapide : créer, recommander, mélanger et lire en une seule requête

## Prérequis

Java 17 ou plus, PostgreSQL 14 ou plus.

## Lancer en local

1. Créer la base :
   ```sql
   CREATE USER playlist WITH PASSWORD 'playlist';
   CREATE DATABASE playlistdb OWNER playlist;
   ```
   Avec Docker, `docker compose up -d` démarre une base équivalente.
2. Démarrer l'API : `./mvnw spring-boot:run` (Windows : `mvnw spring-boot:run`).
   Les tables et les données de démonstration (chansons fictives) sont créées par Flyway au démarrage.
3. Ouvrir Swagger : http://localhost:8080/swagger-ui.html

### Configuration (variables d'environnement)

| Variable | Défaut | Rôle |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/playlistdb` | Connexion à la base |
| `DB_USER` / `DB_PASSWORD` | `playlist` / `playlist` | Identifiants |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Origines du front autorisées (séparées par des virgules) |

## Tests

`./mvnw test` : tests unitaires des stratégies de mélange, des exporteurs, du moteur de recommandation et du lecteur (dont un test de concurrence avec 100 threads).

## Principaux points d'accès

| Méthode | URL | Description |
|---|---|---|
| GET/POST | `/api/playlists` | Lister, créer |
| GET/PUT/DELETE | `/api/playlists/{id}` | Lire, modifier, supprimer |
| POST | `/api/playlists/{id}/songs` | Ajouter une chanson (`{"songId": 1}`) |
| DELETE | `/api/playlists/{id}/songs/{songId}` | Retirer une chanson |
| PUT | `/api/playlists/{id}/songs/reorder` | Réordonner (`{"songIds": [...]}`) |
| POST | `/api/playlists/{id}/shuffle?strategy=SMART` | Mélanger |
| GET | `/api/shuffle-strategies` | Stratégies disponibles |
| GET | `/api/playlists/{id}/recommendations?limit=10` | Recommandations |
| GET | `/api/playlists/{id}/export?format=json\|m3u\|csv` | Export en fichier |
| POST | `/api/playlists/quick-start` | Créer, recommander, mélanger et lire |
| POST | `/api/player/play\|pause\|resume\|next\|previous\|stop` | Contrôle du lecteur |
| GET | `/api/player/status` | État du lecteur |
| GET | `/api/songs` | Bibliothèque (filtre `?genre=`) |

## Choix de conception

- **Pattern Strategy** pour le mélange et pour l'export : une interface, une classe par variante. Spring injecte toutes les implémentations dans une `Map` indexée par nom, donc ajouter une variante revient à ajouter une classe (`@Component("NOM")`).
- **Lecteur global** : bean singleton Spring dont tout l'état est protégé par un `ReentrantLock` ; les réponses sont des instantanés immuables.
- **Ordre des chansons** : table de liaison avec une colonne `position`, contrainte d'unicité différée (`DEFERRABLE`) pour permettre les échanges de position dans une même transaction.
- **Démarrage rapide** : les étapes en base sont exécutées dans une seule transaction (tout ou rien) ; la lecture ne démarre qu'après la validation.
- **Schéma versionné** avec Flyway ; DTOs en `record` ; erreurs au format `ProblemDetail`.

## Limites connues

- Le lecteur est unique pour toute l'application (pas par utilisateur) et son état est en mémoire.
- Pas d'authentification ni de pagination.
- Les fichiers M3U référencent des noms de fichiers fictifs (il n'y a pas de fichiers audio).
- Sur un hébergement gratuit, la première requête peut prendre environ une minute (mise en veille).
