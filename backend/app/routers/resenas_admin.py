from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.deps import get_current_user, require_admin
from app.db.database import get_db
from app.models.models import Lugar, Resena, Usuario
from app.schemas.schemas import ResenaCreate, ResenaOut

router = APIRouter(tags=["Reseñas y Administración"])


@router.post("/resenas", response_model=ResenaOut, status_code=status.HTTP_201_CREATED)
def crear_resena(
    payload: ResenaCreate,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> ResenaOut:
    if not db.get(Lugar, payload.lugar_id):
        raise HTTPException(status_code=404, detail="Lugar no encontrado.")
    existing = db.scalar(
        select(Resena).where(Resena.usuario_id == current_user.id, Resena.lugar_id == payload.lugar_id)
    )
    if existing:
        raise HTTPException(status_code=400, detail="Ya registraste una reseña para este lugar.")
    review = Resena(
        usuario_id=current_user.id,
        lugar_id=payload.lugar_id,
        puntaje=payload.puntaje,
        comentario=payload.comentario.strip(),
    )
    db.add(review)
    db.commit()
    db.refresh(review)
    return ResenaOut.model_validate(review)


@router.put("/admin/negocios/{lugar_id}/aprobar")
def aprobar_negocio(
    lugar_id: int,
    _admin: Usuario = Depends(require_admin),
    db: Session = Depends(get_db),
) -> dict:
    lugar = db.get(Lugar, lugar_id)
    if not lugar:
        raise HTTPException(status_code=404, detail="Negocio no encontrado.")
    lugar.estado = "publicado"
    db.commit()
    return {"ok": True, "id": lugar.id, "estado": lugar.estado}


@router.put("/admin/resenas/{resena_id}/ocultar")
def ocultar_resena(
    resena_id: int,
    _admin: Usuario = Depends(require_admin),
    db: Session = Depends(get_db),
) -> dict:
    resena = db.get(Resena, resena_id)
    if not resena:
        raise HTTPException(status_code=404, detail="Reseña no encontrada.")
    resena.estado = "oculto"
    db.commit()
    return {"ok": True, "id": resena.id, "estado": resena.estado}
