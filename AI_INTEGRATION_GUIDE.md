# 🧠 Guide d'Intégration LLM & IA — SOS-Cameroun

Ce document détaille l'architecture, le fonctionnement technique et les directives d'intégration pour les services d'IA du projet **SOS-Cameroun**.

---

## 1. Architecture Globale

L'IA est intégrée via une architecture hybride composée de deux services principaux pilotant un moteur d'inférence local (**Ollama**).

### Schéma de Communication
```mermaid
graph TD
    Frontend[Frontend - Moblie/Web] <--> Spring[Backend Spring Boot - Port 8080]
    Spring <--> Ollama[Ollama Engine - Port 11434]
    Spring <--> Python[Microservice AI Inference - Port 8001]
    Python <--> Ollama
    Python --- RabbitMQ[RabbitMQ - Async Tasks]
```

- **Spring Boot (Orchestrateur)** : Gère la logique métier, la sécurité (IAM) et les interactions LLM simples via *Spring AI*.
- **Microservice Python (FastAPI)** : Gère les tâches lourdes de signal processing (Audio -> Texte, Texte -> Audio) et le NLP complexe (spaCy).
- **Ollama** : Serveur d'inférence universel hébergeant les modèles de langage (LLM).

---

## 2. Stack Technique & Modèles

| Composant | Technologie | Modèle / Usage |
| :--- | :--- | :--- |
| **LLM (Orchestration)** | Spring AI | `llama3.1` |
| **LLM (Inférence/Extraction)** | Ollama / Python | `mistral:7b` |
| **STT (Speech-to-Text)** | faster-whisper | `whisper-base` |
| **TTS (Text-to-Speech)** | Edge-TTS / Coqui | `fr-FR-DeniseNeural` |
| **NLP (Extraction)** | spaCy | Reconnaissance d'entités (NER) |

---

## 3. Flux de Travail Techniques

### A. Signalement Vocal (STT -> LLM -> DB)
1. **Frontend** envoie un fichier audio `.wav` ou `.mp3` au Backend Spring.
2. **Spring** transmet l'audio au **Microservice Python** via `POST /stt/transcribe`.
3. **Python (Whisper)** retourne le texte transcrit.
4. **Spring** appelle le **LLM (Ollama)** pour extraire les informations structurées (Type d'incident, Gravité, Lieu).
5. **Spring** pré-remplit le formulaire de signalement et le renvoie au **Frontend** pour validation.

### B. Assistance aux Victimes (RAG / Chat)
1. **Frontend** envoie une question textuelle ou vocale.
2. **Spring** utilise un prompt système enrichi par le contexte (RAG) pour générer une réponse via `llama3.1`.
3. Si l'interaction est vocale, la réponse textuelle est envoyée à **Python** via `POST /tts/synthesize` pour générer un fichier audio.

---

## 4. Contrats d'API Clés (Microservice Python)

### 🎙️ Transcription (STT)
- **Endpoint** : `POST /stt/transcribe`
- **Input** : `file: UploadFile`
- **Output** : `{ "text": "Au secours, il y a un incendie à Bastos !" }`

### 🧠 Extraction LLM (Structuration)
- **Endpoint** : `POST /llm/extract`
- **Input** : `{ "prompt": "Texte brut de l'alerte" }`
- **Output** : 
```json
{
  "type_incident": "incendie",
  "gravite": "haute",
  "lieu": "Bastos"
}
```

### 🔊 Synthèse Vocale (TTS)
- **Endpoint** : `POST /tts/generate`
- **Input** : `{ "text": "Les secours sont en route." }`
- **Output** : Fichier Binaire (Audio stream)

---

## 5. Guide de Collaboration Frontend

Pour garantir une intégration fluide, les développeurs frontend doivent suivre ces règles :

### 1. Gestion de l'Audio
- **Format préconisé** : `.wav` (Mono, 16kHz) pour une transcription optimale.
- **Micro-interactions** : Afficher un indicateur visuel (onde sonore) pendant que l'IA "réfléchit" (latence de 2-5s selon le matériel).

### 2. Interaction API
- **Directives** : Ne jamais appeler le Microservice Python (8001) directement. Passer systématiquement par **Spring Boot (8080)** pour des raisons de sécurité et de journalisation.
- **Temps Réel** : Pour le Dashboard Admin (Suivi des alertes), utilisez les **Server-Sent Events (SSE)** fournis par Spring WebFlux pour recevoir les mises à jour IA instantanément.

### 3. Gestion des Erreurs
- L'IA peut parfois "halluciner" ou échouer à extraire des données. Le Frontend doit toujours permettre à l'utilisateur de **modifier manuellement** les champs pré-remplis par l'IA.

---

## 6. Interaction avec les Développeurs Frontend (Best Practices)

Pour une collaboration efficace entre le Backend IA et le Frontend :

1.  **Documentation Synchrone** : Le backend doit fournir un accès au **Swagger UI** (généralement sur `http://localhost:8080/api/documentation`) pour que les frontend devs puissent tester les formats JSON attendus sans attendre le code métier fini.
2.  **Mocks et Stubs** : Avant que les modèles lourds (Whisper/Llama) ne soient opérationnels sur les serveurs de dev, fournissez des **réponses simulées (Mocks)** pour ne pas bloquer le développement des interfaces.
3.  **Logs Partagés** : Utilisez un identifiant de session commun pour chaque alerte vocal afin de pouvoir tracer ensemble une erreur qui irait du Frontend -> Spring -> Python et retour.
4.  **Feedback Loop** : Les frontend devs sont vos premiers testeurs. S'ils constatent que l'IA met trop de temps à répondre, discutez de la mise en place de **Progressive Loading** ou de messages d'attente créatifs.

---

## 7. Stratégie Anti-Canulard (Détection de Fausses Alertes)

L'IA joue un rôle de filtre critique pour protéger les ressources de secours contre les canulards.

### A. Analyse de Cohérence Sémantique & Acoustique
- **Validation Vocale** : Le microservice Python peut analyser le "sentiment" et le niveau de stress. Une alerte "grave" rapportée avec un ton calme ou moqueur est automatiquement signalée.
- **Vérification du Bruit de Fond** : Si une victime déclare être dans une zone de combat ou d'incendie, l'IA vérifie la présence de bruits caractéristiques (explosions, craquements) via des modèles de classification audio.

### B. Validation Croisée Spatiale (Social Validation)
- **Corrélation Automatique** : Si une alerte est reçue, l'IA cherche instantanément d'autres alertes similaires dans un rayon de 500m. 
    - *Indice de confiance élevé* : Plusieurs alertes concordantes.
    - *Indice de confiance faible* : Alerte isolée décrivant un événement majeur sans aucun autre signalement.

### C. Scoring de Réputation du Citoyen
- Le backend maintient un **score de fiabilité** pour chaque utilisateur. L'IA ajuste la priorité de l'alerte en fonction du passif de l'émetteur (historique d'alertes validées vs rejets).

---

## 8. Innovations Clés : L'IA au Cœur de l'Expérience

1.  **Guidage Proactif par la Voix (RAG Médical)** : En attendant les secours, l'IA (via TTS) dicte les gestes de premiers secours à la victime en fonction de l'incident détecté.
2.  **Smart Dispatching (Affectation Intelligente)** : [UC63] Analyse des compétences et proximité des agents pour suggérer le meilleur intervenant.
3.  **Dashboard Admin "Voice-Operated"** : [UC52] Pilotage de l'interface à la voix pour les agents du centre d'urgence.
4.  **Vision par Ordinateur (Preuves Visuelles)** : Utilisation de modèles (YOLO/CLIP) pour confirmer la présence de fumée, blessures ou armes sur les photos jointes.

---

## 9. Confidentialité & Protection des Données (Privacy by Design)

Étant donné la sensibilité du domaine (Urgences), l'IA est configurée pour respecter la vie privée :

- **Inférence Locale** : Aucune donnée vocale ou textuelle ne quitte l'infrastructure locale (pas d'appels OpenAI/Google). Ollama et Whisper tournent à 100% On-Premise.
- **Anonymisation** : Le service NLP peut être configuré pour anonymiser les noms propres dans les transcriptions stockées de manière permanente.

---

> [!IMPORTANT]
> **Performance** : Le projet tourne sur des ressources limitées (8GB - 16GB RAM). Il est crucial de ne pas surcharger les appels simultanés au LLM. Le Backend utilise des files d'attente pour lisser la charge.
