from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.core.deps import get_current_user
from app.db.database import get_db
from app.models.models import Favorito, Lugar, Resena, Usuario
from app.schemas.schemas import LugarOut

router = APIRouter(prefix="/favoritos", tags=["Favoritos"])


@router.get("", response_model=list[int])
def listar_favoritos(
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> list[int]:
    stmt = select(Favorito.lugar_id).where(Favorito.usuario_id == current_user.id)
    return list(db.scalars(stmt).all())


@router.get("/lugares", response_model=list[LugarOut])
def listar_favoritos_lugares(
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> list[LugarOut]:
    stmt = (
        select(Lugar)
        .join(Favorito, Favorito.lugar_id == Lugar.id)
        .where(Favorito.usuario_id == current_user.id)
        .order_by(Lugar.nombre)
    )
    resultado: list[LugarOut] = []
    for lugar in db.scalars(stmt).all():
        avg_rating = db.scalar(
            select(func.coalesce(func.avg(Resena.puntaje), 0.0)).where(
                Resena.lugar_id == lugar.id,
                Resena.estado == "publicado",
            )
        )
        out = LugarOut.model_validate(lugar)
        out.promedio_puntaje = round(float(avg_rating or 0.0), 2)
        resultado.append(out)
    return resultado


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
