"""
Router TTS — UC25, UC50-53
POST /tts/synthesize : génère de la voix à partir d'un texte simple
POST /tts/alert-summary : génère de la voix depuis un objet JSON métier
"""
from fastapi import APIRouter, HTTPException
from fastapi.responses import Response
from pydantic import BaseModel
from services.tts_service import tts_service

router = APIRouter()

class TTSRequest(BaseModel):
    text: str

@router.post("/synthesize")
async def synthesize_text(req: TTSRequest):
    """UC25 : Convertit le texte brut en audio MP3 via edge-tts."""
    if not req.text.strip():
        raise HTTPException(400, "Le texte ne peut pas être vide")

    try:
        audio_bytes = await tts_service.synthesize(req.text)
        # edge-tts génère du mp3 (avec la méthode save par défaut)
        return Response(content=audio_bytes, media_type="audio/mpeg")
    except Exception as e:
        raise HTTPException(500, f"Erreur de synthèse TTS : {str(e)}")

@router.post("/alert-summary")
async def synthesize_alert(alerte: dict):
    """UC51 : Génère un résumé audio pour une alerte."""
    try:
        audio_bytes = await tts_service.synthesize_alert_summary(alerte)
        return Response(content=audio_bytes, media_type="audio/mpeg")
    except Exception as e:
        raise HTTPException(500, f"Erreur de résumé TTS : {str(e)}")
