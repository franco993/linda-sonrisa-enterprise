from datetime import datetime
from decimal import Decimal
from typing import Optional, Literal
from pydantic import BaseModel, ConfigDict, Field

class InsumoCreate(BaseModel):
    codigo_barras: str = Field(..., min_length=2, max_length=50)
    nombre: str = Field(..., min_length=2, max_length=120)
    categoria: str = Field(..., min_length=2, max_length=60)
    unidad_medida: str = Field(..., min_length=1, max_length=20)
    stock_actual: int = Field(..., ge=0)
    stock_critico: int = Field(..., ge=0)
    proveedor_preferido_id: int = Field(..., gt=0)


class InsumoResponse(BaseModel):
    id: int
    codigo_barras: str
    nombre: str
    categoria: str
    unidad_medida: str
    stock_actual: int
    stock_critico: int
    proveedor_preferido_id: int
    es_critico: bool

    model_config = ConfigDict(from_attributes=True)


class OrdenCreate(BaseModel):
    proveedor_id: int = Field(..., gt=0)
    insumo_id: int = Field(..., gt=0)
    cantidad_solicitada: int = Field(..., gt=0)


class OrdenEstadoUpdate(BaseModel):
    estado: Literal["ENVIADA", "RECEPCIONADA", "CANCELADA"]


class OrdenResponse(BaseModel):
    id: int
    proveedor_id: int
    insumo_id: int
    insumo_nombre: str
    proveedor_nombre: str
    cantidad_solicitada: int
    estado: str
    creada_en: Optional[datetime] = None
    recepcionada_en: Optional[datetime] = None


class ResumenOperativoResponse(BaseModel):
    total_insumos: int
    insumos_en_stock_critico: int
    ordenes_pendientes: int
    total_boletas_emitidas: int
    recaudacion_total: Decimal
    descuentos_otorgados_total: Decimal