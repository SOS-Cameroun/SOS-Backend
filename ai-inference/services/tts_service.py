"""
Service TTS (Text-To-Speech) — edge-tts
UC25, UC50-53 : synthèse vocale pour guidage et résumés
"""
import tempfile
import os
import edge_tts
from loguru import logger
from utils.config import settings


class TTSService:
    def __init__(self):
        self.voice = settings.TTS_VOICE
        logger.info(f"✅ Service TTS configuré avec la voix edge-tts : {self.voice}")

    async def synthesize(self, text: str) -> bytes:
        """
        Convertit du texte en audio MP3 (bytes) via edge-tts.
        Retourne les bytes du fichier audio.
        """
        communicate = edge_tts.Communicate(text, self.voice)
        
        with tempfile.NamedTemporaryFile(suffix=".mp3", delete=False) as tmp:
            tmp_path = tmp.name

        try:
            await communicate.save(tmp_path)
            with open(tmp_path, "rb") as f:
                return f.read()
        finally:
            if os.path.exists(tmp_path):
                os.unlink(tmp_path)

    async def synthesize_alert_summary(self, alerte_data: dict) -> bytes:
        """
        UC51 : génère un résumé vocal d'une alerte.
        """
        type_u = alerte_data.get("typeUrgence", "urgence")
        lieu = alerte_data.get("localisation", "lieu inconnu")
        victimes = alerte_data.get("nombreVictimes", 0)

        summary = (
            f"Alerte {type_u} signalée à {lieu}. "
            f"{victimes} victime(s) potentielle(s). "
            f"Intervention requise immédiatement."
        )
        return await self.synthesize(summary)


# Singleton
tts_service = TTSService()
