from datetime import datetime
from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session, joinedload

from app.database import get_db
from app.models import InsumoBodega, OrdenPedido, Proveedor
from app.schemas import OrdenCreate, OrdenEstadoUpdate, OrdenResponse

router = APIRouter(prefix="/api/bodega/ordenes", tags=["Bodega - Órdenes de Pedido"])

def _to_orden_response(orden: OrdenPedido) -> OrdenResponse:
    return OrdenResponse(
        id=orden.id,
        proveedor_id=orden.proveedor_id,
        insumo_id=orden.insumo_id,
        insumo_nombre=orden.insumo.nombre if orden.insumo else "",
        proveedor_nombre=orden.proveedor.razon_social if orden.proveedor else "",
        cantidad_solicitada=orden.cantidad_solicitada,
        estado=orden.estado,
        creada_en=orden.creada_en,
        recepcionada_en=orden.recepcionada_en,
    )


@router.get("", response_model=list[OrdenResponse])
def listar_ordenes(db: Session = Depends(get_db)):
    ordenes = (
        db.query(OrdenPedido)
        .options(joinedload(OrdenPedido.insumo), joinedload(OrdenPedido.proveedor))
        .order_by(OrdenPedido.id.desc())
        .all()
    )
    return [_to_orden_response(o) for o in ordenes]


@router.post("", response_model=OrdenResponse, status_code=status.HTTP_201_CREATED)
def crear_orden(payload: OrdenCreate, db: Session = Depends(get_db)):
    if not db.query(Proveedor).filter(Proveedor.id == payload.proveedor_id).first():
        raise HTTPException(status_code=404, detail="Proveedor no encontrado.")
    if not db.query(InsumoBodega).filter(InsumoBodega.id == payload.insumo_id).first():
        raise HTTPException(status_code=404, detail="Insumo no encontrado.")

    orden = OrdenPedido(
        proveedor_id=payload.proveedor_id,
        insumo_id=payload.insumo_id,
        cantidad_solicitada=payload.cantidad_solicitada,
        estado="BORRADOR_ALERTA",
    )
    db.add(orden)
    db.commit()
    db.refresh(orden)

    orden_completa = (
        db.query(OrdenPedido)
        .options(joinedload(OrdenPedido.insumo), joinedload(OrdenPedido.proveedor))
        .filter(OrdenPedido.id == orden.id)
        .first()
    )
    return _to_orden_response(orden_completa)


@router.patch("/{orden_id}/estado", response_model=OrdenResponse)
def actualizar_estado_orden(
    orden_id: int,
    payload: OrdenEstadoUpdate,
    db: Session = Depends(get_db),
):
    orden = (
        db.query(OrdenPedido)
        .options(joinedload(OrdenPedido.insumo), joinedload(OrdenPedido.proveedor))
        .filter(OrdenPedido.id == orden_id)
        .first()
    )
    if not orden:
        raise HTTPException(status_code=404, detail="Orden de pedido no encontrada.")

    if orden.estado == "RECEPCIONADA":
        raise HTTPException(status_code=422, detail="La orden ya fue recepcionada.")

    if payload.estado == "RECEPCIONADA":
        insumo = db.query(InsumoBodega).filter(InsumoBodega.id == orden.insumo_id).first()
        if insumo:
            insumo.stock_actual += orden.cantidad_solicitada
        orden.recepcionada_en = datetime.now()

    orden.estado = payload.estado
    db.commit()
    db.refresh(orden)
    return _to_orden_response(orden)