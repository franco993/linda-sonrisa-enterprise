import tkinter as tk
from tkinter import messagebox, ttk
import requests

API_BASE_URL = "http://localhost:8000"

class LindaSonrisaDesktopApp(tk.Tk):
    def __init__(self):
        super().__init__()
        self.title("Clínica Linda Sonrisa — Bodega y Recepción (Python)")
        self.geometry("920x560")
        self.configure(bg="#12161f")
        self._build_ui()
        self.cargar_datos()

    def _build_ui(self):
        header = tk.Frame(self, bg="#1b2230", padx=16, pady=12)
        header.pack(fill="x")

        tk.Label(
            header,
            text="Clínica Odontológica Linda Sonrisa — Control de Bodega y Órdenes",
            font=("Helvetica", 15, "bold"),
            bg="#1b2230",
            fg="#f1f5f9",
        ).pack(side="left")

        btn_frame = tk.Frame(header, bg="#1b2230")
        btn_frame.pack(side="right")

        self.solo_criticos_var = tk.BooleanVar(value=False)
        tk.Checkbutton(
            btn_frame,
            text="Solo stock crítico",
            variable=self.solo_criticos_var,
            command=self.cargar_datos,
            bg="#1b2230",
            fg="#e2e8f0",
            selectcolor="#12161f",
            activebackground="#1b2230",
            activeforeground="#ffffff",
        ).pack(side="left", padx=8)

        tk.Button(
            btn_frame,
            text="Actualizar",
            command=self.cargar_datos,
            bg="#2563eb",
            fg="white",
            relief="flat",
            padx=12,
            pady=4,
        ).pack(side="left", padx=4)

        tk.Button(
            btn_frame,
            text="Recepcionar Orden Seleccionada",
            command=self.recepcionar_orden_seleccionada,
            bg="#059669",
            fg="white",
            relief="flat",
            padx=12,
            pady=4,
        ).pack(side="left", padx=4)

        self.lbl_resumen = tk.Label(
            self,
            text="Cargando resumen...",
            font=("Helvetica", 10),
            bg="#12161f",
            fg="#94a3b8",
            padx=16,
            pady=6,
        )
        self.lbl_resumen.pack(anchor="w")

        # Tabla de Insumos
        tk.Label(
            self,
            text="Inventario de Insumos",
            font=("Helvetica", 12, "bold"),
            bg="#12161f",
            fg="#e2e8f0",
            padx=16,
        ).pack(anchor="w")

        self.tree_insumos = ttk.Treeview(
            self,
            columns=("id", "codigo", "nombre", "stock", "critico", "alerta"),
            show="headings",
            height=8,
        )
        for col, text, w in [
            ("id", "ID", 50),
            ("codigo", "Código", 130),
            ("nombre", "Insumo", 320),
            ("stock", "Stock Actual", 110),
            ("critico", "Stock Crítico", 110),
            ("alerta", "Estado", 130),
        ]:
            self.tree_insumos.heading(col, text=text)
            self.tree_insumos.column(col, width=w, anchor="center" if w < 200 else "w")
        self.tree_insumos.pack(fill="x", padx=16, pady=(4, 12))

        # Tabla de Órdenes de Pedido
        tk.Label(
            self,
            text="Órdenes de Pedido (Selecciona una y presiona Recepcionar)",
            font=("Helvetica", 12, "bold"),
            bg="#12161f",
            fg="#e2e8f0",
            padx=16,
        ).pack(anchor="w")

        self.tree_ordenes = ttk.Treeview(
            self,
            columns=("id", "insumo", "proveedor", "cantidad", "estado"),
            show="headings",
            height=8,
        )
        for col, text, w in [
            ("id", "Orden #", 70),
            ("insumo", "Insumo", 260),
            ("proveedor", "Proveedor", 240),
            ("cantidad", "Cantidad", 100),
            ("estado", "Estado", 150),
        ]:
            self.tree_ordenes.heading(col, text=text)
            self.tree_ordenes.column(col, width=w, anchor="center" if w < 200 else "w")
        self.tree_ordenes.pack(fill="both", expand=True, padx=16, pady=(4, 16))

    def cargar_datos(self):
        try:
            resumen = requests.get(f"{API_BASE_URL}/api/reportes/resumen", timeout=5).json()
            self.lbl_resumen.config(
                text=(
                    f"Insumos: {resumen['total_insumos']} | "
                    f"Stock crítico: {resumen['insumos_en_stock_critico']} | "
                    f"Órdenes pendientes: {resumen['ordenes_pendientes']} | "
                    f"Recaudación: ${resumen['recaudacion_total']}"
                )
            )

            params = {"solo_criticos": str(self.solo_criticos_var.get()).lower()}
            insumos = requests.get(f"{API_BASE_URL}/api/bodega/insumos", params=params, timeout=5).json()
            self.tree_insumos.delete(*self.tree_insumos.get_children())
            for item in insumos:
                estado_txt = "CRÍTICO" if item["es_critico"] else "OK"
                self.tree_insumos.insert(
                    "",
                    "end",
                    values=(
                        item["id"],
                        item["codigo_barras"],
                        item["nombre"],
                        item["stock_actual"],
                        item["stock_critico"],
                        estado_txt,
                    ),
                )

            ordenes = requests.get(f"{API_BASE_URL}/api/bodega/ordenes", timeout=5).json()
            self.tree_ordenes.delete(*self.tree_ordenes.get_children())
            for orden in ordenes:
                self.tree_ordenes.insert(
                    "",
                    "end",
                    values=(
                        orden["id"],
                        orden["insumo_nombre"],
                        orden["proveedor_nombre"],
                        orden["cantidad_solicitada"],
                        orden["estado"],
                    ),
                )
        except requests.RequestException as exc:
            messagebox.showerror(
                "Error de conexión",
                f"No se pudo conectar a FastAPI ({API_BASE_URL}).\nAsegúrate de tener el servidor encendido.\n\nDetalle: {exc}",
            )

    def recepcionar_orden_seleccionada(self):
        selected = self.tree_ordenes.selection()
        if not selected:
            messagebox.showwarning("Selección requerida", "Selecciona una orden de pedido en la tabla.")
            return

        orden_id = self.tree_ordenes.item(selected[0], "values")[0]
        try:
            resp = requests.patch(
                f"{API_BASE_URL}/api/bodega/ordenes/{orden_id}/estado",
                json={"estado": "RECEPCIONADA"},
                timeout=5,
            )
            if resp.status_code == 200:
                messagebox.showinfo("Recepción exitosa", f"La orden #{orden_id} fue recepcionada y el stock actualizado.")
                self.cargar_datos()
            else:
                detalle = resp.json().get("detail", resp.text)
                messagebox.showerror("No se pudo recepcionar", str(detalle))
        except requests.RequestException as exc:
            messagebox.showerror("Error de red", str(exc))


if __name__ == "__main__":
    app = LindaSonrisaDesktopApp()
    app.mainloop()