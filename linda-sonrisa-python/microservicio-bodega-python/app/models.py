from datetime import datetime
from decimal import Decimal
from sqlalchemy import Column, DateTime, Enum, ForeignKey, Integer, Numeric, String, func
from sqlalchemy.orm import relationship

from app.database import Base

class Proveedor(Base):
    __tablename__ = "proveedores"

    id = Column(Integer, primary_key=True, index=True )
    rut_empresa = Column(String(12), unique=True, nullable=False)
    razon_social = Column(String(150), nullable=False)
    contacto_nombre = Column(String(100))
    email_pedidos = Column(String(120), nullable=False)
    telefono = Column(String(20))

class InsumoBodega(Base):
    __tablename__ = "insumos_bodega"

    id = Column(Integer, primary_key=True, index=True)
    codigo_barras = Column(String(50), unique=True, nullable=False, index=True)
    nombre = Column(String(120), nullable=False)
    categoria = Column(String(60), nullable=False)
    unidad_medida = Column(String(20), nullable=False)
    stock_actual = Column(Integer, nullable=False, default=0)
    stock_critico = Column(Integer, nullable=False, default=10)
    proveedor_preferido_id = Column(Integer, ForeignKey("proveedores.id"), nullable=False)

    proveedor = relationship("Proveedor")

class OrdenPedido(Base):
    __tablename__ = "ordenes_pedido"

    id = Column(Integer, primary_key=True, index=True)
    proveedor_id = Column(Integer, ForeignKey("proveedores.id"), nullable=False)
    insumo_id = Column(Integer, ForeignKey("insumos_bodega.id"), nullable=False)
    cantidad_solicitada = Column(Integer, nullable=False)
    estado = Column(
        Enum("BORRADOR_ALERTA", "ENVIADA", "RECEPCIONADA", "CANCELADA", name="estado_orden_enum"),
        nullable=False,
        default="BORRADOR_ALERTA",
    )
    creada_en = Column(DateTime, server_default=func.now())
    recepcionada_en = Column(DateTime, nullable=True)

    proveedor = relationship("Proveedor")
    insumo = relationship("InsumoBodega")

class Boleta(Base):
    __tablename__ = "boletas"

    id = Column(Integer, primary_key=True, index=True)
    numero_boleta = Column(String(30), unique=True, nullable=False)
    atencion_id = Column(Integer, unique=True, nullable=False)
    monto_bruto = Column(Numeric(10, 2), nullable=False)
    descuento_aplicado = Column(Numeric(10, 2), nullable=False, default=Decimal("0.00"))
    monto_total = Column(Numeric(10, 2), nullable=False)
    metodo_pago = Column(
        Enum("EFECTIVO", "DEBITO", "CREDITO", "CONVENIO_GRATUITO", name="metodo_pago_enum"),
        nullable=False,
    )
    emitida_en = Column(DateTime, nullable=False)

