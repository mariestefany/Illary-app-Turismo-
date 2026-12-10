from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Configuración del servidor leída desde variables de entorno."""

    database_url: str = "postgresql+psycopg://illary:illary_dev@localhost:5432/illary_db"
    jwt_secret: str = "cambia_esta_clave_en_env"
    jwt_algorithm: str = "HS256"
    jwt_expire_minutes: int = 1440

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")


settings = Settings()
