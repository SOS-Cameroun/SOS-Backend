# Répartition du Travail : Équipe de 4 Développeurs Backend

Afin de maximiser l'efficacité de l'équipe et minimiser les conflits de code métier, le travail a été divisé par **domaines fonctionnels exclusifs (Bounded Contexts)**. Chaque développeur sera responsable de son domaine, englobant tout depuis la base de données (Repository) jusqu'aux points d'entrées (Controllers & Services).

---

## 👨‍💻 Développeur 1 : IAM, Profils & Notifications (Domaine Sécurité & Action Citoyenne Base)
**Responsabilité :** Gestion des identités, de l'onboarding, de la configuration sécurisée et des intégrations d'urgence externes (téléphonie).
* **Cas d'utilisation :**
  - **Citoyen / Onboarding :** UC01 (S'inscrire sans mot de passe), UC02 (Contacts d'urgence), UC03 (GPS)
  - **Citoyen / Paramètres & SOS :** UC40 (Pofil), UC41 (Gérer contacts d'urgence), UC42 (Délai avant lancement), UC26 (Configuration Widget/Bouton SOS), UC23 (Notifier Contacts via SMS/Call API).
  - **Admin / Paramètres :** UC90 (Profil/Mot de passe), UC91 (Configuration push/SMS notifications), UC92 (Authentification 2FA TOTP).
* **Directives techniques :**
  - Mettre en place la sécurité OTP sans mot de passe pour les citoyens et la gestion du 2FA classique (ex: base32, Google Authenticator) pour l'Admin.
  - S'interfacer avec les API de télécommunications (ex: Twilio) ou notifications Push (Firebase FCM) pour l'alerte des proches (UC23, UC91).

---

## 👨‍💻 Développeur 2 : Cœur Métier - Signalement, Temps Réel & Cartographie (Domaine Core & SIG)
**Responsabilité :** Le moteur critique de dépôt d'alertes, le calcul spatial avec PostGIS, et l'affichage temps-réel côté Dashboard.
* **Cas d'utilisation :**
  - **Citoyen / Signalement Classique :** UC10 (Type), UC15 (Joindre photo/vidéo via un service Bucket/S3), UC16 (Envoi de l'alerte validée).
  - **Citoyen / SOS d'urgence :** UC20 (Déclenchement instantané), UC21 (Compte à rebours 5s sur Backend ou validation Frontend), UC22 (Annuler alerte), UC24 (Transmettre GPS dynamique).
  - **Admin / Backoffice Core :** UC60 (Dashboard live alertes), UC61 (Validation d'alerte legit), UC62 (Rejet), UC64 (Visualisation géospatiale PostGIS).
* **Directives techniques :**
  - Maîtriser `hibernate-spatial` via JTS pour les requêtes de zones (trouver les alertes autour d'un point).
  - Implémenter le push Temps Réel vers les Dashboard métiers à l'aide de *Server-Sent Events (SSE)* ou de *WebSockets* avec WebFlux (UC60).
  - Traiter de manière asynchrone les uploads de preuves multi-part (UC15).

---

## 👨‍💻 Développeur 3 : Infrastructure IA & Moteur NLP (Domaine Intelligence & MLOps)
**Responsabilité :** Orchestration de l'intégration avec Google Colab/Ollama pour la transformation Voix/Texte, l'analyse LLM et la synthèse Texte/Voix.
* **Cas d'utilisation :**
  - **Citoyen / Assistance IA :** UC11 (Prise d'audio), UC12 (Whisper STT : Envoi vers backend d'inférence), UC13 (Prompting/Questions IA), UC14 (Extraction d'Entités NLP pour pré-remplissage formulaire).
  - **Citoyen & Admin / TTS VOCAL :** UC25 (Guider victime par la voix Coqui TTS), UC50 (Écoute Agent TTS), UC51 (Résumé oral alerte RAG), UC52 (Commande vocale Action), UC53 (Alerte proactive orale), UC63 (Affectation Agent via Score IA heuristique).
* **Directives techniques :**
  - Développer l'interface Spring AI : création des prompts, appel à l'API Mistral 7B pour la classification des mots STT (UC14, UC63, UC51).
  - Concevoir la proxyfication ou les files d'attentes (Kafka/RabbitMQ si trop coûteux) vers les GPUs externes (Google Colab/Python) gérant l'audio (Whisper / CoquiTTS).

---

## 👨‍💻 Développeur 4 : Communauté, Modération & Reporting (Domaine Forum & Analytique)
**Responsabilité :** La communication publique avec les citoyens, la modération d'évènements partagés, et l'export formel de preuves/statistiques.
* **Cas d'utilisation :**
  - **Citoyen / Échanges transverses :** UC30 (Lecture d'annonces de l'état), UC31 (Partage d'un indice en rapport avec une alerte locale).
  - **Admin / Forum & Modération :** UC70 (Publication annonce publique/zone avec Postgis polygon), UC71 (Approval/Refus Indices), UC72 (Retrait annonce).
  - **Admin / Stratégie & Données :** UC80 (Agrégation de requêtes statistiques par date, type, zone), UC81 (Générateur PDF formel de rapport).
* **Directives techniques :**
  - Intégrer une librairie de de génération documentaire robuste de type `JasperReports` ou `iText` pour la création d'exports PDF paginés et chiffrés (UC81).
  - Connecter l'UC70 à PostGIS pour cibler les notifications de l'annonce précisément sur les Citoyens situés sous un Polyglone particulier.
