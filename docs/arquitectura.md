# Arquitectura del sistema — Illari

## Cliente Android (`app/`)
- **Patrón:** MVVM por capas (`ui/` -> `domain/` -> `data/`).
- **UI:** Jetpack Compose + Material 3 con identidad visual `IllariTheme` (`#D98BA3`, `#3E6F8E`, `#F2B84B`, `#FFF8F3`, `#3B2A3F`).
- **Inyección de dependencias:** Hilt (`di/NetworkModule`, `di/StorageModule`).
- **Red:** Retrofit + OkHttp con interceptor JWT.
- **Persistencia local ligera:** DataStore Preferences (`SessionDataStore`) para token JWT, rol y `userId`.
- **Mapa y ubicación:** `osmdroid` (OpenStreetMap sin API key) + permiso GPS contextual (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`). No se almacenan coordenadas del usuario en servidor.

## Servidor (`backend/`)
- **API REST:** Python + FastAPI + SQLAlchemy + PostgreSQL.
- **Seguridad:** contraseñas con hash (`bcrypt`), autenticación JWT y validación de rol/propiedad del recurso en servidor (`Visitante`, `Usuario`, `Responsable de negocio`, `Administrador`).
