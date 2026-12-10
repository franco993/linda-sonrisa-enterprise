from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.config import settings
from app.routers import insumos, ordenes, reportes

app = FastAPI(
    title=settings.app_title,
    version="1.0",
    description="Microservicio de Bodega, Órdenes de Pedido y Analítica Para Clínica Odontologica Linda Sonrisa",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(insumos.router)
app.include_router(ordenes.router)
app.include_router(reportes.router)

@app.get("/health")
def health():
    return {"status": "ok", "service": "microservice-bodega-python"}