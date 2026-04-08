"""
Service STT (Speech-To-Text) — faster-whisper
UC11 : réception audio
UC12 : transcription Whisper
"""
import tempfile
import os
from faster_whisper import WhisperModel
from loguru import logger
from utils.config import settings


class STTService:
    def __init__(self):
        logger.info(f"Chargement du modèle Whisper '{settings.WHISPER_MODEL}'...")
        # device="cpu" pour développement local, "cuda" si GPU disponible
        self.model = WhisperModel(
            settings.WHISPER_MODEL,
            device="cpu",
            compute_type="int8"  # Optimisation mémoire CPU
        )
        logger.info("✅ Whisper chargé.")

    def transcribe(self, audio_bytes: bytes, filename: str = "audio.wav") -> dict:
        """
        Transcrit un fichier audio en texte francophone.
        Retourne : { text, language, segments, duration }
        """
        # Écriture temporaire du fichier audio
        with tempfile.NamedTemporaryFile(
            suffix=os.path.splitext(filename)[-1] or ".wav",
            delete=False
        ) as tmp:
            tmp.write(audio_bytes)
            tmp_path = tmp.name

        try:
            segments, info = self.model.transcribe(
                tmp_path,
                language="fr",           # Forcer le français
                beam_size=5,
                vad_filter=True,         # Filtre silence automatique
            )
            segments_list = [
                {"start": s.start, "end": s.end, "text": s.text.strip()}
                for s in segments
            ]
            full_text = " ".join(s["text"] for s in segments_list)

            return {
                "text": full_text,
                "language": info.language,
                "language_probability": round(info.language_probability, 3),
                "duration": info.duration,
                "segments": segments_list,
            }
        finally:
            os.unlink(tmp_path)


# Singleton — chargé une seule fois au démarrage
stt_service = STTService()
