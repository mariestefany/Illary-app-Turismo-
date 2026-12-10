# Manual breve de instalación y uso — Illari

## Cuentas de demostración (`seed.sql`)
| Rol | Correo | Contraseña |
|---|---|---|
| Usuario registrado | `viajero@illary.pe` | `Illari123!` |
| Responsable de negocio | `negocio@illary.pe` | `Illari123!` |
| Administrador | `admin@illary.pe` | `Illari123!` |

## Permisos de la app Android
- **Internet:** obligatorio para comunicarse con la API REST propia y cargar los mapas de OpenStreetMap.
- **Ubicación (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`):** opcional y solicitada únicamente en contexto dentro de la pantalla **Mapa**. Si el usuario deniega el permiso, la app conserva el catálogo y el mapa sin posición actual.
