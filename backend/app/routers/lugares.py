from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.db.database import get_db
from app.models.models import Capitulo, Lugar, Resena
from app.schemas.schemas import CapituloOut, LugarOut

router = APIRouter(prefix="/lugares", tags=["Lugares"])


def _to_lugar_out(db: Session, lugar: Lugar) -> LugarOut:
    avg_rating = db.scalar(
        select(func.coalesce(func.avg(Resena.puntaje), 0.0)).where(
            Resena.lugar_id == lugar.id,
            Resena.estado == "publicado",
        )
    )
    out = LugarOut.model_validate(lugar)
    out.promedio_puntaje = round(float(avg_rating or 0.0), 2)
    return out


@router.get("", response_model=list[LugarOut])
def listar_lugares(
    q: str | None = None,
    tipo: str | None = None,
    categoria: int | None = None,
    page: int = Query(default=1, ge=1),
    size: int = Query(default=20, ge=1, le=50),
    db: Session = Depends(get_db),
) -> list[LugarOut]:
    stmt = select(Lugar).where(Lugar.estado == "publicado")
    if q:
        pattern = f"%{q.strip()}%"
        stmt = stmt.where(Lugar.nombre.ilike(pattern) | Lugar.descripcion.ilike(pattern))
    if tipo:
        stmt = stmt.where(Lugar.tipo == tipo)
    if categoria is not None:
        stmt = stmt.where(Lugar.categoria_id == categoria)
    stmt = stmt.order_by(Lugar.id).offset((page - 1) * size).limit(size)
    return [_to_lugar_out(db, item) for item in db.scalars(stmt).all()]


@router.get("/{lugar_id}", response_model=LugarOut)
def detalle_lugar(lugar_id: int, db: Session = Depends(get_db)) -> LugarOut:
    lugar = db.get(Lugar, lugar_id)
    if not lugar or lugar.estado != "publicado":
        raise HTTPException(status_code=404, detail="Lugar no encontrado.")
    return _to_lugar_out(db, lugar)


@router.get("/{lugar_id}/capitulos", response_model=list[CapituloOut])
def capitulos_lugar(lugar_id: int, db: Session = Depends(get_db)) -> list[CapituloOut]:
    stmt = select(Capitulo).where(Capitulo.lugar_id == lugar_id).order_by(Capitulo.orden)
    return [CapituloOut.model_validate(c) for c in db.scalars(stmt).all()]
