# Mission - Analyse, concevez et proposez une application full-stack

## Sommaire

- [Mission - Analyse, concevez et proposez une application full-stack](#mission---analyse-concevez-et-proposez-une-application-full-stack)
  - [Sommaire](#sommaire)
  - [Contexte](#contexte)
  - [Livrables attendus](#livrables-attendus)
  - [Prérequis](#prérequis)
  - [Démarrage rapide (3 commandes)](#démarrage-rapide-3-commandes)
  - [Runbook reproductible PoC](#runbook-reproductible-poc)
    - [1. Se placer dans le projet PoC](#1-se-placer-dans-le-projet-poc)
    - [2. Compiler et lancer les tests](#2-compiler-et-lancer-les-tests)
    - [3. Vérifier la qualité globale (tests + couverture)](#3-vérifier-la-qualité-globale-tests--couverture)
    - [4. Démarrer l'application](#4-démarrer-lapplication)
  - [Tests fonctionnels](#tests-fonctionnels)
    - [Test WebSocket (chat temps réel)](#test-websocket-chat-temps-réel)
    - [Tests REST (automatisation)](#tests-rest-automatisation)
  - [Qualité logicielle et preuves](#qualité-logicielle-et-preuves)
  - [Architecture PoC](#architecture-poc)
  - [Structure de données](#structure-de-données)
  - [Bonnes pratiques appliquées](#bonnes-pratiques-appliquées)
  - [Limites du PoC](#limites-du-poc)
  - [Dépannage rapide](#dépannage-rapide)

## Contexte

Ce repository centralise les livrables de la mission autour du projet Your Car Your Way:

- analyse des besoins
- proposition d'architecture
- preuve de concept exécutable

## Livrables attendus

- Cahier des charges (PDF): [livrable/Cahier_des_charges.pdf](livrable/Cahier_des_charges.pdf)
- Architecture (PDF): [livrable/architecture.pdf](livrable/architecture.pdf)
- Code de la preuve de concept: [poc_app](poc_app)

## Prérequis

Environnement standard demandé:

- JDK 17+
- Maven 3.9+

Vérification locale conseillée:

```powershell
java -version
mvn -version
```

## Démarrage rapide (3 commandes)

Si tu veux juste lancer vite et valider que tout fonctionne:

```powershell
cd poc_app
mvn test
mvn spring-boot:run
```

Puis ouvrir:

- http://localhost:8080/chat.html

## Runbook reproductible PoC

Exécuter les commandes ci-dessous dans cet ordre.

### 1. Se placer dans le projet PoC

```powershell
cd poc_app
```

### 2. Compiler et lancer les tests

```powershell
mvn test
```

Résultat attendu:

- BUILD SUCCESS

### 3. Vérifier la qualité globale (tests + couverture)

```powershell
mvn verify
```

Résultat attendu:

- BUILD SUCCESS
- Quality gate JaCoCo validé (couverture ligne >= 70%)

### 4. Démarrer l'application

```powershell
mvn spring-boot:run
```

Résultat attendu:

- application disponible sur http://localhost:8080

## Tests fonctionnels

### Test WebSocket (chat temps réel)

Ouvrir:

- http://localhost:8080/chat.html

Scénario minimal:

1. Saisir un identifiant de session (ex: session-001)
2. Se connecter
3. Envoyer un message
4. Vérifier l'affichage instantané dans l'historique

### Tests REST (automatisation)

```powershell
curl -X POST http://localhost:8080/api/chat/send -H "Content-Type: application/json" -d '{"sessionId":"session-001","authorName":"Alice","content":"Bonjour","fromClient":true}'
curl http://localhost:8080/api/chat/session-001/history
curl http://localhost:8080/api/chat/all
curl http://localhost:8080/health
```

Résultats attendus:

- POST /api/chat/send: message accepté
- GET /api/chat/session-001/history: historique retourné
- GET /api/chat/all: messages disponibles
- GET /health: HTTP 200

## Qualité logicielle et preuves

Preuves exploitables en soutenance après exécution:

- rapports tests: [poc_app/target/surefire-reports](poc_app/target/surefire-reports)
- rapport couverture: [poc_app/target/site/jacoco/index.html](poc_app/target/site/jacoco/index.html)
- artefact build: [poc_app/target](poc_app/target)

## Architecture PoC

Architecture en couches:

- présentation: controllers REST/WebSocket + DTO
- application: services métier
- domaine: modèles, règles, contrats repository
- infrastructure: configuration WebSocket, repositories in-memory

Code source:

- [poc_app/src/main/java/com/ycw/poc](poc_app/src/main/java/com/ycw/poc)

## Structure de données

Script SQL fourni:

- [poc_app/src/main/resources/schema.sql](poc_app/src/main/resources/schema.sql)

Le script inclut:

- tables de référence métier
- tables de chat
- index de performance
- données de démonstration

## Bonnes pratiques appliquées

- architecture en couches
- validation d'entrée
- gestion centralisée des erreurs
- tests unitaires et intégration
- quality gate automatisé sur la couverture
- documentation exécutable pour développeur junior

## Limites du PoC

- objectif principal: valider la faisabilité technique
- stockage chat en mémoire pour simplifier la démonstration
- interface front volontairement minimale
- périmètre sécurité/observabilité non exhaustif production

## Dépannage rapide

Si le port 8080 est déjà utilisé:

- arrêter le processus local qui écoute sur 8080

Si Maven échoue:

- vérifier java -version et mvn -version
- relancer depuis [poc_app](poc_app)

Si le chat ne se connecte pas:

- vérifier que l'application est démarrée
- vérifier l'accès à http://localhost:8080/chat.html


