from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.deps import get_current_user
from app.db.database import get_db
from app.models.models import Favorito, Lugar, Usuario

router = APIRouter(prefix="/favoritos", tags=["Favoritos"])


@router.get("", response_model=list[int])
def listar_favoritos(
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> list[int]:
    stmt = select(Favorito.lugar_id).where(Favorito.usuario_id == current_user.id)
    return list(db.scalars(stmt).all())


@router.post("/{lugar_id}", status_code=status.HTTP_201_CREATED)
def agregar_favorito(
    lugar_id: int,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> dict:
    if not db.get(Lugar, lugar_id):
        raise HTTPException(status_code=404, detail="Lugar no encontrado.")
    existing = db.get(Favorito, (current_user.id, lugar_id))
    if not existing:
        db.add(Favorito(usuario_id=current_user.id, lugar_id=lugar_id))
        db.commit()
    return {"ok": True, "lugar_id": lugar_id}


@router.delete("/{lugar_id}", status_code=status.HTTP_204_NO_CONTENT)
def quitar_favorito(
    lugar_id: int,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> None:
    existing = db.get(Favorito, (current_user.id, lugar_id))
    if existing:
        db.delete(existing)
        db.commit()
