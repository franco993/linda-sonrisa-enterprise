from decimal import Decimal
from fastapi import APIRouter, Depends
from sqlalchemy import func
from sqlalchemy.orm import Session

from app.database import get_db
from app.models import Boleta, InsumoBodega, OrdenPedido
from app.schemas import ResumenOperativoResponse

router = APIRouter(prefix="/api/reportes", tags=["Analítica y Reportes"])


@router.get("/resumen", response_model=ResumenOperativoResponse)
def obtener_resumen(db: Session = Depends(get_db)):
    insumos = db.query(InsumoBodega).all()
    total_insumos = len(insumos)
    insumos_criticos = sum(1 for i in insumos if i.stock_actual <= i.stock_critico)

    ordenes_pendientes = (
        db.query(func.count(OrdenPedido.id))
        .filter(OrdenPedido.estado.in_(["BORRADOR_ALERTA", "ENVIADA"]))
        .scalar()
        or 0
    )

    total_boletas = db.query(func.count(Boleta.id)).scalar() or 0
    recaudacion_total = db.query(func.coalesce(func.sum(Boleta.monto_total), Decimal("0.00"))).scalar()
    descuentos_total = db.query(func.coalesce(func.sum(Boleta.descuento_aplicado), Decimal("0.00"))).scalar()

    return ResumenOperativoResponse(
        total_insumos=total_insumos,
        insumos_en_stock_critico=insumos_criticos,
        ordenes_pendientes=ordenes_pendientes,
        total_boletas_emitidas=total_boletas,
        recaudacion_total=Decimal(str(recaudacion_total)),
        descuentos_otorgados_total=Decimal(str(descuentos_total)),
    )