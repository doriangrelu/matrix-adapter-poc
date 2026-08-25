# POC · Chat Matrix (Synapse) wrappé par un micro-service Spring

Un homeserver **Matrix / Synapse** utilisé comme moteur de chat multi-salons, masqué derrière un
micro-service **adapter**, exposé aux navigateurs par un **BFF Thymeleaf** en **STOMP**, sécurisé
par Spring Security — avec les corps de messages chiffrés **côté serveur** avant stockage.

```
┌───────────┐  STOMP / WebSocket   ┌───────────┐   REST + SSE    ┌────────────────┐   HTTP CS-API   ┌─────────┐
│ navigateur│ ───────────────────► │  chat-bff │ ──────────────► │ matrix-adapter │ ──────────────► │ Synapse │
│           │ ◄─────────────────── │   :8080   │ ◄────────────── │     :8081      │ ◄────────────── │  :8008  │
└───────────┘ /user/queue/messages └───────────┘  /api/v1/stream └────────────────┘   1 sync/user   └─────────┘
                                          │        AES-256-GCM chiffre/déchiffre          │
                                          └──────────────► PostgreSQL ◄──────────────────┘
                                             comptes · sessions HTTP · sessions Matrix · curseurs
```

## Sommaire

- [Ce que le POC démontre](#ce-que-le-poc-démontre)
- [Démarrage](#démarrage)
- [Vérifier que Synapse ne voit que du chiffré](#vérifier-que-synapse-ne-voit-que-du-chiffré)
- [Architecture](#architecture)
- [Multi-salons : Matrix décide](#multi-salons--matrix-décide)
- [Chemin d'un message](#chemin-dun-message)
- [Sécurité](#sécurité)
- [Configuration](#configuration)
- [Développement](#développement)
- [Limites assumées](#limites-assumées)

## Ce que le POC démontre

| Exigence | Réalisation |
|---|---|
| Synapse comme système de chat | `matrixdotorg/synapse` en Docker ; comptes provisionnés au boot, salons créés par les utilisateurs |
| Micro-service adapter | `matrix-adapter` : toute la sémantique Matrix s'arrête dans `infrastructure/matrix` |
| Chiffrement serveur, pas E2EE client | AES-256-GCM appliqué par l'adapter — **Synapse ne stocke que du chiffré**, le navigateur ne fait aucune crypto |
| Communications en STOMP | navigateur ↔ BFF en STOMP, une seule souscription quel que soit le nombre de salons |
| **Multi-salons** | création, invitation, appartenance et cloisonnement délégués à Matrix |
| **Rien en mémoire** | comptes, sessions HTTP, sessions Matrix et curseurs de sync en PostgreSQL |
| BFF Thymeleaf | liste des salons, historique et composeur rendus côté serveur |
| Authentification | form login Spring Security sur les comptes stockés en base |
| STOMP sécurisé par Spring Security | `SecurityContextChannelInterceptor` + `AuthorizationChannelInterceptor`, `denyAll` par défaut |
| Clean architecture | `domain` / `application` / `infrastructure` / `presentation` dans les deux modules |

## Démarrage

**Prérequis** : Docker avec Compose v2+. Ni JDK ni Maven ne sont nécessaires — les images sont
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

| Écran de login | Compte Matrix |
|---|---|
| `alice` / `alice123` | `@alice:localhost` |
| `bob` / `bob123` | `@bob:localhost` |
| `carol` / `carol123` | `@carol:localhost` |

**Scénario de démonstration** : connectez-vous en `alice`, créez un salon en invitant `bob`, puis
ouvrez `bob` dans un autre navigateur. Le salon apparaît chez lui sans action de sa part —
l'invitation est acceptée automatiquement par son relais — et les messages circulent en temps réel.
Un message arrivant dans un salon non affiché badge simplement son entrée dans la liste.

**Pour arrêter** :

```bash
docker compose down
```

Ajoutez `-v` et supprimez `synapse-data/` et `postgres-data/` pour repartir de zéro.

## Vérifier que Synapse ne voit que du chiffré

Via l'adapter, le texte est en clair :

```bash
curl -s "http://localhost:8081/api/v1/rooms" -H "X-Service-Token: poc-shared-service-token" -H "X-Chat-User: alice"
```

En interrogeant Synapse directement, avec un vrai token Matrix, les mêmes messages sont illisibles :

```bash
curl -s -X POST http://localhost:8008/_matrix/client/v3/login -H "Content-Type: application/json" -d "{\"type\":\"m.login.password\",\"identifier\":{\"type\":\"m.id.user\",\"user\":\"alice\"},\"password\":\"alice-matrix-secret\"}"
```

En rejouant l'`access_token` obtenu sur `/_matrix/client/v3/rooms/{roomId}/messages`, les corps
ressemblent à :

```
enc:v1:sSjv0nGr+5H9GVT3d+h4TrZePOwOKFEOvEBQ7Ty2K07FtCuH6oBhbmDZR
```

Format : `enc:v1:base64(iv ‖ ciphertext ‖ tag)`, AES-256-GCM, IV de 12 octets tiré au hasard à
chaque message — deux fois le même texte ne produit jamais le même chiffré, et GCM étant un mode
authentifié, un corps altéré en base échoue au déchiffrement au lieu de revenir modifié.

### Pourquoi pas le chiffrement natif de Matrix ?

Le chiffrement Matrix (Olm/Megolm) est du E2EE entre *devices*, et il n'est pas atteignable depuis
Java : `libolm` est en fin de vie, `vodozemac` et `matrix-rust-sdk` n'ont pas de binding Java, et
**Pantalaimon** — le daemon de matrix.org qui servait précisément de pont pour les clients sans
crypto — est archivé. Chiffrer les corps nous-mêmes est la façon honnête de garder le homeserver
aveugle sans dépendre d'un composant abandonné. La contrepartie est explicite : la frontière de
confiance s'arrête à l'adapter, pas au poste de l'utilisateur.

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
| `MatrixSessionService` (adapter) | tous les use cases : chacun a besoin d'une session Matrix |
| `MessageProtectionService` (adapter) | `SendMessage`, `GetRoomHistory`, `RelayUserEvents` |
| `RoomMembershipService` (adapter) | `ListUserRooms`, `SendMessage`, `GetRoomHistory`, `InviteToRoom` |
| `UserRoomsService` (BFF) | `LoadWorkspace`, `SendChatMessage`, `OpenConversation` |

Use cases et services applicatifs sont des objets Java sans annotation : l'assemblage se fait dans
`infrastructure/config/*LayerConfiguration`, seul endroit où l'application rencontre Spring.

### Deux représentations d'un message

Le compilateur distingue ce qui est déchiffré de ce qui ne l'est pas :

| Type | Corps | Où |
|---|---|---|
| `ChatMessage` | texte clair | dans l'adapter et au-delà |
| `RoomEvent` | chiffré | tel que Synapse le stocke |

`MessageProtectionService` est le seul point de passage entre les deux.

### Rien en mémoire

| État | Où il vit |
|---|---|
| Comptes applicatifs | table `users` / `authorities`, lues par `JdbcUserDetailsManager` |
| Sessions HTTP | tables `SPRING_SESSION*`, via Spring Session JDBC |
| Utilisateurs de chat et mots de passe Matrix | table `chat_user` |
| Sessions Matrix (tokens) | table `matrix_session` |
| Position de lecture de chaque timeline | table `sync_cursor` |
| Salons, appartenance, invitations | **Matrix** — jamais dupliqués côté adapter |

Le schéma est créé par le conteneur PostgreSQL lui-même (`postgres/init.sql`), pas par les
applications : deux services qui démarrent en même temps ne peuvent donc pas se disputer
l'initialisation.

Seules restent en mémoire les **connexions vivantes** (sessions WebSocket, abonnés SSE), qui sont
par nature liées au processus et reconstruites à la reconnexion.

## Multi-salons : Matrix décide

L'adapter ne tient aucune table de salons. Il maintient **une boucle de synchronisation par
utilisateur**, chacune avec la session Matrix de cet utilisateur.

C'est ce qui rend le multi-salons simple : un message apparaît dans le `/sync` d'un utilisateur
précisément quand Matrix considère qu'il y a droit. Il n'y a donc aucun calcul de destinataires à
faire, et aucune liste d'appartenance à maintenir en double.

Conséquences concrètes :

* les salons sont créés par `POST /createRoom`, les invitations par `POST /rooms/{id}/invite` ;
* une invitation en attente est acceptée automatiquement par la boucle du destinataire ;
* lire ou écrire dans un salon non rejoint est refusé — vérifié auprès de Matrix, puis refusé une
  seconde fois par Matrix lui-même si on passait outre ;
* le BFF pousse sur `/user/queue/messages`, une **destination utilisateur** que Spring résout
  contre le principal de la session. Un navigateur souscrit **une seule fois**, quel que soit son
  nombre de salons, et il n'existe aucun `/topic/rooms/{id}` dont il faudrait autoriser
  l'abonnement salon par salon.

## Chemin d'un message

1. Le navigateur publie sur `/app/chat.send` avec `{roomId, body}`. L'auteur n'est **jamais** lu
   dans le payload : c'est le `Principal` de la session Spring Security.
2. `SendChatMessageUseCase` appelle l'adapter en REST (`X-Service-Token`, `X-Chat-User`).
3. `SendMessageUseCase` vérifie l'appartenance, chiffre le corps, puis l'envoie à Synapse **avec la
   session Matrix de l'auteur** — le homeserver enregistre donc le vrai auteur.
4. La boucle de sync de **chaque membre** voit l'événement, le déchiffre, et l'émet sur le flux SSE
   de l'adapter en nommant son destinataire.
5. Le BFF relaie vers `/user/queue/messages` de ce destinataire.

Rien n'est affiché en optimiste : **ce qui apparaît à l'écran est ce que le homeserver a réellement
stocké**.

### Pourquoi SSE entre l'adapter et le BFF

Ce lien portait auparavant un second étage STOMP complet — un broker dans l'adapter, un client
STOMP dans le BFF. Pour un flux **unidirectionnel et de service à service**, le broker, le
handshake et le modèle de session ne servaient à rien : un flux HTTP `text/event-stream` transporte
les mêmes événements, se lit avec le client HTTP du JDK, et l'adapter ne dépend plus du tout de
WebSocket. STOMP reste là où il est utile : entre le BFF et les navigateurs.

## Sécurité

* **Navigateur → BFF** : form login sur comptes en base (bcrypt), session HTTP persistée. Le
  handshake WebSocket passe par la même chaîne de filtres, donc la session STOMP hérite du
  principal authentifié.
* **Frames STOMP** : `MessageMatcherDelegatingAuthorizationManager` autorise explicitement
  `/app/**`, `/user/queue/messages` et `/user/queue/errors` ; `anyMessage().denyAll()` ferme le
  reste.
* **BFF → adapter** : secret partagé `X-Service-Token`, contrôlé sur l'API REST comme sur le flux
  SSE.
* **Adapter → Synapse** : l'adapter détient seul les mots de passe Matrix. Un utilisateur final n'a
  jamais de token Matrix, et l'en-tête `X-Chat-User` n'est honoré que pour une identité connue de
  la table `chat_user` — le token de service ne permet pas de choisir n'importe quel auteur.
* **Cloisonnement des salons** : décidé par Matrix, jamais réimplémenté ici.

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
| `ADAPTER_BASE_URL` | BFF | `http://localhost:8081` | API REST et flux SSE de l'adapter |
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | les deux | base `chatpoc` | PostgreSQL partagé |
| `TZ` | les deux | `Europe/Paris` | fuseau du rendu serveur des heures |

Générer une nouvelle clé de chiffrement :

```bash
openssl rand -base64 32
```

Ajouter un utilisateur : une ligne dans `chat_user` (identité Matrix) et une dans `users` +
`authorities` (compte applicatif). L'adapter l'enregistre sur Synapse au démarrage suivant.

## Développement

Build et tests hors Docker (JDK 21+ et Maven) :

```bash
mvn clean verify
```

Générer la Javadoc :

```bash
mvn javadoc:javadoc
```

### Endpoints de l'adapter

| Méthode | Chemin | Description |
|---|---|---|
| `GET` | `/api/v1/rooms` | salons rejoints par l'utilisateur |
| `POST` | `/api/v1/rooms` | crée un salon et invite ses premiers membres |
| `POST` | `/api/v1/rooms/{roomId}/invitations` | invite un utilisateur |
| `GET` | `/api/v1/rooms/{roomId}/messages?limit=N` | historique déchiffré |
| `POST` | `/api/v1/rooms/{roomId}/messages` | publie un message (`202 Accepted`) |
| `GET` | `/api/v1/stream` | flux SSE de tous les messages confirmés, avec leur destinataire |

Tous exigent l'en-tête `X-Service-Token` ; ceux qui agissent pour un utilisateur exigent en plus
`X-Chat-User`.

## Limites assumées

C'est un POC, et ces raccourcis sont volontaires :

* **Pas de TLS entre les conteneurs.** Activer `server.ssl.*` sur les deux services et placer un
  reverse proxy devant Synapse suffit — le code n'a pas à changer.
* **Secrets en dur** (clé AES, token de service, mots de passe Matrix en clair dans `chat_user`) :
  à sortir vers un vault.
* **Pas de rotation de clé** : le format `enc:v1:` n'embarque pas d'identifiant de clé. En changer
  rend illisible tout ce qui est déjà stocké.
* **Le chiffrement est fait par le serveur** : l'exploitant de l'adapter peut lire les messages.
  C'est le compromis demandé — pas d'E2EE côté navigateur.
* **Une boucle de sync par utilisateur**, donc une seule instance d'adapter et un modèle qui ne
  tient pas au-delà de quelques centaines d'utilisateurs. Un vrai déploiement passerait par un
  Application Service Matrix.
* **Lister les salons fait un appel d'état par salon** pour lire leur nom (N+1). Acceptable ici,
  à remplacer par un `/sync` filtré avec `room summaries`.
* **Synapse en SQLite** et registration ouverte, pour que l'adapter provisionne les comptes seul.
* Pas de pagination d'historique, d'indicateur de frappe ni d'accusé de lecture.
