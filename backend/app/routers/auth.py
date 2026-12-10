from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.security import create_access_token, hash_password, verify_password
from app.db.database import get_db
from app.models.models import Usuario
from app.schemas.schemas import AuthResponse, LoginRequest, RegistroRequest, UsuarioOut

router = APIRouter(prefix="/auth", tags=["Autenticación"])


@router.post("/registro", response_model=AuthResponse, status_code=status.HTTP_201_CREATED)
def registro(payload: RegistroRequest, db: Session = Depends(get_db)) -> AuthResponse:
    existing = db.scalar(select(Usuario).where(Usuario.email == payload.email))
    if existing:
        raise HTTPException(status_code=400, detail="El correo ya está registrado.")
    user = Usuario(
        nombre=payload.nombre.strip(),
        email=payload.email.lower(),
        password_hash=hash_password(payload.password),
        rol="usuario",
    )
    db.add(user)
    db.commit()
    db.refresh(user)
    token = create_access_token(user.id, user.rol)
    return AuthResponse(access_token=token, usuario=UsuarioOut.model_validate(user))


@router.post("/login", response_model=AuthResponse)
def login(payload: LoginRequest, db: Session = Depends(get_db)) -> AuthResponse:
    user = db.scalar(select(Usuario).where(Usuario.email == payload.email.lower()))
    if not user or not verify_password(payload.password, user.password_hash):
        raise HTTPException(status_code=401, detail="Credenciales incorrectas.")
    token = create_access_token(user.id, user.rol)
    return AuthResponse(access_token=token, usuario=UsuarioOut.model_validate(user))
