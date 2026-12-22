from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.deps import get_current_user, require_admin
from app.db.database import get_db
from app.models.models import Lugar, Resena, Usuario
from app.schemas.schemas import ResenaCreate, ResenaOut

router = APIRouter(tags=["Reseñas y Administración"])


@router.get("/lugares/{lugar_id}/resenas", response_model=list[ResenaOut])
def listar_resenas_lugar(
    lugar_id: int,
    db: Session = Depends(get_db),
) -> list[ResenaOut]:
    if not db.get(Lugar, lugar_id):
        raise HTTPException(status_code=404, detail="Lugar no encontrado.")
    rows = db.execute(
        select(Resena, Usuario.nombre)
        .join(Usuario, Usuario.id == Resena.usuario_id)
        .where(Resena.lugar_id == lugar_id, Resena.estado == "publicado")
        .order_by(Resena.id.desc())
    ).all()
    resultado: list[ResenaOut] = []
    for resena, autor_nombre in rows:
        out = ResenaOut.model_validate(resena)
        out.autor_nombre = autor_nombre
        resultado.append(out)
    return resultado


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
    out = ResenaOut.model_validate(review)
    out.autor_nombre = current_user.nombre
    return out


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
