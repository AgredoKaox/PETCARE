# Módulo: Dashboard del propietario

## 1. Objetivo

Documentar el dashboard del propietario dentro del panel existente. Esta fase
mostrará únicamente seis indicadores reales obtenidos de
`vista_dashboard_usuario`.

El dashboard:

- Se muestra en `frontend/pages/panel.html`, debajo de la cabecera existente.
- Se consulta después de verificar la sesión.
- Muestra datos del usuario autenticado.
- No recibe ni utiliza un `usuario_id` desde el frontend.
- No incluye gráficos.
- No se muestra al administrador en esta fase.

## 2. Requisitos que cubre

| Requisito | Aplicación al módulo |
|---|---|
| RF10: Dashboard del propietario | Presenta los seis KPIs del usuario autenticado. |
| RNF01: Interfaz clara e intuitiva | Estados de carga y error, etiquetas en español y diseño usable dentro del panel. |
| RNF07: Manejo de errores sin detalles técnicos | Los errores deben ser genéricos y no revelar SQL, trazas ni datos técnicos. |

Los textos anteriores se toman del alcance confirmado para esta tarea. El
documento oficial `docs/requisitos.md` no existe en el repositorio actual.

## 3. Alcance

### Incluye

- Endpoint `GET /api/dashboard/propietario`.
- Los seis KPIs de `vista_dashboard_usuario`:
  - `total_mascotas`
  - `citas_proximas_7d`
  - `vacunas_pendientes_30d`
  - `vacunas_vencidas`
  - `tratamientos_activos`
  - `alertas_pendientes`
- Integración en `frontend/pages/panel.html`.
- Estado de carga.
- Mensaje de error si falla la petición.
- Aviso visible de que los datos mostrados son datos de demostración.

### Fuera de alcance

- Gráficos.
- Dashboard de administrador.
- Dashboard de veterinario.
- Gestión de mascotas.
- `vista_dashboard_mascotas_especie`.
- `vista_dashboard_citas_proximas`.
- `dashboard.ver_global`.

El administrador no verá este dashboard en esta fase.

## 4. Endpoint

### `GET /api/dashboard/propietario`

| Aspecto | Definición |
|---|---|
| Acceso | Requiere token |
| Cabecera | `Authorization: Bearer <token>` |
| Permiso | `dashboard.ver_propio` |
| Entrada | Ningún cuerpo. El frontend no envía `usuario_id`. |
| Respuesta exitosa | HTTP 200 con los seis KPIs |
| Errores | HTTP 401 sin token o con token inválido; HTTP 403 sin permiso; HTTP 500 con error interno genérico |

La respuesta exitosa contiene un objeto JSON con los seis campos siguientes:

```json
{
  "totalMascotas": 1,
  "citasProximas7d": 0,
  "vacunasPendientes30d": 1,
  "vacunasVencidas": 0,
  "tratamientosActivos": 0,
  "alertasPendientes": 1
}
```

Los valores del ejemplo corresponden a la fecha de referencia
`2026-12-23` y a los datos de demostración de Laura. Los valores reales
dependen de `NOW()` y `CURDATE()` en la base de datos.

La conversión de los nombres de columnas de la vista, como
`vacunas_pendientes_30d`, a las claves JSON camelCase, como
`vacunasPendientes30d`, ocurre en la capa **service**. El servicio construye
el DTO con campos camelCase. La vista conserva los nombres snake_case y el
frontend no realiza esta conversión.

Los errores deben usar el formato `{"error":"mensaje"}`.

Para un error interno, la respuesta debe ser:

```json
{"error":"Error interno del servidor"}
```

El detalle técnico solo se registra en el log. Nunca se devuelve al cliente.

## 5. Tablas y vistas que usa

| Recurso | Uso |
|---|---|
| `vista_dashboard_usuario` | Solo lectura. Devuelve los seis KPIs por `usuario_id`. |
| `vista_permisos_rol` | Solo lectura. Confirma que el rol del usuario tiene `dashboard.ver_propio`. |
| `sesiones` | Lectura. Verifica el token, `cerrada_en` y `expira_en`. |

El backend debe leer el usuario desde la sesión asociada al token. No debe
leer un `usuario_id` de la URL, del cuerpo ni de parámetros de consulta.

## 6. Regla de seguridad

El `usuario_id` sale del token validado:

1. El filtro de autenticación recibe el token de `Authorization`.
2. Calcula su hash SHA-256.
3. Busca la sesión correspondiente en `sesiones`.
4. Rechaza la petición si `cerrada_en` no es `NULL` o si `expira_en` ya pasó.
5. Obtiene el usuario y el rol asociados a la sesión.
6. Lee los permisos desde `vista_permisos_rol`.
7. Exige `dashboard.ver_propio`.
8. Filtra `vista_dashboard_usuario` por el `usuario_id` de la sesión.

El frontend nunca envía `usuario_id`. El backend ignora cualquier parámetro
de consulta recibido y siempre obtiene el usuario del token. Nunca usa
`usuario_id` recibido desde la petición para elegir el dashboard.

## 7. Comportamiento del frontend

`frontend/pages/panel.html` debe:

1. Cargar la cabecera existente.
2. Verificar la sesión mediante `GET /api/auth/sesion`.
3. Si la sesión es válida y contiene el permiso `dashboard.ver_propio`, llamar
   a `GET /api/dashboard/propietario`.
4. Mostrar el texto exacto `Cargando tu resumen…` mientras espera la respuesta.
5. Mostrar las seis cifras con etiquetas en español:
   - Mascotas
   - Citas próximas (7 días)
   - Vacunas por vencer (30 días)
   - Vacunas vencidas
   - Tratamientos activos
   - Alertas pendientes
6. Si falla la petición, mostrar exactamente:
   `No pudimos cargar tu resumen. Intenta de nuevo.`.
7. Mostrar un aviso visible: `Datos de demostración`.

Si `GET /api/auth/sesion` falla, el panel debe seguir el comportamiento ya
documentado en `frontend-login.md`: borrar el token y volver al login.

El dashboard debe quedar debajo de la cabecera existente. No debe crear una
página nueva, sidebar ni gráficos.

## 8. Datos de demostración

Los datos siguientes son datos de prueba. No representan información real.

La cuenta de demostración es:

| Campo | Valor |
|---|---|
| `id` | 1 |
| `rol_id` | 1 (`Usuario`) |
| `nombre_completo` | Laura Gómez |
| `correo` | `laura.gomez@example.test` |

La cuenta usa un hash ficticio que no permite iniciar sesión. Esta
documentación no contiene contraseñas reales.

### Mascota

| Campo | Valor |
|---|---|
| `id` | 1 |
| `usuario_id` | 1 |
| `especie_id` | 1 (`Perro`) |
| `raza_id` | 1 (`Labrador Retriever`) |
| `nombre` | Max |
| `fecha_nacimiento` | `2022-03-15` |
| `peso_kg` | 24.50 |
| `sexo` | `macho` |
| `color` | Dorado |
| `microchip` | `PC-MICRO-0001` |

### Vacuna aplicada

| Campo | Valor |
|---|---|
| `id` | 1 |
| `mascota_id` | 1 |
| `vacuna_id` | 1 (`Caniguard Puppy`) |
| `veterinario_id` | 1 |
| `fecha_administracion` | `2026-01-10` |
| `fecha_proxima_dosis` | `2027-01-10` |
| `lote` | `LOTE-CAN-001` |
| `activo` | `TRUE` |

### Cita

| Campo | Valor |
|---|---|
| `id` | 1 |
| `mascota_id` | 1 |
| `veterinario_id` | 1 |
| `clinica_id` | 1 |
| `fecha_hora` | `2027-01-05 09:00:00` |
| `motivo` | Control general |
| `estado` | `programada` |
| `recordatorio_24h` | `TRUE` |
| `recordatorio_1h` | `TRUE` |

### Tratamiento

| Campo | Valor |
|---|---|
| `id` | 1 |
| `mascota_id` | 1 |
| `medicamento_id` | 1 (`Amoxicilina veterinaria`) |
| `veterinario_id` | 1 |
| `dosis_cantidad` | 1 |
| `dosis_unidad` | `tableta` |
| `frecuencia_horas` | 12 |
| `duracion_dias` | 7 |
| `fecha_inicio` | `2026-12-01` |
| `fecha_fin` | `2026-12-08` |
| `estado` | `completado` |

### Alerta

| Campo | Valor |
|---|---|
| `id` | 1 |
| `usuario_id` | 1 |
| `tipo` | `vacuna` |
| `vacuna_aplicada_id` | 1 |
| `fecha_programada` | `2027-01-09 09:00:00` |
| `estado` | `pendiente` |

El aviso de datos de demostración debe permanecer visible mientras se
muestran estos registros.

## 9. Criterios de aceptación

Antes de ejecutar cualquier prueba de esta sección, deben insertarse los
datos de Laura con el script `database/datos_demo_laura.sql`. Ese script
todavía no existe y debe crearse en una tarea posterior. Las pruebas no
deben ejecutarse antes de insertar esos datos.

### Verificación con `curl`

Reemplazar `<TOKEN>` por un token válido obtenido mediante el flujo de login.

#### Sin token

```powershell
curl.exe -i http://localhost:8080/api/dashboard/propietario
```

Debe responder `401`.

#### Token inválido

```powershell
curl.exe -i -H "Authorization: Bearer token-invalido" http://localhost:8080/api/dashboard/propietario
```

Debe responder `401`.

#### Usuario sin permiso

Usar un token válido de un usuario que no tenga `dashboard.ver_propio`,
por ejemplo el administrador:

```powershell
curl.exe -i -H "Authorization: Bearer <TOKEN_SIN_PERMISO>" http://localhost:8080/api/dashboard/propietario
```

Debe responder `403`.

#### Usuario con permiso

```powershell
curl.exe -i -H "Authorization: Bearer <TOKEN>" http://localhost:8080/api/dashboard/propietario
```

Debe responder `200` y contener los seis campos:

- `totalMascotas`
- `citasProximas7d`
- `vacunasPendientes30d`
- `vacunasVencidas`
- `tratamientosActivos`
- `alertasPendientes`

#### El frontend no elige el usuario

```powershell
curl.exe -i -H "Authorization: Bearer <TOKEN_LAURA>" "http://localhost:8080/api/dashboard/propietario?usuario_id=2"
```

El backend debe seguir devolviendo el dashboard de Laura y no el usuario 2.

### Verificación con SQL

Ejecutar:

```sql
SELECT
    total_mascotas,
    citas_proximas_7d,
    vacunas_pendientes_30d,
    vacunas_vencidas,
    tratamientos_activos,
    alertas_pendientes
FROM vista_dashboard_usuario
WHERE usuario_id = 1;
```

Para la fecha de referencia `2026-12-23`, la fila de Laura debe mostrar:

| KPI | Valor esperado |
|---|---:|
| `total_mascotas` | 1 |
| `citas_proximas_7d` | 0 |
| `vacunas_pendientes_30d` | 1 |
| `vacunas_vencidas` | 0 |
| `tratamientos_activos` | 0 |
| `alertas_pendientes` | 1 |

Los KPIs que usan `NOW()` o `CURDATE()` pueden cambiar si se ejecutan
en otra fecha.

También debe verificarse que el usuario 1 tiene exactamente:

- Una mascota: `Max`.
- Una vacuna aplicada: `LOTE-CAN-001`.
- Una cita: `Control general`.
- Un tratamiento: `Amoxicilina veterinaria`, estado `completado`.
- Una alerta pendiente de tipo `vacuna`.

## 10. Pendientes de confirmación

No quedan pendientes de confirmación para este módulo.

## 11. Fuera de alcance

- Gráficos.
- Dashboard de administrador.
- Dashboard de veterinario.
- Gestión de mascotas.
- `vista_dashboard_mascotas_especie`.
- `vista_dashboard_citas_proximas`.
- Creación de una página nueva.
- Cambios en `backend/`, `frontend/` y `database/`.
