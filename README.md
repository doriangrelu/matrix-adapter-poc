# POC · Chat Matrix (Synapse) wrappé par un micro-service Spring

Un homeserver **Matrix / Synapse** utilisé comme moteur de chat, masqué derrière un micro-service
**adapter**, exposé aux navigateurs par un **BFF Thymeleaf** en **STOMP**, le tout sécurisé par
Spring Security — et les messages chiffrés **côté serveur**, jamais de bout en bout côté client.

```
┌───────────┐  STOMP / WebSocket   ┌───────────┐  REST + STOMP   ┌────────────────┐   HTTP CS-API   ┌─────────┐
│ navigateur│ ───────────────────► │  chat-bff │ ──────────────► │ matrix-adapter │ ──────────────► │ Synapse │
│           │ ◄─────────────────── │   :8080   │ ◄────────────── │     :8081      │ ◄────────────── │  :8008  │
└───────────┘   /topic/chat        └───────────┘ /topic/messages └────────────────┘    /sync        └─────────┘
                                    Thymeleaf                      AES-256-GCM                     ne stocke
                                 Spring Security                   chiffre/déchiffre               que du chiffré
```

## Sommaire

- [Ce que le POC démontre](#ce-que-le-poc-démontre)
- [Démarrage](#démarrage)
- [Vérifier que Synapse ne voit que du chiffré](#vérifier-que-synapse-ne-voit-que-du-chiffré)
- [Architecture](#architecture)
- [Chemin d'un message](#chemin-dun-message)
- [Sécurité](#sécurité)
- [Configuration](#configuration)
- [Développement](#développement)
- [Limites assumées](#limites-assumées)

## Ce que le POC démontre

| Exigence | Réalisation |
|---|---|
| Synapse comme système de chat | `matrixdotorg/synapse` en Docker ; comptes et salon provisionnés automatiquement au boot |
| Micro-service adapter | `matrix-adapter` : toute la sémantique Matrix s'arrête dans `infrastructure/matrix` |
| Chiffrement serveur, pas E2EE client | AES-256-GCM appliqué par l'adapter — **Synapse ne stocke que du chiffré**, le navigateur ne fait aucune crypto |
| Communications en STOMP | navigateur ↔ BFF en STOMP, **et** BFF ↔ adapter en STOMP également |
| BFF Thymeleaf | pages de login et de chat rendues côté serveur |
| Authentification | form login Spring Security, deux utilisateurs in-memory |
| STOMP sécurisé par Spring Security | `SecurityContextChannelInterceptor` + `AuthorizationChannelInterceptor`, `denyAll` par défaut |
| Clean architecture | `domain` / `application` / `infrastructure` / `presentation` dans les deux modules |

## Démarrage

**Prérequis** : Docker avec Compose v2+. Ni JDK ni Maven ne sont nécessaires : les images sont
construites en multi-stage.

**1. Initialiser Synapse** (une seule fois — génère la clé de signature puis installe la
configuration du POC) :

```bash
powershell -ExecutionPolicy Bypass -File scripts/init-synapse.ps1
```

Sous Linux / macOS :

```bash
./scripts/init-synapse.sh
```

**2. Lancer la stack** :

```bash
docker compose up --build -d
```

**3. Se connecter** sur <http://localhost:8080> :

| Écran de login | Compte Matrix | Rôle |
|---|---|---|
| `alice` / `alice123` | `@alice:localhost` | utilisateur |
| `bob` / `bob123` | `@bob:localhost` | utilisateur |
| — | `@poc-relay:localhost` | compte technique qui relaie la timeline |

Ouvrez les deux comptes dans deux navigateurs distincts (ou une fenêtre privée) pour voir le temps
réel : le cookie de session est partagé au sein d'un même navigateur.

Le premier boot prend une dizaine de secondes — l'adapter réessaie tant que Synapse n'est pas prêt,
et la page de chat reste utilisable pendant ce temps.

**Pour arrêter** :

```bash
docker compose down
```

Ajoutez `-v` et supprimez `synapse-data/` pour repartir d'un homeserver vierge.

## Vérifier que Synapse ne voit que du chiffré

En interrogeant l'adapter, le texte est en clair :

```bash
curl -s "http://localhost:8081/api/v1/messages?limit=5" -H "X-Service-Token: poc-shared-service-token" -H "X-Chat-User: alice"
```

En interrogeant Synapse directement, avec un vrai token Matrix, les mêmes messages sont illisibles :

```bash
curl -s -X POST http://localhost:8008/_matrix/client/v3/login -H "Content-Type: application/json" -d "{\"type\":\"m.login.password\",\"identifier\":{\"type\":\"m.id.user\",\"user\":\"alice\"},\"password\":\"alice-matrix-secret\"}"
```

En rejouant l'`access_token` obtenu sur
`/_matrix/client/v3/rooms/{roomId}/messages?dir=b&limit=5`, les corps ressemblent à :

```
enc:v1:mz3iaWAJVgDhFjXwu6UVN/EByqNKnKVhhx4goeoyAzC3N37DAh9jgFKl5g++8DkG37z7gvjJ9F4M
```

Format : `enc:v1:base64(iv ‖ ciphertext ‖ tag)`, AES-256-GCM, IV de 12 octets tiré au hasard à
chaque message — deux fois le même texte ne produit jamais le même chiffré.

## Architecture

Les deux modules suivent le même découpage, les dépendances pointant toujours vers le domaine :

```
domain/          modèle + ports        (aucune dépendance framework)
application/     use cases + services  (POJO, aucune annotation Spring)
infrastructure/  implémentations des ports, config Spring, clients techniques
presentation/    controllers REST, STOMP et pages, DTO, sécurité
```

Chaque package porte un `package-info.java` qui rappelle sa responsabilité.

### La règle « pas de use case appelant un use case »

Quand plusieurs use cases ont besoin du même comportement, celui-ci est extrait dans un **service
applicatif** plutôt que par un appel entre use cases :

| Service applicatif | Utilisé par |
|---|---|
| `MatrixSessionService` (adapter) | `SendMessage`, `GetRoomHistory`, `RelayRoomEvents`, `ProvisionChatSpace` |
| `MessageProtectionService` (adapter) | `SendMessage`, `GetRoomHistory`, `RelayRoomEvents` |
| `RoomDirectoryService` (adapter) | `ProvisionChatSpace`, `RelayRoomEvents`, `GetDefaultRoom` |
| `RoomAccessService` (BFF) | `SendChatMessage`, `LoadConversation` |

Use cases et services applicatifs sont des objets Java sans annotation : l'assemblage se fait dans
`infrastructure/config/*LayerConfiguration`, seul endroit où l'application rencontre Spring.

### Deux représentations d'un message

Le compilateur distingue ce qui est déchiffré de ce qui ne l'est pas :

| Type | Corps | Où |
|---|---|---|
| `ChatMessage` | texte clair | dans l'adapter et au-delà |
| `RoomEvent` | chiffré | tel que Synapse le stocke |

`MessageProtectionService` est le seul point de passage entre les deux.

## Chemin d'un message

1. Le navigateur publie sur `/app/chat.send` (STOMP). L'auteur n'est **jamais** lu dans le payload :
   c'est le `Principal` de la session Spring Security.
2. `SendChatMessageUseCase` appelle l'adapter en REST (`X-Service-Token`, `X-Chat-User`).
3. `SendMessageUseCase` chiffre le corps puis l'envoie à Synapse **avec la session Matrix de
   l'auteur** — le homeserver enregistre donc le vrai auteur.
4. Le compte technique `poc-relay` draine `/sync`, déchiffre, et publie sur `/topic/messages`.
5. Le BFF, client STOMP de l'adapter, rediffuse sur `/topic/chat` vers tous les navigateurs.

Rien n'est affiché en optimiste : **ce qui apparaît à l'écran est ce que le homeserver a réellement
stocké**. Un message qui n'a pas été persisté n'est jamais affiché.

## Sécurité

* **Navigateur → BFF** : form login, session HTTP. Le handshake WebSocket passe par la même chaîne
  de filtres, donc la session STOMP hérite du principal authentifié.
* **Frames STOMP** : `MessageMatcherDelegatingAuthorizationManager` autorise explicitement
  `/app/**`, `/topic/chat` et `/user/queue/errors` ; `anyMessage().denyAll()` ferme le reste.
* **BFF → adapter** : secret partagé `X-Service-Token`, contrôlé sur l'API REST comme sur le
  CONNECT STOMP.
* **Adapter → Synapse** : l'adapter détient seul les mots de passe Matrix. Un utilisateur final n'a
  jamais de token Matrix, et l'en-tête `X-Chat-User` n'est honoré que pour une identité connue de
  l'annuaire — le token de service ne permet pas de choisir n'importe quel auteur.

### Note sur le CSRF en STOMP

Le CONNECT STOMP n'est pas protégé par CSRF (`csrf.ignoringRequestMatchers("/ws-chat/**")`) et
l'autorisation est câblée à la main plutôt que via `@EnableWebSocketSecurity`. Raison : le
`CsrfChannelInterceptor` exige que le jeton soit propagé dans les attributs de session WebSocket,
ce qui est fragile en WebSocket natif. Le handshake reste un GET same-origin authentifié par
session. Pour une mise en production, remettre `@EnableWebSocketSecurity` et propager le jeton via
un `HandshakeInterceptor`.

## Configuration

Tout est surchargeable par variables d'environnement (voir `docker-compose.yml`) :

| Variable | Service | Défaut | Rôle |
|---|---|---|---|
| `MATRIX_BASE_URL` | adapter | `http://localhost:8008` | URL du homeserver |
| `MATRIX_SERVER_NAME` | adapter | `localhost` | nom de serveur Matrix |
| `ADAPTER_CRYPTO_KEY` | adapter | clé de démo | clé AES-256, base64, 32 octets |
| `ADAPTER_SERVICE_TOKEN` | adapter + BFF | `poc-shared-service-token` | secret partagé |
| `ADAPTER_BASE_URL` | BFF | `http://localhost:8081` | API REST de l'adapter |
| `ADAPTER_WS_URL` | BFF | `ws://localhost:8081/ws` | endpoint STOMP de l'adapter |
| `TZ` | les deux | `Europe/Paris` | fuseau du rendu serveur des heures |

Générer une nouvelle clé de chiffrement :

```bash
openssl rand -base64 32
```

## Développement

Build et tests hors Docker (JDK 21+ et Maven) :

```bash
mvn clean verify
```

Générer la Javadoc :

```bash
mvn javadoc:javadoc
```

Lancer un service seul, en pointant vers le Synapse du compose :

```bash
mvn -pl matrix-adapter spring-boot:run
```

### Endpoints de l'adapter

| Méthode | Chemin | Description |
|---|---|---|
| `GET` | `/api/v1/rooms/default` | identifiant du salon ; sert aussi de sonde de readiness |
| `GET` | `/api/v1/messages?limit=N` | historique déchiffré |
| `POST` | `/api/v1/messages` | publie un message (`202 Accepted`) |
| `WS` | `/ws` → `/topic/messages` | flux des messages confirmés par le homeserver |

Tous exigent l'en-tête `X-Service-Token` ; les deux endpoints de messages exigent en plus
`X-Chat-User`.

## Limites assumées

C'est un POC, et ces raccourcis sont volontaires :

* **Pas de TLS entre les conteneurs.** Activer `server.ssl.*` sur les deux services et placer un
  reverse proxy devant Synapse suffit — le code n'a pas à changer.
* **Secrets en dur** (clé AES, token de service, mots de passe Matrix) dans `application.yml` et
  `docker-compose.yml` : à sortir vers un vault.
* **Pas de rotation de clé** : le format `enc:v1:` n'embarque pas d'identifiant de clé. En changer
  rend illisible tout ce qui est déjà stocké.
* **Sessions Matrix en mémoire**, donc une seule instance d'adapter ; un token invalidé par le
  homeserver n'est pas renouvelé automatiquement.
* **Salon unique**, pas de pagination d'historique, pas d'indicateur de frappe ni d'accusé de
  lecture.
* **Registration ouverte** sur Synapse, pour que l'adapter provisionne les comptes tout seul.
* **Le chiffrement est fait par le serveur** : l'exploitant de l'adapter peut lire les messages.
  C'est le compromis demandé — pas d'E2EE côté client.
