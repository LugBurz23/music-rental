# Music Rental

Учебный проект: сервер проката музыкальных инструментов (`server/`, Kotlin + Ktor) и веб-интерфейс (`client/`, Node.js + Vite).

## Сайт проекта (GitHub Pages)
- Приложение: https://lugburz23.github.io/music-rental/
- Документация API (Swagger UI): https://lugburz23.github.io/music-rental/swagger/

## Docker-образ сервера
```bash
docker pull ghcr.io/lugburz23/music-rental:latest
docker run -p 8080:8080 ghcr.io/lugburz23/music-rental:latest
```