# GCH Payment Reporting — Mock pédagogique

Projet **mock** (factice) servant à comprendre, dans un même exemple cohérent, toutes les
technologies de la stack du domaine **Paiement / Global Connectivity Hub (GCH)** : réception
des paiements, traitement/routage, suivi des statuts et **reporting** client.

> Objectif : **apprentissage / préparation d'entretien**. Le code est volontairement
> abondamment commenté (en français) et couvert par des **tests unitaires et d'intégration**.
> Ce n'est **pas** un système de production.

---

## 1. Technologies illustrées

| Domaine | Techno | Où regarder |
|--------|--------|-------------|
| Langage | **Java 17** | tout le projet (records, switch, text blocks) |
| Framework | **Spring Boot 3.5** | `PaymentReportingMockApplication` |
| Persistance | **Spring Data JPA / Hibernate** | `domain/`, `repository/PaymentRepository` |
| SQL complexe | JPQL + **requêtes natives** + agrégations | `repository/PaymentRepository` |
| API | **REST** | `web/` |
| Sécurité | **Spring Security** (rôles, BCrypt) | `config/SecurityConfig` |
| Batch | **Spring Batch** (import fichier type CFT) | `batch/` |
| Messaging | **ActiveMQ / JMS** (broker embarqué) | `messaging/` |
| Réactif | **Spring Reactor** (Mono/Flux) | `reactive/` |
| Design patterns | Strategy, Factory, Observer | `patterns/` |
| Tests | JUnit 5, Mockito, StepVerifier, @DataJpaTest, @WebMvcTest, @SpringBatchTest | `src/test/` |

Bases de données : **H2** (par défaut, en mémoire, zéro install) et configuration **PostgreSQL**
fournie (profil `postgres`).

---

## 2. Démarrage rapide

Prérequis : **Java 17** (le wrapper Maven `./mvnw` télécharge Maven automatiquement).

```bash
# Lancer les tests (25 tests : unitaires + intégration)
./mvnw test

# Démarrer l'application (H2 + broker ActiveMQ embarqué, port 8080)
./mvnw spring-boot:run
```

Au démarrage, un jeu de données de démonstration est inséré (`config/DataInitializer`).

### Comptes de démonstration (HTTP Basic)

| Utilisateur | Mot de passe | Rôle | Accès |
|-------------|--------------|------|-------|
| `user` | `user` | USER | création/consultation de paiements |
| `admin` | `admin` | ADMIN | + endpoints de reporting et de batch |

---

## 3. Exemples d'appels

```bash
# Lister les paiements (USER)
curl -u user:user localhost:8080/api/payments

# Créer un paiement (USER)
curl -u user:user -X POST localhost:8080/api/payments -H 'Content-Type: application/json' \
  -d '{"reference":"PAY-NEW-1","debtorName":"ACME","creditorName":"Benef","amount":42.50,"currency":"EUR","channel":"SEPA"}'

# Faire progresser le cycle de vie : validation -> routage -> exécution (USER)
curl -u user:user -X POST localhost:8080/api/payments/PAY-NEW-1/process

# Reporting agrégé canal x statut (ADMIN uniquement)
curl -u admin:admin localhost:8080/api/reports/channel-status

# Flux réactif (Server-Sent Events) des paiements reçus
curl -N "localhost:8080/api/reactive/payments/stream?status=RECEIVED"

# Lancer le job batch d'import d'un fichier CSV (ADMIN)
curl -u admin:admin -X POST "localhost:8080/api/batch/import?inputFile=$(pwd)/sample-data/payments.csv"
```

La console H2 est disponible sur http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:mem:gch`, user `sa`, pas de mot de passe).

---

## 4. Architecture (cycle de vie d'un paiement)

```
   Acquisition         Traitement / Routage              Reporting
 ┌─────────────┐   ┌──────────────────────────┐   ┌──────────────────┐
 │ POST /api   │   │ RECEIVED → VALIDATED →    │   │ /api/reports/... │
 │ ou Batch CFT│──▶│ ROUTED → SETTLED/REJECTED │──▶│ agrégations SQL  │
 └─────────────┘   └──────────────────────────┘   └──────────────────┘
        │                      │  (Strategy/Factory)         ▲
        │                      ▼                             │
        │              Observer (audit) + JMS (ActiveMQ) ────┘
        ▼
   Spring Batch (lecture fichier → processeur → écriture par chunk)
```

- **Routage** : le canal (SEPA/SWIFT/CARD) sélectionne une *stratégie* via une *fabrique*
  (patterns **Strategy + Factory**). Ex. un virement SEPA en devise non-EUR est rejeté.
- **Traçabilité** : chaque transition crée un `PaymentEvent` (historique) et déclenche les
  *observateurs* (pattern **Observer**) + une publication d'événement sur **ActiveMQ**.

---

## 5. Profil PostgreSQL

```bash
# Exemple : PostgreSQL via Docker
docker run --name gch-pg -e POSTGRES_DB=gch -e POSTGRES_USER=gch -e POSTGRES_PASSWORD=gch \
  -p 5432:5432 -d postgres:16

./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

Voir `src/main/resources/application-postgres.properties`.

---

## 6. Où apprendre quoi ? (parcours suggéré)

1. `domain/Payment.java` — mapping JPA/Hibernate, relations, enums.
2. `repository/PaymentRepository.java` — les 3 façons d'écrire des requêtes (dérivées, JPQL, SQL natif) + agrégations.
3. `patterns/` — Strategy, Factory, Observer commentés.
4. `service/PaymentService.java` — orchestration métier + `@Transactional`.
5. `messaging/` — producteur/consommateur JMS ActiveMQ.
6. `reactive/ReactivePaymentService.java` — Mono/Flux et opérateurs réactifs.
7. `batch/BatchConfig.java` — Reader/Processor/Writer et traitement par chunk.
8. `config/SecurityConfig.java` — authentification, autorisation par rôle.
9. `src/test/` — comment tester chaque couche (slices de test Spring).
