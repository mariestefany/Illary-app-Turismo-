from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.core.deps import get_current_user
from app.db.database import get_db
from app.models.models import Categoria, Lugar, Resena, Usuario
from app.schemas.schemas import LugarOut, NegocioCreate, NegocioUpdate

router = APIRouter(prefix="/negocios", tags=["Negocios"])

TIPOS_VALIDOS = ("atractivo", "hospedaje", "restaurante", "transporte", "servicio")


def _require_negocio_o_admin(current_user: Usuario = Depends(get_current_user)) -> Usuario:
    if current_user.rol not in ("negocio", "admin"):
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Solo cuentas de negocio o administrador pueden gestionar negocios.",
        )
    return current_user


def _normalizar_tipo(tipo: str) -> str:
    t = tipo.strip().lower()
    if t == "hotel":
        t = "hospedaje"
    if t not in TIPOS_VALIDOS:
        raise HTTPException(
            status_code=400,
            detail=f"Tipo de negocio inválido. Usa: {', '.join(TIPOS_VALIDOS)}.",
        )
    return t


def _resolver_categoria(db: Session, tipo: str, categoria_id: int | None) -> int:
    if categoria_id is not None:
        cat = db.get(Categoria, categoria_id)
        if not cat:
            raise HTTPException(status_code=404, detail="Categoría no encontrada.")
        return cat.id
    cat = db.scalar(select(Categoria).where(Categoria.tipo == tipo).order_by(Categoria.id))
    if cat:
        return cat.id
    fallback = db.scalar(select(Categoria).order_by(Categoria.id))
    if fallback:
        return fallback.id
    raise HTTPException(status_code=400, detail="No hay categorías configuradas en el sistema.")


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


@router.get("/mios", response_model=list[LugarOut])
def listar_mis_negocios(
    current_user: Usuario = Depends(_require_negocio_o_admin),
    db: Session = Depends(get_db),
) -> list[LugarOut]:
    stmt = select(Lugar).where(Lugar.dueno_id == current_user.id).order_by(Lugar.id.desc())
    return [_to_lugar_out(db, item) for item in db.scalars(stmt).all()]


@router.post("", response_model=LugarOut, status_code=status.HTTP_201_CREATED)
def registrar_negocio(
    payload: NegocioCreate,
    current_user: Usuario = Depends(_require_negocio_o_admin),
    db: Session = Depends(get_db),
) -> LugarOut:
    tipo = _normalizar_tipo(payload.tipo)
    categoria_id = _resolver_categoria(db, tipo, payload.categoria_id)
    lugar = Lugar(
        tipo=tipo,
        nombre=payload.nombre.strip(),
        descripcion=payload.descripcion.strip(),
        categoria_id=categoria_id,
        lat=payload.lat,
        lng=payload.lng,
        direccion=payload.direccion.strip() or "Puno, Perú",
        horario=payload.horario.strip(),
        contacto=payload.contacto.strip(),
        estado="pendiente",
        dueno_id=current_user.id,
        es_muestra=False,
    )
    db.add(lugar)
    db.commit()
    db.refresh(lugar)
    return _to_lugar_out(db, lugar)


@router.put("/{lugar_id}", response_model=LugarOut)
def editar_negocio(
    lugar_id: int,
    payload: NegocioUpdate,
    current_user: Usuario = Depends(_require_negocio_o_admin),
    db: Session = Depends(get_db),
) -> LugarOut:
    lugar = db.get(Lugar, lugar_id)
    if not lugar:
        raise HTTPException(status_code=404, detail="Negocio no encontrado.")
    if current_user.rol != "admin" and lugar.dueno_id != current_user.id:
        raise HTTPException(status_code=403, detail="No puedes editar un negocio que no te pertenece.")
    tipo = _normalizar_tipo(payload.tipo)
    lugar.tipo = tipo
    lugar.nombre = payload.nombre.strip()
    lugar.descripcion = payload.descripcion.strip()
    lugar.categoria_id = _resolver_categoria(db, tipo, payload.categoria_id)
    lugar.direccion = payload.direccion.strip() or "Puno, Perú"
    lugar.horario = payload.horario.strip()
    lugar.contacto = payload.contacto.strip()
    lugar.lat = payload.lat
    lugar.lng = payload.lng
    if current_user.rol != "admin":
        lugar.estado = "pendiente"
    db.commit()
    db.refresh(lugar)
    return _to_lugar_out(db, lugar)
