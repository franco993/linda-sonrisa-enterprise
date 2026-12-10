import { FormEvent, useEffect, useState } from "react";
import {
    agendarCita,
    crearOrdenPedido,
    emitirBoleta,
    fetchInsumos,
    fetchOrdenes,
    fetchResumenOperativo,
    obtenerTokenJwt,
    recepcionarOrden,
} from "./services/api";
import { InsumoItem, OrdenPedidoItem, ResumenOperativo } from "./types/clinica";

function defaultTomorrowIso(): string {
    const d = new Date(Date.now() + 36 * 60 * 60 * 1000);
    const pad = (n: number) => String(n).padStart(2, "0");
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

export function App() {
    const [tab, setTab] = useState<"citas" | "bodega">("citas");
    const [token, setToken] = useState<string>("");
    const [email, setEmail] = useState<string>("recepcion@lindasonrisa.cl");
    const [mensaje, setMensaje] = useState<string>("");
    const [error, setError] = useState<string>("");

    // Estado Cita
    const [pacienteId, setPacienteId] = useState<number>(1);
    const [odontologoId, setOdontologoId] = useState<number>(1);
    const [boxId, setBoxId] = useState<number>(1);
    const [servicioId, setServicioId] = useState<number>(1);
    const [fechaHoraLocal, setFechaHoraLocal] = useState<string>(defaultTomorrowIso());
    const [observaciones, setObservaciones] = useState<string>("Control dental general");

    // Estado Boleta
    const [atencionId, setAtencionId] = useState<number>(1);
    const [numeroBoleta, setNumeroBoleta] = useState<string>("BOL-2026-0001");
    const [montoBruto, setMontoBruto] = useState<number>(45000);
    const [descuentoPorcentaje, setDescuentoPorcentaje] = useState<number>(50);
    const [metodoPago, setMetodoPago] = useState<"EFECTIVO" | "DEBITO" | "CREDITO" | "CONVENIO_GRATUITO">("DEBITO");

    // Estado Bodega
    const [resumen, setResumen] = useState<ResumenOperativo | null>(null);
    const [insumos, setInsumos] = useState<InsumoItem[]>([]);
    const [ordenes, setOrdenes] = useState<OrdenPedidoItem[]>([]);
    const [soloCriticos, setSoloCriticos] = useState<boolean>(false);
    const [insumoSeleccionado, setInsumoSeleccionado] = useState<number>(1);
    const [proveedorSeleccionado, setProveedorSeleccionado] = useState<number>(1);
    const [cantidadSolicitada, setCantidadSolicitada] = useState<number>(20);

    const notificarOk = (msg: string) => {
        setError("");
        setMensaje(msg);
    };

    const notificarError = (err: unknown) => {
        setMensaje("");
        setError(err instanceof Error ? err.message : String(err));
    };

    const cargarBodega = async (criticos = soloCriticos) => {
        try {
            const [resData, insData, ordData] = await Promise.all([
                fetchResumenOperativo(),
                fetchInsumos(criticos),
                fetchOrdenes(),
            ]);
            setResumen(resData);
            setInsumos(insData);
            setOrdenes(ordData);
            if (insData.length > 0 && !insData.some((i) => i.id === insumoSeleccionado)) {
                setInsumoSeleccionado(insData[0].id);
                setProveedorSeleccionado(insData[0].proveedor_preferido_id);
            }
        } catch (err) {
            notificarError(err);
        }
    };

    useEffect(() => {
        cargarBodega(soloCriticos);
    }, [soloCriticos]);

    const handleLogin = async () => {
        try {
            const jwt = await obtenerTokenJwt(email, ["RECEPCION", "ADMIN"]);
            setToken(jwt);
            notificarOk("Token JWT obtenido correctamente desde Core API (:8080).");
        } catch (err) {
            notificarError(err);
        }
    };

    const handleAgendarCita = async (e: FormEvent) => {
        e.preventDefault();
        try {
            const isoConSegundos = fechaHoraLocal.length === 16 ? `${fechaHoraLocal}:00` : fechaHoraLocal;
            await agendarCita(
                {
                    pacienteId: Number(pacienteId),
                    odontologoId: Number(odontologoId),
                    boxId: Number(boxId),
                    servicioId: Number(servicioId),
                    fechaHoraInicio: isoConSegundos,
                    observaciones,
                },
                token || undefined
            );
            notificarOk(`Cita agendada para el paciente #${pacienteId} (${isoConSegundos}).`);
        } catch (err) {
            notificarError(err);
        }
    };

    const handleEmitirBoleta = async (e: FormEvent) => {
        e.preventDefault();
        try {
            await emitirBoleta(
                {
                    atencionId: Number(atencionId),
                    numeroBoleta,
                    montoBruto: Number(montoBruto),
                    descuentoPorcentaje: Number(descuentoPorcentaje),
                    metodoPago,
                },
                token || undefined
            );
            notificarOk(`Boleta ${numeroBoleta} emitida correctamente.`);
            await cargarBodega();
        } catch (err) {
            notificarError(err);
        }
    };

    const handleCrearOrden = async (e: FormEvent) => {
        e.preventDefault();
        try {
            await crearOrdenPedido(
                Number(proveedorSeleccionado),
                Number(insumoSeleccionado),
                Number(cantidadSolicitada)
            );
            notificarOk("Orden de pedido creada en estado BORRADOR_ALERTA.");
            await cargarBodega();
        } catch (err) {
            notificarError(err);
        }
    };

    const handleRecepcionar = async (ordenId: number) => {
        try {
            await recepcionarOrden(ordenId);
            notificarOk(`Orden #${ordenId} recepcionada y stock actualizado.`);
            await cargarBodega();
        } catch (err) {
            notificarError(err);
        }
    };

    const montoEstimado = Math.max(0, montoBruto * (1 - descuentoPorcentaje / 100));

    return (
        <div className="min-h-screen bg-slate-950 text-slate-100">
            <header className="border-b border-slate-800 bg-slate-900/90 px-6 py-4">
                <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4">
                    <div>
                        <h1 className="text-xl font-bold text-cyan-400">
                            Clínica Odontológica Linda Sonrisa
                        </h1>
                        <p className="text-xs text-slate-400">
                            Web Portal · Core Java (:8080) + Bodega &amp; Analítica FastAPI (:8000)
                        </p>
                    </div>

                    <div className="flex items-center gap-2">
                        <button
                            type="button"
                            onClick={() => setTab("citas")}
                            className={`rounded-lg px-4 py-2 text-sm font-medium transition ${
                                tab === "citas"
                                    ? "bg-cyan-500 text-slate-950"
                                    : "bg-slate-800 text-slate-300 hover:bg-slate-700"
                            }`}
                        >
                            Citas y Boletas
                        </button>
                        <button
                            type="button"
                            onClick={() => {
                                setTab("bodega");
                                cargarBodega();
                            }}
                            className={`rounded-lg px-4 py-2 text-sm font-medium transition ${
                                tab === "bodega"
                                    ? "bg-cyan-500 text-slate-950"
                                    : "bg-slate-800 text-slate-300 hover:bg-slate-700"
                            }`}
                        >
                            Bodega y Reportes
                        </button>
                    </div>
                </div>
            </header>

            <main className="mx-auto max-w-6xl space-y-6 px-6 py-6">
                {/* Barra JWT */}
                <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-slate-800 bg-slate-900 p-4">
                    <div className="flex flex-wrap items-center gap-2">
                        <input
                            type="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            className="rounded-lg border border-slate-700 bg-slate-950 px-3 py-1.5 text-sm text-slate-100"
                            placeholder="correo@lindasonrisa.cl"
                        />
                        <button
                            type="button"
                            onClick={handleLogin}
                            className="rounded-lg bg-emerald-500 px-3.5 py-1.5 text-sm font-semibold text-slate-950 hover:bg-emerald-400"
                        >
                            Obtener JWT
                        </button>
                    </div>
                    <span className="text-xs text-slate-400">
            Estado JWT: {token ? "Activo en sesión" : "Sin token (opcional si endpoints son públicos)"}
          </span>
                </div>

                {mensaje && (
                    <div className="rounded-xl border border-emerald-700/60 bg-emerald-950/50 px-4 py-3 text-sm text-emerald-300">
                        {mensaje}
                    </div>
                )}
                {error && (
                    <div className="rounded-xl border border-rose-700/60 bg-rose-950/50 px-4 py-3 text-sm text-rose-300">
                        {error}
                    </div>
                )}

                {tab === "citas" ? (
                    <div className="grid gap-6 md:grid-cols-2">
                        {/* Agendar Cita */}
                        <form
                            onSubmit={handleAgendarCita}
                            className="space-y-4 rounded-xl border border-slate-800 bg-slate-900 p-5"
                        >
                            <h2 className="text-lg font-semibold text-white">Agendar Cita Médica</h2>
                            <div className="grid grid-cols-2 gap-3">
                                <label className="text-xs text-slate-400">
                                    ID Paciente
                                    <input
                                        type="number"
                                        min={1}
                                        value={pacienteId}
                                        onChange={(e) => setPacienteId(Number(e.target.value))}
                                        className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                    />
                                </label>
                                <label className="text-xs text-slate-400">
                                    ID Odontólogo
                                    <input
                                        type="number"
                                        min={1}
                                        value={odontologoId}
                                        onChange={(e) => setOdontologoId(Number(e.target.value))}
                                        className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                    />
                                </label>
                                <label className="text-xs text-slate-400">
                                    ID Box Dental
                                    <input
                                        type="number"
                                        min={1}
                                        value={boxId}
                                        onChange={(e) => setBoxId(Number(e.target.value))}
                                        className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                    />
                                </label>
                                <label className="text-xs text-slate-400">
                                    ID Servicio
                                    <input
                                        type="number"
                                        min={1}
                                        value={servicioId}
                                        onChange={(e) => setServicioId(Number(e.target.value))}
                                        className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                    />
                                </label>
                            </div>

                            <label className="block text-xs text-slate-400">
                                Fecha y Hora Inicio (mín. 24 h de anticipación)
                                <input
                                    type="datetime-local"
                                    value={fechaHoraLocal}
                                    onChange={(e) => setFechaHoraLocal(e.target.value)}
                                    className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                    required
                                />
                            </label>

                            <label className="block text-xs text-slate-400">
                                Observaciones
                                <input
                                    type="text"
                                    value={observaciones}
                                    onChange={(e) => setObservaciones(e.target.value)}
                                    className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                />
                            </label>

                            <button
                                type="submit"
                                className="w-full rounded-lg bg-cyan-500 py-2.5 text-sm font-semibold text-slate-950 hover:bg-cyan-400"
                            >
                                Registrar Cita
                            </button>
                        </form>

                        {/* Emitir Boleta */}
                        <form
                            onSubmit={handleEmitirBoleta}
                            className="space-y-4 rounded-xl border border-slate-800 bg-slate-900 p-5"
                        >
                            <h2 className="text-lg font-semibold text-white">Emitir Boleta de Atención</h2>
                            <div className="grid grid-cols-2 gap-3">
                                <label className="text-xs text-slate-400">
                                    ID Atención
                                    <input
                                        type="number"
                                        min={1}
                                        value={atencionId}
                                        onChange={(e) => setAtencionId(Number(e.target.value))}
                                        className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                    />
                                </label>
                                <label className="text-xs text-slate-400">
                                    N° Boleta
                                    <input
                                        type="text"
                                        value={numeroBoleta}
                                        onChange={(e) => setNumeroBoleta(e.target.value)}
                                        className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                        required
                                    />
                                </label>
                                <label className="text-xs text-slate-400">
                                    Monto Bruto ($)
                                    <input
                                        type="number"
                                        min={0}
                                        step="100"
                                        value={montoBruto}
                                        onChange={(e) => setMontoBruto(Number(e.target.value))}
                                        className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                    />
                                </label>
                                <label className="text-xs text-slate-400">
                                    Descuento Socioeconómico (%)
                                    <select
                                        value={descuentoPorcentaje}
                                        onChange={(e) => setDescuentoPorcentaje(Number(e.target.value))}
                                        className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                    >
                                        <option value={0}>0% (Sin beneficio)</option>
                                        <option value={50}>50%</option>
                                        <option value={75}>75%</option>
                                        <option value={100}>100% (Gratuito)</option>
                                    </select>
                                </label>
                            </div>

                            <label className="block text-xs text-slate-400">
                                Método de Pago
                                <select
                                    value={metodoPago}
                                    onChange={(e) =>
                                        setMetodoPago(
                                            e.target.value as "EFECTIVO" | "DEBITO" | "CREDITO" | "CONVENIO_GRATUITO"
                                        )
                                    }
                                    className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                >
                                    <option value="DEBITO">Débito</option>
                                    <option value="EFECTIVO">Efectivo</option>
                                    <option value="CREDITO">Crédito</option>
                                    <option value="CONVENIO_GRATUITO">Convenio Gratuito</option>
                                </select>
                            </label>

                            <div className="rounded-lg bg-slate-950 p-3 text-sm">
                                Total estimado a pagar:{" "}
                                <strong className="text-emerald-400">${montoEstimado.toLocaleString("es-CL")}</strong>
                            </div>

                            <button
                                type="submit"
                                className="w-full rounded-lg bg-emerald-500 py-2.5 text-sm font-semibold text-slate-950 hover:bg-emerald-400"
                            >
                                Emitir Boleta
                            </button>
                        </form>
                    </div>
                ) : (
                    <div className="space-y-6">
                        {/* Tarjetas de resumen */}
                        {resumen && (
                            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
                                <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">
                                    <p className="text-xs text-slate-400">Insumos Registrados</p>
                                    <p className="mt-1 text-2xl font-bold text-white">{resumen.total_insumos}</p>
                                </div>
                                <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">
                                    <p className="text-xs text-slate-400">Stock Crítico</p>
                                    <p className="mt-1 text-2xl font-bold text-amber-400">
                                        {resumen.insumos_en_stock_critico}
                                    </p>
                                </div>
                                <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">
                                    <p className="text-xs text-slate-400">Órdenes Pendientes</p>
                                    <p className="mt-1 text-2xl font-bold text-cyan-400">{resumen.ordenes_pendientes}</p>
                                </div>
                                <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">
                                    <p className="text-xs text-slate-400">Recaudación Total</p>
                                    <p className="mt-1 text-2xl font-bold text-emerald-400">
                                        ${Number(resumen.recaudacion_total).toLocaleString("es-CL")}
                                    </p>
                                </div>
                            </div>
                        )}

                        {/* Crear Orden de Pedido */}
                        <form
                            onSubmit={handleCrearOrden}
                            className="flex flex-wrap items-end gap-3 rounded-xl border border-slate-800 bg-slate-900 p-4"
                        >
                            <label className="text-xs text-slate-400">
                                Insumo
                                <select
                                    value={insumoSeleccionado}
                                    onChange={(e) => {
                                        const id = Number(e.target.value);
                                        setInsumoSeleccionado(id);
                                        const found = insumos.find((i) => i.id === id);
                                        if (found) setProveedorSeleccionado(found.proveedor_preferido_id);
                                    }}
                                    className="mt-1 block rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                >
                                    {insumos.map((i) => (
                                        <option key={i.id} value={i.id}>
                                            {i.nombre} (Stock: {i.stock_actual}/{i.stock_critico})
                                        </option>
                                    ))}
                                </select>
                            </label>

                            <label className="text-xs text-slate-400">
                                Proveedor ID
                                <input
                                    type="number"
                                    min={1}
                                    value={proveedorSeleccionado}
                                    onChange={(e) => setProveedorSeleccionado(Number(e.target.value))}
                                    className="mt-1 block w-28 rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                />
                            </label>

                            <label className="text-xs text-slate-400">
                                Cantidad
                                <input
                                    type="number"
                                    min={1}
                                    value={cantidadSolicitada}
                                    onChange={(e) => setCantidadSolicitada(Number(e.target.value))}
                                    className="mt-1 block w-28 rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white"
                                />
                            </label>

                            <button
                                type="submit"
                                className="rounded-lg bg-cyan-500 px-4 py-2 text-sm font-semibold text-slate-950 hover:bg-cyan-400"
                            >
                                Generar Orden
                            </button>

                            <label className="ml-auto flex items-center gap-2 text-xs text-slate-300">
                                <input
                                    type="checkbox"
                                    checked={soloCriticos}
                                    onChange={(e) => setSoloCriticos(e.target.checked)}
                                />
                                Solo stock crítico
                            </label>
                        </form>

                        {/* Tablas Bodega */}
                        <div className="grid gap-6 lg:grid-cols-2">
                            <div className="overflow-x-auto rounded-xl border border-slate-800 bg-slate-900 p-4">
                                <h3 className="mb-3 font-semibold text-white">Insumos en Bodega</h3>
                                <table className="w-full text-left text-xs">
                                    <thead className="border-b border-slate-800 text-slate-400">
                                    <tr>
                                        <th className="py-2">Insumo</th>
                                        <th className="py-2">Stock</th>
                                        <th className="py-2">Crítico</th>
                                        <th className="py-2">Estado</th>
                                    </tr>
                                    </thead>
                                    <tbody className="divide-y divide-slate-800/70">
                                    {insumos.map((item) => (
                                        <tr key={item.id}>
                                            <td className="py-2 font-medium text-slate-200">{item.nombre}</td>
                                            <td className="py-2">{item.stock_actual}</td>
                                            <td className="py-2">{item.stock_critico}</td>
                                            <td className="py-2">
                          <span
                              className={`rounded-full px-2 py-0.5 text-[11px] font-semibold ${
                                  item.es_critico
                                      ? "bg-amber-500/20 text-amber-300"
                                      : "bg-emerald-500/20 text-emerald-300"
                              }`}
                          >
                            {item.es_critico ? "CRÍTICO" : "OK"}
                          </span>
                                            </td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>

                            <div className="overflow-x-auto rounded-xl border border-slate-800 bg-slate-900 p-4">
                                <h3 className="mb-3 font-semibold text-white">Órdenes de Pedido</h3>
                                <table className="w-full text-left text-xs">
                                    <thead className="border-b border-slate-800 text-slate-400">
                                    <tr>
                                        <th className="py-2">#</th>
                                        <th className="py-2">Insumo</th>
                                        <th className="py-2">Cant.</th>
                                        <th className="py-2">Estado</th>
                                        <th className="py-2">Acción</th>
                                    </tr>
                                    </thead>
                                    <tbody className="divide-y divide-slate-800/70">
                                    {ordenes.map((ord) => (
                                        <tr key={ord.id}>
                                            <td className="py-2">{ord.id}</td>
                                            <td className="py-2 text-slate-200">{ord.insumo_nombre}</td>
                                            <td className="py-2">{ord.cantidad_solicitada}</td>
                                            <td className="py-2">{ord.estado}</td>
                                            <td className="py-2">
                                                {ord.estado !== "RECEPCIONADA" && ord.estado !== "CANCELADA" ? (
                                                    <button
                                                        type="button"
                                                        onClick={() => handleRecepcionar(ord.id)}
                                                        className="rounded bg-emerald-500 px-2.5 py-1 text-[11px] font-semibold text-slate-950 hover:bg-emerald-400"
                                                    >
                                                        Recepcionar
                                                    </button>
                                                ) : (
                                                    <span className="text-slate-500">—</span>
                                                )}
                                            </td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                )}
            </main>
        </div>
    );
}

export default App;