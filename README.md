# CMFI Church Manager — Backend

Backend multi-modules **Quarkus (Java 21)** en architecture **Contract-First (OpenAPI)** pour l'application **Church Manager**.

---

## Architecture des modules

Tout le trafic frontend (Angular Web & Flutter Mobile) passe exclusivement par **`church-bff`**.

| Service | Contrat OpenAPI | Port (dev) | Rôle |
| :--- | :--- | :--- | :--- |
| **`church-bff`** | `church-bff-contract` | `8080` | Point d'entrée unique pour Angular / Flutter |
| **`church-identity`** | `church-identity-contract` | `8081` | Utilisateurs, rôles, permissions par périmètre, audit |
| **`church-core`** | `church-core-contract` | `8082` | Villes, assemblées, membres, discipulat, réunions, prières, évangélisation, événements |
| **`church-finance`** | `church-finance-contract` | `8083` | Recettes, dépenses, budgets prévisionnels |
| **`church-reporting`** | `church-reporting-contract` | `8084` | Bilans périodiques, comparaisons et exports |

---

## Prérequis

* **Java 21**
* **Docker & Docker Compose**

---

## Démarrage rapide en local

### 1. Lancer l'infrastructure (PostgreSQL, Keycloak, MinIO)
```powershell
docker compose up -d
```

| Outil | URL / Port | Identifiants (dev) |
| :--- | :--- | :--- |
| **PostgreSQL** | `localhost:5432` | `church` / `church_dev_password` |
| **Keycloak** | `http://localhost:8180` | `admin` / `admin` |
| **MinIO (S3)** | `http://localhost:9001` | `minioadmin` / `minioadmin` |

### 2. Compiler et générer les contrats OpenAPI
```powershell
.\mvnw.cmd compile
```

### 3. Lancer un service en mode développement
```powershell
.\mvnw.cmd -pl church-core quarkus:dev
```
Swagger UI est disponible sur `/q/swagger-ui` (ex. `http://localhost:8082/q/swagger-ui`).
