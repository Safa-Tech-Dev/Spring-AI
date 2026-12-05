# DolphoAI: YouTube to Transcript to Professional Document

A web app built with **Java Spring Boot + Spring AI**. Paste a YouTube link, press Enter, and get:

1. A full **transcript** of the video
2. A **professional, well-organized document** written from that transcript
3. A **PDF download** of the document

Everything runs on your own machine using free tools.

---

## 1. How it works

```
YouTube URL
    |
    v
[yt-dlp]  downloads the audio
    |
    v
[Spring AI -> faster-whisper server]  speech to text  ->  TRANSCRIPT
    |
    v
[Spring AI -> Docker Model Runner LLM]  writes structured Markdown  ->  DOCUMENT
    |
    v
[commonmark + openhtmltopdf]  HTML preview + styled PDF
```

The generated document has these sections: Title, Executive Summary, Key Takeaways, Detailed Notes, Action Items (if any) and Conclusion. Long videos are split into chunks, summarized into notes, and then the final document is written from those notes.

## 2. Technology stack

| Part | Tool | Cost |
|---|---|---|
| Backend | Spring Boot 3.5, Spring AI (layered: controller, service, dto) | Free |
| Audio download | yt-dlp, ffmpeg | Free |
| Speech to text | faster-whisper via the `speaches` Docker image | Free |
| Document writing | Docker Model Runner (for example `ai/qwen3:4b`) | Free |
| PDF export | commonmark + openhtmltopdf | Free |
| Frontend | One static HTML page | Free |

## 3. Project structure

The backend follows a layered design (controller -> service -> external tools). The frontend is split into HTML, CSS and JavaScript modules.

```
yt-transcriber/
|-- pom.xml
|-- README.md
|-- START-GUIDE.md
|-- .gitignore
`-- src/
    |-- main/
    |   |-- java/com/dolphyai/yttranscriber/
    |   |   |-- YtTranscriberApplication.java      app entry point
    |   |   |-- config/
    |   |   |   `-- AppProperties.java             typed settings (dolphyai.*)
    |   |   |-- controller/
    |   |   |   |-- TranscriptionController.java   POST /api/transcribe
    |   |   |   `-- DocumentController.java        POST /api/document, /api/pdf
    |   |   |-- service/
    |   |   |   |-- AudioDownloadService.java      runs yt-dlp
    |   |   |   |-- TranscriptionService.java      audio -> text (Spring AI)
    |   |   |   |-- DocumentGeneratorService.java  text -> Markdown (LLM)
    |   |   |   |-- MarkdownService.java           Markdown -> safe HTML
    |   |   |   `-- PdfService.java                Markdown -> styled PDF
    |   |   |-- dto/                               request and response records
    |   |   |   |-- UrlRequest.java
    |   |   |   |-- TextRequest.java
    |   |   |   |-- TranscriptResponse.java
    |   |   |   |-- DocumentResponse.java
    |   |   |   `-- ErrorResponse.java
    |   |   |-- exception/                         custom errors + one JSON error handler
    |   |   |   |-- GlobalExceptionHandler.java
    |   |   |   |-- InvalidYoutubeUrlException.java
    |   |   |   |-- AudioDownloadException.java
    |   |   |   `-- PdfGenerationException.java
    |   |   `-- util/
    |   |       |-- Errors.java                    readable error messages
    |   |       `-- TempFiles.java                 temp folder cleanup
    |   `-- resources/
    |       |-- application.properties             all configuration
    |       |-- prompts/
    |       |   |-- document-system.txt            prompt that writes the document
    |       |   `-- notes-system.txt               prompt for chunk notes (long videos)
    |       |-- pdf/
    |       |   `-- document.css                   PDF styling
    |       `-- static/                            frontend (served at http://localhost:8080)
    |           |-- index.html                     page markup
    |           |-- css/
    |           |   |-- variables.css             colors, dark mode, base styles
    |           |   |-- layout.css                hero, input card, page layout
    |           |   |-- components.css            buttons, stepper, tabs, document paper
    |           |   `-- print.css                 Print / Save as PDF layout
    |           |-- js/
    |           |   |-- app.js                    entry point: state and events
    |           |   |-- api.js                    calls to the backend
    |           |   |-- ui.js                     DOM updates
    |           |   `-- utils.js                  small helpers
    |           `-- assets/
    |               `-- favicon.svg
    `-- test/java/com/example/yttranscriber/service/
        |-- MarkdownServiceTest.java
        |-- AudioDownloadServiceTest.java
        `-- PdfServiceTest.java
```

### What each layer does

| Layer | Folder | Responsibility |
|---|---|---|
| Controller | `controller/` | Receives HTTP requests and returns responses. No business logic. |
| Service | `service/` | The actual work: download audio, transcribe, write the document, build the PDF. |
| DTO | `dto/` | Simple records for what goes in and out of the API. |
| Exception | `exception/` | Custom errors, plus one handler that turns them into clean JSON messages. |
| Config | `config/` | Typed settings read from `application.properties`. |
| Util | `util/` | Small reusable helpers. |
| Prompts | `resources/prompts/` | LLM instructions kept as text files, so you can tune the document style without touching Java. |
| Frontend | `resources/static/` | HTML, CSS and JavaScript modules, served by Spring Boot. |

### Where to change things

| I want to... | Edit this |
|---|---|
| Change the document structure or tone | `resources/prompts/document-system.txt` |
| Change how the PDF looks | `resources/pdf/document.css` |
| Change page colors or fonts | `static/css/variables.css` |
| Change page layout | `static/css/layout.css` |
| Change buttons, tabs, document preview style | `static/css/components.css` |
| Change what the page does | `static/js/app.js` |
| Change the LLM or Whisper model | `application.properties` |

## 4. Requirements

- Windows 10 or 11
- 8 GB RAM minimum (16 GB recommended)
- About 15 GB free disk space
- Internet during setup, to download tools and models

---

## 5. Step-by-step setup (one time only)

After each install, **close and reopen the terminal** so PATH updates.

### Step 1: Install Java 21 and Maven
```
winget install EclipseAdoptium.Temurin.21.JDK
winget install Apache.Maven
```
Check:
```
java -version
mvn -version
```

### Step 2: Install yt-dlp and ffmpeg
```
winget install yt-dlp
winget install ffmpeg
```
Check:
```
yt-dlp --version
ffmpeg -version
```
If Windows says "not recognized", add the install folder to your PATH (Environment Variables -> Path -> New).

### Step 3: Install Docker Desktop
1. Download it from docker.com and install it (keep the **WSL 2** option ticked).
2. Restart if asked.
3. Open Docker Desktop and wait until it shows "running".

Check:
```
docker --version
```

### Step 4: Set up Docker Model Runner (the LLM)
1. In Docker Desktop, enable **Docker Model Runner** (Settings -> Features in development / Beta features) and turn on **host-side TCP support** on port **12434**. From the CLI this is `docker desktop enable model-runner --tcp 12434`. The exact menu names vary by Docker Desktop version.
2. Pull a model:
```
docker model pull ai/qwen3:4b
```
3. List your models and note the exact name:
```
docker model list
```
4. Check the API is reachable from Windows:
```
curl.exe http://localhost:12434/engines/v1/models
```
5. Put your model name in `application.properties`:
```
spring.ai.openai.chat.options.model=ai/qwen3:4b
```

---

## 6. Step-by-step startup (every time you use the app)

Start things in this order.

### Step 1: Open Docker Desktop
Wait until it shows "running".

### Step 2: Start the Whisper server
In **Terminal 1**:
```
docker run -p 8000:8000 ghcr.io/speaches-ai/speaches:latest-cpu
```
Keep this window open. Closing it stops the server.

In **Terminal 2**, download the speech model:
```
curl.exe -X POST http://localhost:8000/v1/models/Systran/faster-whisper-small
```
If this fails, open `http://localhost:8000/docs` to see the server's actual API, since the path may differ by version.

### Step 3: Make sure Docker Model Runner is ready
It runs inside Docker Desktop, so if Docker is running it is normally ready. Check:
```
docker model list
```

### Step 4: Start the Spring Boot app
In the project folder:
```
mvn spring-boot:run
```
Wait until you see the "Started YtTranscriberApplication" message.

### Step 5: Use the app
1. Open **http://localhost:8080** in your browser.
2. Paste a YouTube link and press **Enter**.
3. Step 1 shows the transcript. Step 2 writes the document.
4. Use the **Document** and **Transcript** tabs to switch views.
5. Click **Download PDF** to save the document, or **Copy transcript** to copy the text.

---

## 7. Quick checklist before using the page

| Service | Port | How to check |
|---|---|---|
| Whisper server (Docker) | 8000 | `http://localhost:8000/docs` opens |
| Docker Model Runner | 12434 | `http://localhost:12434/engines/v1/models` opens |
| Spring Boot app | 8080 | `http://localhost:8080` opens |

## 8. Configuration (`application.properties`)

| Setting | What it does |
|---|---|
| `spring.ai.openai.base-url` | Address of the Whisper server |
| `spring.ai.openai.audio.transcription.options.model` | Whisper model name |
| `spring.ai.openai.chat.base-url` | Address of Docker Model Runner (`http://localhost:12434/engines`) |
| `spring.ai.openai.chat.options.model` | LLM used to write the document (name from `docker model list`) |
| `spring.ai.openai.audio.transcription.base-url` | Address of the Whisper server (separate from the chat address) |
| `dolphyai.ytdlp.command` | Command used to run yt-dlp (change it if yt-dlp is not on PATH) |
| `dolphyai.ytdlp.timeout-minutes` | Stop the audio download after this many minutes |
| `dolphyai.document.chunk-size` | Characters per transcript chunk for long videos |

## 9. REST API (optional)

| Endpoint | Body | Returns |
|---|---|---|
| `POST /api/transcribe` | `{"url": "https://youtube.com/..."}` | `{"transcript": "..."}` |
| `POST /api/document` | `{"text": "<transcript>"}` | `{"markdown": "...", "html": "..."}` |
| `POST /api/pdf` | `{"text": "<markdown>"}` | PDF file |
| `GET /api/pdf/sample` | none | A sample PDF, to test PDF generation on its own |

## 10. Troubleshooting

| Problem | Fix |
|---|---|
| `yt-dlp` or `ffmpeg` not recognized | Reopen the terminal, or add them to PATH |
| Connection refused on port 8000 | Whisper container is not running (Step 2) |
| Connection refused on port 12434 | Docker Model Runner is off, or host-side TCP support is not enabled (Setup Step 4) |
| Very slow transcription | Use the `tiny` or `base` Whisper model |
| Very slow or poor document | Try a larger model from the `ai/` namespace on Docker Hub if you have the RAM |
| `<think>` text inside the document | Qwen3 is a reasoning model. The app sends `/no_think` and strips `<think>` blocks, so if it still appears, check `DocumentGeneratorService.java` |
| Document cut off or ignores part of the transcript | The model's context size is too small. Raise it for your model (see `docker model configure` in Docker's docs) |
| Startup error about an embedding model | Check that `spring.ai.model.embedding=none` is set |
| PDF download fails | Open `http://localhost:8080/api/pdf/sample`. If a PDF opens, the PDF engine works and the problem is in the document content. If it fails, copy the error text and the stack trace from the terminal running `mvn spring-boot:run` |
| PDF shows `?` for some characters | The PDF uses standard fonts. Arrows are converted to `->`, emoji are dropped, and other scripts (such as Hindi) become `?`. Use **Print / Save as PDF** instead, which uses your browser's fonts |
| Download button does nothing | Hard refresh with Ctrl+F5 to load the latest JavaScript, then check the browser console (F12) for errors |
| I need the PDF in a non-English language | Click **Print / Save as PDF** and choose "Save as PDF" as the printer |
| Spring AI build errors | Bump `spring-ai.version` in `pom.xml` to the latest release |

## 11. Running the tests

```
mvn test
```

`PdfServiceTest` creates a real PDF, so it also checks that the PDF libraries work on your machine, without needing Whisper or the LLM.

## 12. Notes

- Only download videos you have the right to use, since downloading may go against YouTube's terms.
- Local models can make mistakes. Skim the generated document before sharing it.
- Long videos take longer, especially on CPU.
