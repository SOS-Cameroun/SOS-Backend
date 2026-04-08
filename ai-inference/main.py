"""
SOS-Cameroun — AI Inference Microservice
Point d'entrée FastAPI : gère STT (Whisper), TTS (CoquiTTS), NLP (spaCy)
"""
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager
import logging

from routers import stt_router, tts_router, nlp_router, health_router
from utils.config import settings

# ---------------------------------------------------------------------------
# Logging
# ---------------------------------------------------------------------------
logging.basicConfig(level=settings.LOG_LEVEL.upper())
logger = logging.getLogger("ai-inference")


# ---------------------------------------------------------------------------
# Lifecycle (chargement des modèles au démarrage)
# ---------------------------------------------------------------------------
@asynccontextmanager
async def lifespan(app: FastAPI):
    logger.info("🚀 Démarrage du microservice AI Inference...")
    # Les services sont instanciés en singleton lors du premier import
    from services.stt_service import stt_service
    from services.tts_service import tts_service
    from services.nlp_service import nlp_service
    logger.info("✅ Tous les modèles sont chargés.")
    yield
    logger.info("⏹️ Arrêt du microservice AI Inference.")


# ---------------------------------------------------------------------------
# App
# ---------------------------------------------------------------------------
app = FastAPI(
    title="SOS-Cameroun AI Inference",
    description="Microservice Python : Whisper STT · CoquiTTS · spaCy NER · Ollama LLM",
    version="1.0.0",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # Restreindre en production
    allow_methods=["*"],
    allow_headers=["*"],
)

# Inclusion des routeurs
app.include_router(health_router.router, tags=["Health"])
app.include_router(stt_router.router, prefix="/stt", tags=["STT — Whisper"])
app.include_router(tts_router.router, prefix="/tts", tags=["TTS — CoquiTTS"])
app.include_router(nlp_router.router, prefix="/nlp", tags=["NLP — spaCy"])
