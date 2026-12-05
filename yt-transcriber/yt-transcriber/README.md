# YouTube -> Transcript -> Professional Document (Spring AI)

## Prerequisites (all free)
- Java 21, Maven
- yt-dlp and ffmpeg on PATH  (winget install yt-dlp ; winget install ffmpeg)
- Docker Desktop (for the local Whisper server)
- Ollama (for the local LLM that writes the document): https://ollama.com

## Start the services
1. Whisper server:
   docker run -p 8000:8000 ghcr.io/speaches-ai/speaches:latest-cpu
   curl.exe -X POST http://localhost:8000/v1/models/Systran/faster-whisper-small
2. Ollama (runs in background after install):
   ollama pull llama3.1
   (low RAM? use llama3.2 and change spring.ai.ollama.chat.options.model)
3. App:
   mvn spring-boot:run

## Use
Open http://localhost:8080 , paste a YouTube link, press Enter.
You get the transcript, a formatted document, and a Download PDF button.

## API
POST /api/transcribe  {"url": "..."}   -> {"transcript": "..."}
POST /api/document    {"text": "..."}  -> {"markdown": "...", "html": "..."}
POST /api/pdf         {"text": "<markdown>"} -> PDF file
