export interface TokenResponse {
    accessToken?: string;
    token?: string;
}

export interface AgendarCitarRequest {
    pacienteId: number;
    odontologoId: number;
    boxId: number;
    servicioId: number;
    fechaHoraInicio: string; // ISO Local: YYYY-MM-DDTHH:mm::ss
    observaciones?: string;
}

export interface EmitirBoletaRequest {
    atencionId: number;
    numeroBoleta: string;
    montoBruto: number;
    descuentoPorcentaje: number;
    metodoPago: "EFECTIVO" | "DEBITO" | "CREDITO" | "CONVENIO_GRATUITO";
}

export interface InsumoItem {
    id: number;
    codigo_barras: string;
    nombre: string;
    categoria: string;
    unidad_medida: string;
    stock_actual: number;
    stock_critico: number;
    proveedor_preferido_id: number;
    es_critico: boolean;
}

export interface OrdenPedidoItem {
    id: number;
    proveedor_id: number;
    insumo_id: number;
    insumo_nombre: string;
    proveedor_nombre: string;
    cantidad_solicitada: number;
    estado: "BORRADOR_ALERTA" | "ENVIADA" | "RECEPCIONADA" | "CANCELADA";
    creada_en: string | null;
    recepcionada_en: string | null;
}

export interface ResumenOperativo {
    total_insumos: number;
    insumos_en_stock_critico: number;
    ordenes_pendientes: number;
    total_boletas_emitidas: number;
    recaudacion_total: string | number;
    descuentos_otorgados_total: string | number;
}