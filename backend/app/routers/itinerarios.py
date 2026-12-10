from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.core.deps import get_current_user
from app.db.database import get_db
from app.models.models import Itinerario, ItinerarioLugar, Lugar, Usuario
from app.schemas.schemas import ItinerarioCreate, ItinerarioOut

router = APIRouter(prefix="/itinerarios", tags=["Itinerarios"])


def _get_owned_itinerary(db: Session, itinerary_id: int, user_id: int) -> Itinerario:
    itinerary = db.get(Itinerario, itinerary_id)
    if not itinerary:
        raise HTTPException(status_code=404, detail="Itinerario no encontrado.")
    if itinerary.usuario_id != user_id:
        raise HTTPException(status_code=403, detail="No puedes acceder ni modificar itinerarios ajenos.")
    return itinerary


@router.get("", response_model=list[ItinerarioOut])
def listar_itinerarios(
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> list[ItinerarioOut]:
    stmt = select(Itinerario).where(Itinerario.usuario_id == current_user.id).order_by(Itinerario.fecha)
    return [ItinerarioOut.model_validate(it) for it in db.scalars(stmt).all()]


@router.post("", response_model=ItinerarioOut, status_code=status.HTTP_201_CREATED)
def crear_itinerario(
    payload: ItinerarioCreate,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> ItinerarioOut:
    itinerary = Itinerario(usuario_id=current_user.id, nombre=payload.nombre.strip(), fecha=payload.fecha)
    db.add(itinerary)
    db.commit()
    db.refresh(itinerary)
    return ItinerarioOut.model_validate(itinerary)


@router.delete("/{itinerary_id}", status_code=status.HTTP_204_NO_CONTENT)
def eliminar_itinerario(
    itinerary_id: int,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> None:
    itinerary = _get_owned_itinerary(db, itinerary_id, current_user.id)
    db.delete(itinerary)
    db.commit()


@router.post("/{itinerary_id}/paradas", status_code=status.HTTP_201_CREATED)
def agregar_parada(
    itinerary_id: int,
    lugar_id: int,
    hora_sugerida: str = "09:00",
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> dict:
    _get_owned_itinerary(db, itinerary_id, current_user.id)
    if not db.get(Lugar, lugar_id):
        raise HTTPException(status_code=404, detail="Lugar no encontrado.")
    existing = db.scalars(
        select(ItinerarioLugar).where(ItinerarioLugar.itinerario_id == itinerary_id)
    ).all()
    stop = ItinerarioLugar(
        itinerario_id=itinerary_id,
        lugar_id=lugar_id,
        orden=len(existing) + 1,
        hora_sugerida=hora_sugerida,
    )
    db.add(stop)
    db.commit()
    return {"ok": True, "itinerario_id": itinerary_id, "lugar_id": lugar_id, "orden": stop.orden}
