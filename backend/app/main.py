from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.routers import auth, favoritos, itinerarios, lugares, resenas_admin

app = FastAPI(
    title="Illari API",
    description="API REST para la guía turística inteligente Illari (Puno)",
    version="0.1.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(auth.router)
app.include_router(lugares.router)
app.include_router(itinerarios.router)
app.include_router(favoritos.router)
app.include_router(resenas_admin.router)


@app.get("/health", tags=["Salud"])
def health_check() -> dict:
    return {"status": "ok", "service": "illari-api"}
