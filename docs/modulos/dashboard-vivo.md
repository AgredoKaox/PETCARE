# Dashboard vivo

## 1. Objetivo

Actualizar los KPIs del dashboard al crear, editar o eliminar una mascota,
sin recargar la página.

## 2. Requisitos que cubre

- RF10: Dashboard del propietario.

## 3. Alcance

Solo se actualizan los seis KPIs existentes: mascotas, citas próximas,
vacunas pendientes, vacunas vencidas, tratamientos activos y alertas
pendientes.

No incluye gráficos ni dashboard de administrador.

## 4. Disparadores

Después de crear, editar o eliminar una mascota, el frontend vuelve a pedir
el resumen de `GET /api/dashboard/propietario` y actualiza las seis cifras.

## 5. Pendientes de confirmación

- No hay pendientes de confirmación.
