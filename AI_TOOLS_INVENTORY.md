# 🛠️ Inventaire des Outils & Stratégie d'Apprentissage IA

Ce document liste les outils à installer, leur manipulation technique et la méthode pour "entraîner" l'IA à votre métier.

---

## 1. Inventaire des Outils (À Télécharger)

### A. Le Cœur de l'Inférence : Ollama
Ollama est l'outil indispensable pour faire tourner des LLM localement sans serveur externe.
- **Installation** : `curl -fsSL https://ollama.com/install.sh | sh`
- **Modèles à télécharger** :
    - `ollama pull llama3.1` (Utilisé par Spring Boot pour la logique générale)
    - `ollama pull mistral` (Utilisé par Python pour l'extraction de données)
    - `ollama pull llava` (Facultatif, pour l'analyse d'images future)

### B. Microservice IA (Python 3.10+)
Le moteur de traitement du signal et NLP.
- **Bibliothèques clés** :
    - `faster-whisper` : Transcription audio ultra-rapide.
    - `edge-tts` : Synthèse vocale fluide.
    - `spacy` : Analyse de texte française (`fr_core_news_sm`).
    - `fastapi` & `uvicorn` : Pour exposer les API.

### C. Backend & Infrastructure
- **Java 21 + Spring Boot 3.3+** : Framework principal.
- **RabbitMQ** : Pour la file d'attente des tâches IA (indispensable pour ne pas saturer la RAM).
- **PostgreSQL + PostGIS + PGVector** : Base de données géographique et vectorielle.

---

## 2. Manipulation & Orchestration

### Comment ils interagissent ?
1. **Ollama** tourne en tant que service d'arrière-plan (`systemd`).
2. **Spring Boot** utilise la dépendance `spring-ai-ollama-starter` pour envoyer des requêtes à Ollama.
3. **Python** est lancé via un environnement virtuel (`venv`) et communique par REST ou RabbitMQ.

### Commandes de base
- Tester Ollama : `ollama run llama3.1 "Bonjour, qui es-tu ?"`
- Lancer le service Python : `uvicorn main:app --port 8001`
- Lancer le backend : `./mvnw spring-boot:run`

---

## 3. Stratégie d'"Entraînement" (Tuning)

Avec **8GB à 16GB de RAM**, l'entraînement classique (Deep Learning) est trop lourd. Nous utilisons donc des méthodes plus agiles :

### A. Le RAG (Retrieval Augmented Generation) — L'apprentissage par la donnée
Au lieu d'entraîner le modèle, on lui donne une "mémoire externe".
- **Principe** : Vous mettez vos manuels de premiers secours et protocoles de gendarmerie dans **PostgreSQL (PGVector)**.
- **Manipulation** : Quand une question est posée, le système cherche les 3 paragraphes les plus pertinents et les donne au LLM comme contexte.
- **Résultat** : L'IA répond comme un expert camerounais sans avoir été ré-entraînée.

### B. Le Prompt Engineering (Le "Dressage")
On "entraîne" l'IA en lui donnant un script d'identité strict.
- **Exemple** : *"Tu es l'assistant SOS-Cameroun. Réponds uniquement en français, sois calme et aide la victime à identifier le danger."*

### C. Fine-Tuning (Apprentissage Spécifique)
Si le modèle doit apprendre un jargon très local (argot camerounais, lieux spécifiques) :
- On utilisera des modèles **LoRA** (Low-Rank Adaptation) qui sont des "petits fichiers" d'apprentissage qui se greffent sur Llama 3.1.
- **Manipulation** : On entraîne ces fichiers sur un GPU (comme Google Colab) et on les charge dans Ollama.

---

> [!TIP]
> **Priorité n°1** : Commencez par installer **Ollama** et téléchargez `llama3.1`. C'est le test de performance immédiat pour votre machine.
