# Illari — Guía turística inteligente de Puno

Aplicación móvil Android (**Kotlin + Jetpack Compose**) conectada a una **API REST propia (FastAPI + PostgreSQL)** para descubrir atractivos turísticos y negocios de Puno, ubicarlos en el mapa (**OpenStreetMap / osmdroid**), contar su historia por capítulos, armar itinerarios, guardar favoritos y compartir reseñas.

## Estructura del repositorio

```text
Illary-app-Turismo-/
├── app/        # Proyecto Android Studio (Kotlin DSL, Jetpack Compose, MVVM, Hilt, Retrofit, DataStore, osmdroid)
├── backend/    # API REST propia (FastAPI + PostgreSQL + OpenAPI + Postman)
└── docs/       # Arquitectura, modelo de datos, especificación API, manual y evidencias de pruebas
```

## Requisitos previos
- **Android Studio** (con Android SDK instalado)
- **Python 3.11+**
- **PostgreSQL 15+** (o Docker Desktop para usar `backend/docker-compose.yml`)

## 1. Levantar el backend y la base de datos

```powershell
cd backend
copy .env.example .env
# (Opcional) Levantar PostgreSQL con Docker:
docker compose up -d
```

Luego crea el entorno virtual, instala dependencias y carga el esquema y datos semilla:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
# Ejecuta sql/schema.sql y sql/seed.sql en tu base PostgreSQL (ver backend/README.md)
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

La documentación interactiva **OpenAPI (Swagger)** quedará disponible en `http://localhost:8000/docs`.

## 2. Abrir y ejecutar la app Android en Android Studio
1. Abre **Android Studio** > **File > Open...** y selecciona la carpeta `app/` dentro de este repositorio.
2. Espera a que termine el **Gradle Sync**.
3. Por defecto la app apunta a `http://10.0.2.2:8000/` (el `localhost` de tu PC visto desde el emulador Android). Si usas celular físico en la misma red Wi-Fi, cambia `BASE_URL` en `app/app/build.gradle.kts` por la IP local de tu PC.
4. Ejecuta el proyecto (**Run 'app'**) en un emulador o dispositivo Android (API 24+).

## Cuentas de prueba (datos de muestra en `backend/sql/seed.sql`)
*(Ver detalle completo en `docs/manual_usuario.md` y `backend/README.md`.)*
- **Usuario:** `viajero@illary.pe` / `Illari123!`
- **Responsable de negocio:** `negocio@illary.pe` / `Illari123!`
- **Administrador:** `admin@illary.pe` / `Illari123!`

## Estado de implementación
- **Capa obligatoria:** plantilla base de arquitectura, tema visual, navegación, estados de red y endpoints iniciales listos para desarrollo incremental por semanas (ver cronograma del plan).
- **Extensión (Reservas):** carpeta/modelo base preparado como extensión demostrable (pendiente según avance de semanas 1–5).
