# TechStore IA Vendeur

Bienvenue sur le projet **TechStore IA Vendeur**, une application e-commerce intelligente conçue pour offrir une expérience client fluide et assistée par IA.

## Architecture du projet
Le projet se divise en deux parties distinctes :

*   **Frontend** : Interface utilisateur développée avec React et Vite, offrant un chat en temps réel et une gestion des commandes.
*   **Backend** : API robuste développée avec Quarkus (Java), intégrant une logique RAG (*Retrieval-Augmented Generation*) pour des réponses précises et sécurisées.

## Prérequis
*   **Node.js** (pour le frontend)
*   **Java 21+** et **Maven** (pour le backend)
*   **[Ollama](https://ollama.com/)** installé et lancé localement pour le moteur d'IA.

## Lancement du projet
Pour lancer l'application en mode développement, vous devez démarrer les deux services séparément dans deux terminaux distincts :

### 1. Lancer le Backend (Quarkus)
cd ia-vendeur
./mvnw quarkus:dev

### 2. Lancer le Frontend (React)
cd techstore-front
npm run dev

Une fois lancés, accédez à l'application via votre navigateur à l'adresse indiquée par le terminal React (généralement http://localhost:5173).