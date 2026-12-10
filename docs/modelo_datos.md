# Modelo de datos — Illari

Las definiciones SQL oficiales se encuentran en [../backend/sql/schema.sql](../backend/sql/schema.sql) y los datos iniciales en [../backend/sql/seed.sql](../backend/sql/seed.sql).

## Tablas principales
1. `usuarios`: `id`, `nombre`, `email` (único), `password_hash`, `rol` (`usuario`, `negocio`, `admin`).
2. `categorias`: `id`, `nombre`, `tipo`.
3. `lugares`: `id`, `tipo` (`atractivo`, `hospedaje`, `restaurante`, `transporte`, `servicio`), `nombre`, `descripcion`, `categoria_id`, `lat`, `lng`, `direccion`, `horario`, `contacto`, `estado` (`pendiente`, `publicado`, `oculto`), `dueno_id`, `es_muestra`.
4. `capitulos`: `id`, `lugar_id`, `orden`, `titulo`, `texto`, `imagen_url`.
5. `itinerarios`: `id`, `usuario_id`, `nombre`, `fecha`.
6. `itinerario_lugares`: `itinerario_id`, `lugar_id`, `orden`.
7. `favoritos`: `usuario_id`, `lugar_id` (clave compuesta).
8. `resenas`: `id`, `usuario_id`, `lugar_id`, `puntaje` (1–5), `comentario`, `estado` (única por usuario y lugar).
9. `reservas` *(extensión)*: `id`, `usuario_id`, `lugar_id`, `llegada`, `salida`, `personas`, `nota`, `estado`.
