# DolphyAI: YouTube to Transcript to Professional Document

Paste a YouTube link, press Enter, and get a transcript plus a professionally formatted document you can download as a PDF. Built with Java, Spring Boot and Spring AI. Everything runs locally.

See **START-GUIDE.md** for the full step-by-step setup, the project structure and troubleshooting.

## Quick start
1. Install Java 21, Maven, yt-dlp, ffmpeg and Docker Desktop (with Docker Model Runner, host-side TCP on port 12434).
2. Start the Whisper server:
   `docker run -p 8000:8000 ghcr.io/speaches-ai/speaches:latest-cpu`
3. Pull the LLM: `docker model pull ai/qwen3:4b`
4. Run the app: `mvn spring-boot:run`
5. Open http://localhost:8080

## Structure
- Backend: `src/main/java/.../{config,controller,service,dto,exception,util}`
- Prompts and PDF style: `src/main/resources/{prompts,pdf}`
- Frontend: `src/main/resources/static/{css,js,assets}`
