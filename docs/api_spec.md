# Especificación de API REST — Illari

La documentación interactiva completa se genera automáticamente con **OpenAPI** al iniciar el servidor en:
- `http://localhost:8000/docs` (Swagger UI)
- `http://localhost:8000/openapi.json`

La colección de pruebas para Postman se encuentra en [../backend/postman/Illari.postman_collection.json](../backend/postman/Illari.postman_collection.json).

## Resumen de rutas
- `POST /auth/registro`, `POST /auth/login` (Público)
- `GET /lugares?q=&tipo=&categoria=&page=&size=` (Público)
- `GET /lugares/{id}`, `GET /lugares/{id}/capitulos` (Público)
- `POST /negocios/solicitud`, `PUT /lugares/{id}` (Usuario / Dueño o Admin)
- `GET/POST/PUT/DELETE /itinerarios`, `POST /itinerarios/{id}/paradas`, `PUT /itinerarios/{id}/orden` (Usuario dueño)
- `POST/DELETE /favoritos/{lugar_id}` (Usuario)
- `POST/PUT/DELETE /resenas` (Usuario)
- `GET /recomendaciones` (Usuario)
- `PUT /admin/negocios/{id}/aprobar`, `PUT /admin/resenas/{id}/ocultar` (Admin)
- `POST /reservas`, `PUT /reservas/{id}/estado` *(Extensión)*
