# Backend REST — Illari (FastAPI + PostgreSQL)

## Opción rápida con Docker (recomendada)
```powershell
copy .env.example .env
docker compose up -d
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Con `docker compose up -d`, PostgreSQL ejecuta automáticamente `sql/schema.sql` y `sql/seed.sql` la primera vez que se crea el volumen.

## Opción sin Docker (PostgreSQL local)
1. Crea la base de datos `illary_db` en PostgreSQL.
2. Ejecuta `sql/schema.sql` y luego `sql/seed.sql`.
3. Configura `DATABASE_URL` en `.env` (copiando `.env.example`).
4. Instala dependencias y ejecuta `uvicorn app.main:app --reload --host 0.0.0.0 --port 8000`.

## Documentación OpenAPI y Postman
- Swagger UI: `http://localhost:8000/docs`
- Colección Postman: `postman/Illari.postman_collection.json`
