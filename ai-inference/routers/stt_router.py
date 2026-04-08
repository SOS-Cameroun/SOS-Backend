"""
Router STT — UC11, UC12
POST /stt/transcribe : reçoit un fichier audio, retourne le texte transcrit
POST /stt/analyze   : transcription + extraction d'entités (NER) en un seul appel
"""
from fastapi import APIRouter, UploadFile, File, HTTPException
from services.stt_service import stt_service
from services.nlp_service import nlp_service

router = APIRouter()


@router.post("/transcribe")
async def transcribe_audio(audio: UploadFile = File(...)):
    """
    UC12 — Whisper STT : convertit l'audio en texte.
    Formats acceptés : wav, mp3, ogg, m4a, webm
    """
    allowed = {"audio/wav", "audio/mpeg", "audio/ogg", "audio/webm",
               "audio/mp4", "application/octet-stream"}
    if audio.content_type and audio.content_type not in allowed:
        raise HTTPException(400, f"Format non supporté : {audio.content_type}")

    audio_bytes = await audio.read()
    if not audio_bytes:
        raise HTTPException(400, "Fichier audio vide")

    result = stt_service.transcribe(audio_bytes, audio.filename or "audio.wav")
    return {"status": "ok", **result}


@router.post("/analyze")
async def analyze_audio(audio: UploadFile = File(...)):
    """
    UC12 + UC14 — Transcription + extraction d'entités NLP en un seul appel.
    Utilisé pour pré-remplir automatiquement le formulaire d'alerte.
    """
    audio_bytes = await audio.read()
    transcription = stt_service.transcribe(audio_bytes, audio.filename or "audio.wav")
    entities = nlp_service.extract_entities(transcription["text"])

    return {
        "status": "ok",
        "transcription": transcription,
        "entities": entities,
    }
