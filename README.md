# 🦷 Clínica Odontológica "Linda Sonrisa" — Enterprise Platform

Plataforma multisistema distribuida para la gestión integral de la **Clínica Odontológica Linda Sonrisa**, diseñada bajo principios de **Arquitectura Hexagonal (Ports & Adapters)**, microservicios políglotas y persistencia relacional centralizada.

El sistema cubre el ciclo operativo completo de la clínica: agendamiento y anulación de citas médicas con reglas de negocio estrictas, evaluación socioeconómica con beneficios de descuento, emisión de boletas, control de inventario de insumos con alertas de stock crítico, gestión de órdenes de pedido a proveedores y reportes analíticos en tiempo real.

---

## 🏗️ Arquitectura del Multisistema

```text
┌────────────────────────────────────────────────────────────────────────────┐
│                           CAPA DE PRESENTACIÓN                             │
│                                                                            │
│   ┌──────────────────────────────────┐   ┌──────────────────────────────┐  │
│   │  Frontend Web (React + Vite)     │   │  App Escritorio (Python)     │  │
│   │  TypeScript + Tailwind CSS v4    │   │  Tkinter / CustomTkinter     │  │
│   │  Puerto: http://localhost:5173   │   │  Recepción & Bodega Local    │  │
│   └────────────────┬─────────────────┘   └──────────────┬───────────────┘  │
└────────────────────┼────────────────────────────────────┼──────────────────┘
                     │ Proxy / REST JSON                  │ REST JSON
        ┌────────────┴────────────┐                       │
        ▼                         ▼                       ▼
┌───────────────────────────────┐ ┌──────────────────────────────────────────┐
│  Core Backend Transaccional   │ │  Microservicio Bodega & Analítica        │
│  Java 21 + Spring Boot 3.4    │ │  Python 3.13 + FastAPI + SQLAlchemy      │
│  Hexagonal + Spring Security  │ │  Puerto: http://localhost:8000           │
│  Puerto: http://localhost:8080│ │  Swagger: /docs                          │
│  Swagger: /swagger-ui.html    │ └────────────────────┬─────────────────────┘
└───────────────┬───────────────┘                      │
                │ JPA / Hibernate                      │ SQLAlchemy / PyMySQL
                └──────────────────┬───────────────────┘
                                   ▼
                 ┌───────────────────────────────────┐
                 │     Base de Datos MySQL Local     │
                 │       Esquema: linda_sonrisa      │
                 │   Tablas, Triggers & Procedures   │
                 └───────────────────────────────────┘
