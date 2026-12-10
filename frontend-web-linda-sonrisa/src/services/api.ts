import { AgendarCitarRequest, EmitirBoletaRequest, InsumoItem, OrdenPedidoItem, ResumenOperativo, TokenResponse} from "../types/clinica";

const CORE_BASE = "/core-api";
const BODEGA_BASE = "/bodega-api";

export async function obtenerTokenJwt(email: string, roles: string[]): Promise<string> {
    const res = await fetch(`${CORE_BASE}/api/auth/token`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, roles }),
    });

    if (!res.ok) {
        const errText = await res.text();
        throw new Error(errText || `Error al obtener token (${res.status})`);
    }

    const data: TokenResponse = await res.json();
    const jwt = data.accessToken ?? data.token;
    if (!jwt){
        throw new Error("La Respuesta de /api/auth/token no incluyó un Token Válido.");
    }
    return jwt;
}

export async function agendarCita(payload: AgendarCitarRequest, token?: string): Promise<unknown> {
    const headers: Record<string, string> = { "Content-Type": "application/json" };
    if (token) headers.Authorization = `Bearer ${token}`;

    const res = await fetch(`${CORE_BASE}/api/citas`, {
        method: "POST",
        headers,
        body: JSON.stringify(payload),
    });

    const text = await res.text();
    if(!res.ok){
        throw new Error(text || `Error al agendar cita (${res.status})`);
    }
    return text ? JSON.parse(text) : { ok: true };
}

export async function anularCita(citaId: number, motivo: string, token?: string): Promise<unknown> {
    const headers: Record<string, string> = { "Content-Type": "application/json" };
    if (token) headers.Authorization = `Bearer ${token}`;

    const res = await fetch(`${CORE_BASE}/api/citas/${citaId}/anular`, {
        method: "PATCH",
        headers,
        body: JSON.stringify({ motivo }),
    });

    const text = await res.text();
    if (!res.ok) {
        throw new Error(text || `Error al anular cita (${res.status})`);
    }
    return text ? JSON.parse(text) : { ok: true };
}

export async function emitirBoleta(payload: EmitirBoletaRequest, token?: string): Promise<unknown> {
    const headers: Record<string, string> = { "Content-Type": "application/json" };
    if (token) headers.Authorization = `Bearer ${token}`;

    const res = await fetch(`${CORE_BASE}/api/boletas`, {
        method: "POST",
        headers,
        body: JSON.stringify(payload),
    });

    const text = await res.text();
    if (!res.ok) {
        throw new Error(text || `Error al emitir boleta (${res.status})`);
    }
    return text ? JSON.parse(text) : { ok: true };
}

export async function fetchResumenOperativo(): Promise<ResumenOperativo> {
    const res = await fetch(`${BODEGA_BASE}/api/reportes/resumen`);
    if (!res.ok) throw new Error(`Error al cargar resumen (${res.status})`);
    return res.json();
}

export async function fetchInsumos(soloCriticos = false): Promise<InsumoItem[]> {
    const res = await fetch(`${BODEGA_BASE}/api/bodega/insumos?solo_criticos=${soloCriticos}`);
    if (!res.ok) throw new Error(`Error al cargar insumos (${res.status})`);
    return res.json();
}

export async function fetchOrdenes(): Promise<OrdenPedidoItem[]> {
    const res = await fetch(`${BODEGA_BASE}/api/bodega/ordenes`);
    if (!res.ok) throw new Error(`Error al cargar órdenes (${res.status})`);
    return res.json();
}

export async function crearOrdenPedido(
    proveedorId: number,
    insumoId: number,
    cantidadSolicitada: number
): Promise<OrdenPedidoItem> {
    const res = await fetch(`${BODEGA_BASE}/api/bodega/ordenes`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            proveedor_id: proveedorId,
            insumo_id: insumoId,
            cantidad_solicitada: cantidadSolicitada,
        }),
    });
    if (!res.ok) {
        const err = await res.text();
        throw new Error(err || `Error al crear orden (${res.status})`);
    }
    return res.json();
}

export async function recepcionarOrden(ordenId: number): Promise<OrdenPedidoItem> {
    const res = await fetch(`${BODEGA_BASE}/api/bodega/ordenes/${ordenId}/estado`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ estado: "RECEPCIONADA" }),
    });
    if (!res.ok) {
        const err = await res.text();
        throw new Error(err || `Error al recepcionar orden (${res.status})`);
    }
    return res.json();
}