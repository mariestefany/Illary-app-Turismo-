from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.deps import get_current_user
from app.core.security import create_access_token, hash_password, verify_password
from app.db.database import get_db
from app.models.models import Usuario
from app.schemas.schemas import AuthResponse, LoginRequest, RegistroRequest, UsuarioOut

router = APIRouter(prefix="/auth", tags=["Autenticación"])


@router.post("/registro", response_model=AuthResponse, status_code=status.HTTP_201_CREATED)
def registro(payload: RegistroRequest, db: Session = Depends(get_db)) -> AuthResponse:
    email_norm = payload.email.strip().lower()
    existing = db.scalar(select(Usuario).where(Usuario.email == email_norm))
    if existing:
        raise HTTPException(status_code=400, detail="El correo ya está registrado.")
    rol = payload.rol.strip().lower() if payload.rol else "usuario"
    if rol not in ("usuario", "negocio"):
        raise HTTPException(status_code=400, detail="Rol no válido. Usa 'usuario' o 'negocio'.")
    user = Usuario(
        nombre=payload.nombre.strip(),
        email=email_norm,
        password_hash=hash_password(payload.password),
        rol=rol,
    )
    db.add(user)
    db.commit()
    db.refresh(user)
    token = create_access_token(user.id, user.rol)
    return AuthResponse(access_token=token, usuario=UsuarioOut.model_validate(user))


@router.post("/login", response_model=AuthResponse)
def login(payload: LoginRequest, db: Session = Depends(get_db)) -> AuthResponse:
    user = db.scalar(select(Usuario).where(Usuario.email == payload.email.strip().lower()))
    if not user or not verify_password(payload.password, user.password_hash):
        raise HTTPException(status_code=401, detail="Correo o contraseña incorrectos.")
    token = create_access_token(user.id, user.rol)
    return AuthResponse(access_token=token, usuario=UsuarioOut.model_validate(user))


@router.get("/me", response_model=UsuarioOut)
def perfil_actual(current_user: Usuario = Depends(get_current_user)) -> UsuarioOut:
    return UsuarioOut.model_validate(current_user)
