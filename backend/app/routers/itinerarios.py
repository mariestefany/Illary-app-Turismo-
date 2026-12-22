from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import delete, select
from sqlalchemy.orm import Session

from app.core.deps import get_current_user
from app.db.database import get_db
from app.models.models import Itinerario, ItinerarioLugar, Lugar, Usuario
from app.schemas.schemas import (
    ItinerarioCreate,
    ItinerarioOut,
    ParadaCreate,
    ParadaOut,
    ParadasReordenarRequest,
)

router = APIRouter(prefix="/itinerarios", tags=["Itinerarios"])


def _get_owned_itinerary(db: Session, itinerary_id: int, user_id: int) -> Itinerario:
    itinerary = db.get(Itinerario, itinerary_id)
    if not itinerary:
        raise HTTPException(status_code=404, detail="Itinerario no encontrado.")
    if itinerary.usuario_id != user_id:
        raise HTTPException(status_code=403, detail="No puedes acceder ni modificar itinerarios ajenos.")
    return itinerary


def _listar_paradas_out(db: Session, itinerary_id: int) -> list[ParadaOut]:
    rows = db.execute(
        select(ItinerarioLugar, Lugar.nombre, Lugar.tipo)
        .join(Lugar, Lugar.id == ItinerarioLugar.lugar_id)
        .where(ItinerarioLugar.itinerario_id == itinerary_id)
        .order_by(ItinerarioLugar.orden)
    ).all()
    return [
        ParadaOut(
            itinerario_id=stop.itinerario_id,
            lugar_id=stop.lugar_id,
            orden=stop.orden,
            hora_sugerida=stop.hora_sugerida,
            lugar_nombre=nombre,
            lugar_tipo=tipo,
        )
        for stop, nombre, tipo in rows
    ]


def _to_itinerario_out(db: Session, itinerary: Itinerario) -> ItinerarioOut:
    out = ItinerarioOut.model_validate(itinerary)
    out.paradas = _listar_paradas_out(db, itinerary.id)
    return out


def _renumerar_paradas(db: Session, itinerary_id: int) -> None:
    stops = list(
        db.scalars(
            select(ItinerarioLugar)
            .where(ItinerarioLugar.itinerario_id == itinerary_id)
            .order_by(ItinerarioLugar.orden, ItinerarioLugar.lugar_id)
        ).all()
    )
    for idx, stop in enumerate(stops, start=1):
        stop.orden = idx


@router.get("", response_model=list[ItinerarioOut])
def listar_itinerarios(
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> list[ItinerarioOut]:
    stmt = select(Itinerario).where(Itinerario.usuario_id == current_user.id).order_by(Itinerario.fecha, Itinerario.id)
    return [_to_itinerario_out(db, it) for it in db.scalars(stmt).all()]


@router.get("/{itinerary_id}", response_model=ItinerarioOut)
def detalle_itinerario(
    itinerary_id: int,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> ItinerarioOut:
    itinerary = _get_owned_itinerary(db, itinerary_id, current_user.id)
    return _to_itinerario_out(db, itinerary)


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
    return _to_itinerario_out(db, itinerary)


@router.delete("/{itinerary_id}", status_code=status.HTTP_204_NO_CONTENT)
def eliminar_itinerario(
    itinerary_id: int,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> None:
    itinerary = _get_owned_itinerary(db, itinerary_id, current_user.id)
    db.execute(delete(ItinerarioLugar).where(ItinerarioLugar.itinerario_id == itinerary_id))
    db.delete(itinerary)
    db.commit()


@router.get("/{itinerary_id}/paradas", response_model=list[ParadaOut])
def listar_paradas(
    itinerary_id: int,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> list[ParadaOut]:
    _get_owned_itinerary(db, itinerary_id, current_user.id)
    return _listar_paradas_out(db, itinerary_id)


@router.post("/{itinerary_id}/paradas", response_model=ParadaOut, status_code=status.HTTP_201_CREATED)
def agregar_parada(
    itinerary_id: int,
    payload: ParadaCreate,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> ParadaOut:
    _get_owned_itinerary(db, itinerary_id, current_user.id)
    lugar = db.get(Lugar, payload.lugar_id)
    if not lugar:
        raise HTTPException(status_code=404, detail="Lugar no encontrado.")
    if db.get(ItinerarioLugar, (itinerary_id, payload.lugar_id)):
        raise HTTPException(status_code=400, detail="Ese lugar ya está en el itinerario.")
    existing = db.scalars(
        select(ItinerarioLugar).where(ItinerarioLugar.itinerario_id == itinerary_id)
    ).all()
    stop = ItinerarioLugar(
        itinerario_id=itinerary_id,
        lugar_id=payload.lugar_id,
        orden=len(existing) + 1,
        hora_sugerida=payload.hora_sugerida.strip() or "09:00",
    )
    db.add(stop)
    db.commit()
    return ParadaOut(
        itinerario_id=stop.itinerario_id,
        lugar_id=stop.lugar_id,
        orden=stop.orden,
        hora_sugerida=stop.hora_sugerida,
        lugar_nombre=lugar.nombre,
        lugar_tipo=lugar.tipo,
    )


@router.delete("/{itinerary_id}/paradas/{lugar_id}", status_code=status.HTTP_204_NO_CONTENT)
def quitar_parada(
    itinerary_id: int,
    lugar_id: int,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> None:
    _get_owned_itinerary(db, itinerary_id, current_user.id)
    stop = db.get(ItinerarioLugar, (itinerary_id, lugar_id))
    if not stop:
        raise HTTPException(status_code=404, detail="Parada no encontrada en este itinerario.")
    db.delete(stop)
    db.flush()
    _renumerar_paradas(db, itinerary_id)
    db.commit()


@router.put("/{itinerary_id}/paradas/reordenar", response_model=list[ParadaOut])
def reordenar_paradas(
    itinerary_id: int,
    payload: ParadasReordenarRequest,
    current_user: Usuario = Depends(get_current_user),
    db: Session = Depends(get_db),
) -> list[ParadaOut]:
    _get_owned_itinerary(db, itinerary_id, current_user.id)
    stops = list(
        db.scalars(select(ItinerarioLugar).where(ItinerarioLugar.itinerario_id == itinerary_id)).all()
    )
    por_lugar = {s.lugar_id: s for s in stops}
    if len(payload.lugar_ids) != len(por_lugar) or set(payload.lugar_ids) != set(por_lugar.keys()):
        raise HTTPException(
            status_code=400,
            detail="La lista de paradas no coincide con las paradas actuales del itinerario.",
        )
    for idx, lugar_id in enumerate(payload.lugar_ids, start=1):
        por_lugar[lugar_id].orden = idx
    db.commit()
    return _listar_paradas_out(db, itinerary_id)
