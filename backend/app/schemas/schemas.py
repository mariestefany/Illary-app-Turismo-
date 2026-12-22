from datetime import date

from pydantic import BaseModel, EmailStr, Field


class RegistroRequest(BaseModel):
    nombre: str = Field(min_length=2, max_length=120)
    email: EmailStr
    password: str = Field(min_length=6, max_length=100)
    rol: str = "usuario"


class LoginRequest(BaseModel):
    email: EmailStr
    password: str


class UsuarioOut(BaseModel):
    id: int
    nombre: str
    email: str
    rol: str

    model_config = {"from_attributes": True}


class AuthResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    usuario: UsuarioOut


class LugarOut(BaseModel):
    id: int
    tipo: str
    nombre: str
    descripcion: str
    categoria_id: int
    lat: float
    lng: float
    direccion: str
    horario: str
    contacto: str
    imagen_url: str
    estado: str
    dueno_id: int | None = None
    es_muestra: bool
    promedio_puntaje: float = 0.0

    model_config = {"from_attributes": True}


class NegocioCreate(BaseModel):
    nombre: str = Field(min_length=2, max_length=160)
    tipo: str
    descripcion: str = Field(min_length=3, max_length=2000)
    direccion: str = Field(default="Puno, Perú", max_length=240)
    horario: str = Field(default="", max_length=120)
    contacto: str = Field(default="", max_length=120)
    lat: float = -15.8402
    lng: float = -70.0281
    categoria_id: int | None = None


class NegocioUpdate(BaseModel):
    nombre: str = Field(min_length=2, max_length=160)
    tipo: str
    descripcion: str = Field(min_length=3, max_length=2000)
    direccion: str = Field(default="Puno, Perú", max_length=240)
    horario: str = Field(default="", max_length=120)
    contacto: str = Field(default="", max_length=120)
    lat: float = -15.8402
    lng: float = -70.0281
    categoria_id: int | None = None


class CapituloOut(BaseModel):
    id: int
    lugar_id: int
    orden: int
    titulo: str
    texto: str
    imagen_url: str
    consejo_guia: str

    model_config = {"from_attributes": True}


class ItinerarioCreate(BaseModel):
    nombre: str = Field(min_length=2, max_length=140)
    fecha: date


class ParadaOut(BaseModel):
    itinerario_id: int
    lugar_id: int
    orden: int
    hora_sugerida: str = "09:00"
    lugar_nombre: str = ""
    lugar_tipo: str = ""

    model_config = {"from_attributes": True}


class ParadaCreate(BaseModel):
    lugar_id: int
    hora_sugerida: str = Field(default="09:00", max_length=10)


class ParadasReordenarRequest(BaseModel):
    lugar_ids: list[int] = Field(min_length=1)


class ItinerarioOut(BaseModel):
    id: int
    usuario_id: int
    nombre: str
    fecha: date
    paradas: list[ParadaOut] = Field(default_factory=list)

    model_config = {"from_attributes": True}


class ResenaCreate(BaseModel):
    lugar_id: int
    puntaje: int = Field(ge=1, le=5)
    comentario: str = Field(min_length=3, max_length=500)


class ResenaOut(BaseModel):
    id: int
    usuario_id: int
    lugar_id: int
    puntaje: int
    comentario: str
    estado: str
    autor_nombre: str = ""

    model_config = {"from_attributes": True}
