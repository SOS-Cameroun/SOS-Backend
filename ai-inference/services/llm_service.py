import logging
import ollama
import os
import json

logger = logging.getLogger("ai-inference.llm")

class LLMService:
    def __init__(self):
        # On utilise phi3 ou mistral comme modèle local via Ollama
        self.model = os.getenv("OLLAMA_MODEL", "phi3")
        logger.info(f"✅ Service LLM initialisé (Modèle configuré : {self.model})")

    def generate_response(self, prompt: str, system_prompt: str = "") -> str:
        """
        Envoie un prompt au serveur local Ollama (UC13, UC51)
        """
        logger.info(f"🧠 Appel LLM ({self.model}) en cours...")
        try:
            messages = []
            if system_prompt:
                messages.append({"role": "system", "content": system_prompt})
            messages.append({"role": "user", "content": prompt})
            
            response = ollama.chat(model=self.model, messages=messages)
            return response['message']['content']
        except Exception as e:
            logger.error(f"❌ Erreur LLM : {e}")
            raise RuntimeError(f"Ollama backend error: {str(e)}")

    def extract_entities(self, text: str) -> dict:
        """
        Utilise le LLM pour extraire le type d'incident et la gravité (UC14, UC63).
        Force une sortie JSON.
        """
        system_p = (
            "Tu es un assistant IA d'urgence médical et sécuritaire. "
            "Extrait le type_incident (ex: 'incendie', 'malaise', 'accident', 'agression'), "
            "la gravite (cririque, haute, moyenne, faible) et le lieu si mentionné du texte fourni."
            "Réponds UNIQUEMENT avec un objet JSON valide contenant ces 3 clés."
        )
        try:
            res = self.generate_response(text, system_p)
            # Nettoyage grossier pour parser le JSON au cas où le modèle ajoute du texte
            if "```json" in res:
                res = res.split("```json")[-1].split("```")[0].strip()
            
            return json.loads(res)
        except Exception as e:
            logger.error(f"Failed to parse entities JSON: {e}")
            return {"type_incident": "Inconnu", "gravite": "Moyenne", "lieu": None}

    def process_voice_action(self, text: str) -> dict:
        """
        Transforme une commande vocale brute en une action structurée (UC52).
        """
        system_p = (
            "Tu écoutes un agent de centre d'urgence. "
            "Convertis son ordre en JSON avec la clé 'action' (parmi: affecter_agent, rejeter_alerte, valider_alerte) "
            "et 'parametres' (ex: id de l'alerte). Renvoie UNIQUEMENT le JSON."
        )
        try:
            res = self.generate_response(text, system_p)
            if "```json" in res:
                res = res.split("```json")[-1].split("```")[0].strip()
            return json.loads(res)
        except Exception as e:
            logger.error(f"Failed to parse action JSON: {e}")
            return {"action": "inconnu", "parametres": {}}

# Instance Singleton
llm_service = LLMService()
