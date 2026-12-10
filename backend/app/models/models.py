from datetime import date, datetime

from sqlalchemy import Boolean, Date, DateTime, Float, ForeignKey, Integer, String, Text, func
from sqlalchemy.orm import Mapped, mapped_column

from app.db.database import Base


class Usuario(Base):
    __tablename__ = "usuarios"

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    nombre: Mapped[str] = mapped_column(String(120), nullable=False)
    email: Mapped[str] = mapped_column(String(160), unique=True, nullable=False)
    password_hash: Mapped[str] = mapped_column(Text, nullable=False)
    rol: Mapped[str] = mapped_column(String(20), nullable=False, default="usuario")
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())


class Categoria(Base):
    __tablename__ = "categorias"

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    nombre: Mapped[str] = mapped_column(String(80), nullable=False)
    tipo: Mapped[str] = mapped_column(String(30), nullable=False)


class Lugar(Base):
    __tablename__ = "lugares"

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    tipo: Mapped[str] = mapped_column(String(30), nullable=False)
    nombre: Mapped[str] = mapped_column(String(160), nullable=False)
    descripcion: Mapped[str] = mapped_column(Text, nullable=False)
    categoria_id: Mapped[int] = mapped_column(ForeignKey("categorias.id"), nullable=False)
    lat: Mapped[float] = mapped_column(Float, nullable=False)
    lng: Mapped[float] = mapped_column(Float, nullable=False)
    direccion: Mapped[str] = mapped_column(String(240), nullable=False)
    horario: Mapped[str] = mapped_column(String(120), default="")
    contacto: Mapped[str] = mapped_column(String(120), default="")
    imagen_url: Mapped[str] = mapped_column(Text, default="")
    estado: Mapped[str] = mapped_column(String(20), nullable=False, default="pendiente")
    dueno_id: Mapped[int | None] = mapped_column(ForeignKey("usuarios.id"), nullable=True)
    es_muestra: Mapped[bool] = mapped_column(Boolean, default=True)


class Capitulo(Base):
    __tablename__ = "capitulos"

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    lugar_id: Mapped[int] = mapped_column(ForeignKey("lugares.id"), nullable=False)
    orden: Mapped[int] = mapped_column(Integer, nullable=False)
    titulo: Mapped[str] = mapped_column(String(160), nullable=False)
    texto: Mapped[str] = mapped_column(Text, nullable=False)
    imagen_url: Mapped[str] = mapped_column(Text, default="")
    consejo_guia: Mapped[str] = mapped_column(Text, default="")


class Itinerario(Base):
    __tablename__ = "itinerarios"

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id"), nullable=False)
    nombre: Mapped[str] = mapped_column(String(140), nullable=False)
    fecha: Mapped[date] = mapped_column(Date, nullable=False)


class ItinerarioLugar(Base):
    __tablename__ = "itinerario_lugares"

    itinerario_id: Mapped[int] = mapped_column(ForeignKey("itinerarios.id"), primary_key=True)
    lugar_id: Mapped[int] = mapped_column(ForeignKey("lugares.id"), primary_key=True)
    orden: Mapped[int] = mapped_column(Integer, nullable=False)
    hora_sugerida: Mapped[str] = mapped_column(String(10), default="09:00")


class Favorito(Base):
    __tablename__ = "favoritos"

    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id"), primary_key=True)
    lugar_id: Mapped[int] = mapped_column(ForeignKey("lugares.id"), primary_key=True)


class Resena(Base):
    __tablename__ = "resenas"

    id: Mapped[int] = mapped_column(Integer, primary_key=True)
    usuario_id: Mapped[int] = mapped_column(ForeignKey("usuarios.id"), nullable=False)
    lugar_id: Mapped[int] = mapped_column(ForeignKey("lugares.id"), nullable=False)
    puntaje: Mapped[int] = mapped_column(Integer, nullable=False)
    comentario: Mapped[str] = mapped_column(Text, nullable=False)
    estado: Mapped[str] = mapped_column(String(20), nullable=False, default="publicado")
