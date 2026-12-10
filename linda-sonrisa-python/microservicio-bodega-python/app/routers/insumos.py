from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session

from app.database import get_db
from app.models import InsumoBodega, Proveedor
from app.schemas import InsumoCreate, InsumoResponse

router = APIRouter(prefix="/api/bodega/insumos", tags=["Bodega - Insumos"])

def _to_response(insumo: InsumoBodega) -> InsumoResponse:
    return InsumoResponse(
        id=insumo.id,
        codigo_barras=insumo.codigo_barras,
        nombre=insumo.nombre,
        categoria=insumo.categoria,
        unidad_medida=insumo.unidad_medida,
        stock_actual=insumo.stock_actual,
        stock_critico=insumo.stock_critico,
        proveedor_preferido_id=insumo.proveedor_preferido_id,
        es_critico=insumo.stock_actual <= insumo.stock_critico,
    )

@router.get("", response_model=list[InsumoResponse])
def listar_insumos(solo_criticos: bool = False, db: Session = Depends(get_db)):
    insumos = db.query(InsumoBodega).order_by(InsumoBodega.nombre.asc()).all()
    if solo_criticos:
        insumos = [i for i in insumos if i.stock_actual <= i.stock_critico]
    return [_to_response(i) for i in insumos]

@router.post("", response_model=InsumoResponse, status_code=status.HTTP_201_CREATED)
def crear_insumo(payload: InsumoCreate, db: Session = Depends(get_db)):
    proveedor = db.query(Proveedor).filter(Proveedor.id == payload.proveedor_preferido_id).first()
    if not proveedor:
        raise HTTPException(status_code=404, detail="Proveedor preferido no encontrado.")

    existente = db.query(InsumoBodega).filter(InsumoBodega.codigo_barras == payload.codigo_barras).first()
    if existente:
        raise HTTPException(status_code=409, detail="Ya existe un insumo con ese código de barras.")

    insumo = InsumoBodega(**payload.model_dump())
    db.add(insumo)
    db.commit()
    db.refresh(insumo)
    return _to_response(insumo)

