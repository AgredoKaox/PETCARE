# Módulo: Mascotas del propietario

## 1. Objetivo

Definir el contrato del módulo de mascotas para el propietario con rol
`Usuario`.

El propietario podrá:

- Listar sus mascotas activas.
- Consultar una mascota propia.
- Crear una mascota.
- Editar una mascota propia.
- Eliminar lógicamente una mascota propia.
- Consultar los catálogos de especies y razas.

Todas las operaciones se realizan para el usuario autenticado. El
`usuario_id` sale del token, nunca de la petición.

## 2. Requisitos que cubre

| Requisito | Aplicación al módulo |
|---|---|
| RF03: Gestión de mascotas | Registro, consulta, edición y eliminación lógica de mascotas propias. |
| RF17: Catálogos de especies y razas | Consulta de especies y razas para seleccionar datos válidos. |
| RNF07: Manejo de errores sin detalles técnicos | Respuestas genéricas, sin SQL, trazas ni datos técnicos. |
| RNF10: Auditoría y trazabilidad | Los cambios de mascota se registran en `historial_cambios` mediante el trigger existente. |

La verificación se realizó en `docs/requisitos.pdf`:

- **RF03 – Gestión de Mascotas:** el PDF exige registrar, editar, consultar y
  eliminar lógicamente mascotas, con propietario, máximo 50 mascotas,
  fotografía como URL o ruta e historial de cambios. Este módulo cubre esas
  operaciones para el propietario.
- **RF17 – Gestión de Especies y Razas:** el PDF exige catálogos de especies
  y razas asociados, con la raza vinculada a una especie. Este módulo cumple
  la parte de consulta y selección requerida por el propietario: devuelve
  especies con sus razas anidadas y valida la coherencia al crear o editar.
  La administración del catálogo por el administrador queda fuera de alcance.

## 3. Alcance

### Incluye

- Solo el propietario con rol `Usuario`.
- Operaciones propias: listar, consultar, crear, editar y eliminar.
- Foto de perfil mediante `mascotas.foto_perfil_url`.
- Catálogos de especies y razas en solo lectura.
- Validaciones de negocio en el backend.
- Validaciones adicionales de la base mediante triggers y restricciones.
- Historial de cambios mediante `trg_mascotas_hau`.

### Fuera de alcance

- Galería `mascota_fotos`.
- Lectura de mascotas por veterinario.
- Dashboard de administrador.
- Administración de catálogos.
- Frontend de mascotas.
- Endpoints de administración de mascotas.

El veterinario tendrá otro módulo posterior, con su propio endpoint,
permiso `mascotas.leer_todas` y consulta filtrada por pacientes.

## 4. Tablas que usa

### `mascotas`

| Columna | Uso |
|---|---|
| `id` | Identifica la mascota. |
| `usuario_id` | Identifica al propietario. Siempre sale del token. |
| `especie_id` | Identifica la especie obligatoria. |
| `raza_id` | Identifica la raza opcional. |
| `nombre` | Nombre de la mascota. |
| `fecha_nacimiento` | Fecha de nacimiento opcional. |
| `peso_kg` | Peso opcional. |
| `sexo` | `macho`, `hembra` o `desconocido`. |
| `color` | Color opcional. |
| `microchip` | Microchip opcional y único. |
| `foto_perfil_url` | URL o ruta de la foto de perfil. |
| `created_at` | Fecha de creación. |
| `updated_at` | Fecha de última actualización. |
| `deleted_at` | Marca la eliminación lógica. |

### `especies`

| Columna | Uso |
|---|---|
| `id` | Identificador del catálogo. |
| `nombre` | Nombre visible de la especie. |

### `razas`

| Columna | Uso |
|---|---|
| `id` | Identificador de la raza. |
| `especie_id` | Relaciona la raza con su especie. |
| `nombre` | Nombre visible de la raza. |

Las tablas `especies` y `razas` se usan solo para lectura. No se deben
crear, editar ni eliminar registros desde este módulo.

`mascota_fotos` no se usa en esta fase.

## 5. Permiso y propiedad

Todas las operaciones del propietario requieren:

```java
@PreAuthorize("hasAuthority('PERM_mascotas.gestionar_propias')")
```

El permiso se lee de `vista_permisos_rol`.

El `usuario_id` se obtiene del principal autenticado, que se construye
desde el token Bearer. No se acepta `usuario_id` desde el cuerpo, URL,
cabeceras ni parámetros de consulta.

Un usuario solo puede consultar, editar o eliminar mascotas cuyo
`usuario_id` coincida con el usuario del token. Si la mascota no pertenece
al usuario, el backend responde `404` con el mismo mensaje que si no
existiera. No responde `403`, porque no debe revelar que la mascota existe.

## 6. Endpoints

Los endpoints protegidos usan la cabecera:

```text
Authorization: Bearer <token>
```

### 6.1 Listar mascotas propias

| Aspecto | Definición |
|---|---|
| Método | `GET` |
| Ruta | `/api/mascotas` |
| Permiso | `mascotas.gestionar_propias` |
| Entrada | Ningún cuerpo. Parámetros de consulta futuros no están definidos. |
| Respuesta exitosa | HTTP 200 con un arreglo de mascotas activas |
| Errores | 401 sin token; 403 sin permiso; 500 error interno |

Solo devuelve mascotas con `deleted_at IS NULL` y
`usuario_id` igual al usuario del token.

### 6.2 Consultar una mascota propia

| Aspecto | Definición |
|---|---|
| Método | `GET` |
| Ruta | `/api/mascotas/{id}` |
| Permiso | `mascotas.gestionar_propias` |
| Entrada | `id` de la mascota en la ruta |
| Respuesta exitosa | HTTP 200 con la mascota |
| Errores | 401 sin token; 403 sin permiso; 404 si no existe o no es propia; 500 error interno |

No devuelve mascotas eliminadas lógicamente.

### 6.3 Crear mascota

| Aspecto | Definición |
|---|---|
| Método | `POST` |
| Ruta | `/api/mascotas` |
| Permiso | `mascotas.gestionar_propias` |
| Entrada | Datos de la mascota sin `usuario_id` |
| Respuesta exitosa | HTTP 201 con la mascota creada |
| Errores | 401 sin token; 403 sin permiso; 422 regla de negocio; 409 duplicado; 500 error interno |

El backend:

- Obtiene `usuario_id` del token.
- Valida las reglas de negocio.
- Inserta la mascota.
- Fija `@usuario_actual` antes de la operación.

### 6.4 Editar mascota

| Aspecto | Definición |
|---|---|
| Método | `PUT` |
| Ruta | `/api/mascotas/{id}` |
| Permiso | `mascotas.gestionar_propias` |
| Entrada | Datos completos de la mascota sin `usuario_id` |
| Respuesta exitosa | HTTP 200 con la mascota actualizada |
| Errores | 401 sin token; 403 sin permiso; 404 si no existe o no es propia; 422 regla de negocio; 409 duplicado; 500 error interno |

El backend:

- Verifica propiedad antes de actualizar.
- Valida las reglas de negocio.
- Actualiza la mascota.
- Fija `@usuario_actual` antes de la operación.
- El trigger `trg_mascotas_hau` registra el cambio en
  `historial_cambios`.

### 6.5 Eliminar lógicamente

| Aspecto | Definición |
|---|---|
| Método | `DELETE` |
| Ruta | `/api/mascotas/{id}` |
| Permiso | `mascotas.gestionar_propias` |
| Entrada | `id` de la mascota en la ruta |
| Respuesta exitosa | HTTP 204 sin cuerpo |
| Errores | 401 sin token; 403 sin permiso; 404 si no existe o no es propia; 500 error interno |

El backend:

- Verifica propiedad.
- Actualiza `mascotas.deleted_at` con la hora actual.
- No elimina la fila físicamente.
- Fija `@usuario_actual` antes de la operación.
- El trigger `trg_mascotas_hau` registra el cambio.

### 6.6 Listar especies

| Aspecto | Definición |
|---|---|
| Método | `GET` |
| Ruta | `/api/catalogos/especies` |
| Permiso | `mascotas.gestionar_propias` |
| Entrada | Ningún cuerpo |
| Respuesta exitosa | HTTP 200 con especies y sus razas anidadas |
| Errores | 401 sin token; 403 sin permiso; 500 error interno |

## 7. Cuerpo de entrada y respuesta

### Datos de mascota

El JSON usa camelCase:

```json
{
  "nombre": "string",
  "especieId": 1,
  "razaId": 1,
  "fechaNacimiento": "YYYY-MM-DD",
  "pesoKg": 24.5,
  "sexo": "macho",
  "color": "string",
  "microchip": "string",
  "fotoPerfilUrl": "string"
}
```

Los campos `razaId`, `fechaNacimiento`, `pesoKg`, `color`, `microchip` y
`fotoPerfilUrl` pueden ser `null`.

La respuesta de una mascota usa claves camelCase. `especie` y `raza` son
textos descriptivos; `especieId` y `razaId` conservan los identificadores:

```json
{
  "id": 1,
  "nombre": "string",
  "especieId": 1,
  "razaId": 1,
  "especie": "Perro",
  "raza": "Labrador",
  "fechaNacimiento": "YYYY-MM-DD",
  "pesoKg": 24.5,
  "sexo": "macho",
  "color": "string",
  "microchip": "string",
  "fotoPerfilUrl": "string"
}
```

La respuesta de listar es un arreglo de objetos con esta forma. Crear
responde HTTP 201 y editar responde HTTP 200.

### Catálogo de especies con razas anidadas

`GET /api/catalogos/especies` devuelve:

```json
[
  {
    "id": 1,
    "nombre": "Perro",
    "razas": [
      { "id": 1, "nombre": "Labrador" },
      { "id": 2, "nombre": "Criollo" }
    ]
  }
]
```

## 8. Reglas de negocio

| Regla | Origen | Comportamiento |
|---|---|---|
| Máximo 50 mascotas activas por usuario | Backend y trigger `trg_mascotas_bi` | No permite crear una mascota activa cuando ya existen 50. |
| Fecha de nacimiento no futura | Backend y trigger `trg_mascotas_bi` | Rechaza una fecha posterior a la actual. |
| Especie obligatoria | Backend y FK de `mascotas.especie_id` | Rechaza una solicitud sin especie válida. |
| Raza opcional | Backend | Permite `razaId` nulo. |
| Raza perteneciente a la especie | Backend y FK compuesta `raza_id, especie_id` | Rechaza una raza que no pertenece a la especie indicada. |
| Sexo permitido | Backend y CHECK de la base | Solo acepta `macho`, `hembra` o `desconocido`. |
| Peso positivo | Backend y CHECK de la base | Si se informa, debe ser mayor que cero. |
| Microchip único | Backend y UNIQUE de la base | Si se informa, no puede repetirse. |
| Eliminación lógica | Backend | Actualiza `deleted_at`; nunca ejecuta `DELETE`. |
| Propiedad | Backend | Solo permite operar sobre mascotas del usuario del token. |

Las validaciones del backend deben ejecutarse antes de escribir. Los
triggers y restricciones son una segunda capa de seguridad.

## 9. Historial de cambios

El trigger `trg_mascotas_hau` registra cambios de mascota en
`historial_cambios` después de una actualización.

Antes de cada operación de crear, editar o eliminar, el backend debe fijar
la variable de sesión:

```sql
SET @usuario_actual = <usuario_id_del_token>;
```

La variable debe fijarse en la misma conexión y transacción que la operación.
El usuario nunca se toma de la petición.

`trg_mascotas_hau` registra:

- `tabla_afectada = 'mascotas'`
- `registro_id` con el ID de la mascota
- `accion = 'update'`
- `usuario_id = @usuario_actual`
- Valores anteriores y nuevos en JSON

El trigger actual no registra inserciones. Por ello, una creación no genera
fila de historial mediante `trg_mascotas_hau`; la edición y la eliminación
lógica sí generan una actualización.

La fecha de alta se conserva en `mascotas.created_at`; esa columna se llena
por la base al crear la mascota. El alta no genera una fila en
`historial_cambios`.

## 10. Respuestas y errores

Todas las respuestas de error usan:

```json
{"error":"mensaje"}
```

### Mensajes de error

| Caso | Código | Mensaje |
|---|---:|---|
| Mascota no existe o es ajena | 404 | `Mascota no encontrada` |
| Especie no informada | 422 | `La especie es obligatoria` |
| Raza no pertenece a la especie | 422 | `La raza no corresponde a la especie seleccionada` |
| Sexo inválido | 422 | `El sexo debe ser macho, hembra o desconocido` |
| Peso no positivo | 422 | `El peso debe ser mayor que cero` |
| Microchip duplicado | 409 | `Ya existe una mascota con ese microchip` |
| Límite de 50 mascotas | 422 | `Máximo 50 mascotas por usuario` |
| Sin token o token inválido | 401 | `No autenticado` |
| Sin permiso | 403 | `No tienes permiso para esta acción` |
| Fecha futura | 422 | `La fecha de nacimiento no puede ser futura` |
| Error interno | 500 | `Error interno del servidor` |

El detalle técnico solo se registra en el log. Nunca se devuelve al cliente.

## 11. Criterios de aceptación

### Verificación con `curl`

Para obtener el token, iniciar sesión con la cuenta de demostración
`laura.gomez@example.test` y la contraseña de demostración `Demo2026`:

```bash
curl -i -H "Content-Type: application/json" \
  -d '{"correo":"laura.gomez@example.test","password":"Demo2026"}' \
  http://localhost:8080/api/auth/login
```

La respuesta contiene `{"token":"..."}`. Reemplazar `<TOKEN>` por el valor
del token devuelto. No escribir el token real en el documento.

#### Sin token

```bash
curl -i http://localhost:8080/api/mascotas
```

Debe responder `401`.

Estado: `Pendiente`

#### Sin permiso

```bash
curl -i -H "Authorization: Bearer <TOKEN_SIN_PERMISO>" http://localhost:8080/api/mascotas
```

Debe responder `403`.

Estado: `Pendiente`

Nota: para verificar este criterio, retirar temporalmente el permiso
`mascotas.gestionar_propias` del rol Usuario, obtener un token nuevo para
ese rol, ejecutar la petición anterior y restaurar el permiso. Este
procedimiento no se ejecuta en esta tarea.

#### Listar mascotas propias

```bash
curl -i -H "Authorization: Bearer <TOKEN>" http://localhost:8080/api/mascotas
```

Debe responder `200` y solo incluir mascotas activas del usuario del token.

Estado: `Verificado con curl y SQL (contra la base real)`

#### Consultar mascota ajena

```bash
curl -i -H "Authorization: Bearer <TOKEN_DUENO_A>" http://localhost:8080/api/mascotas/<ID_DUENO_B>
```

Debe responder `404`, sin revelar que la mascota existe.

Estado: `Verificado con curl y SQL (contra la base real)`

#### Crear mascota

```bash
curl -i -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -d "{\"nombre\":\"Mascota\",\"especieId\":1,\"sexo\":\"desconocido\"}" http://localhost:8080/api/mascotas
```

Debe responder `201` y usar claves camelCase.

Estado: `Verificado con curl y SQL (contra la base real)`

#### Consultar catálogo

```bash
curl -i -H "Authorization: Bearer <TOKEN>" http://localhost:8080/api/catalogos/especies
```

Debe responder `200` con especies y sus razas anidadas.

Estado: `Verificado con curl y SQL (contra la base real)`

#### Editar mascota

```bash
curl -i -X PUT -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -d "{\"nombre\":\"Mascota editada\",\"especieId\":1,\"sexo\":\"desconocido\"}" http://localhost:8080/api/mascotas/<ID>
```

Debe responder `200`.

Estado: `Verificado con curl y SQL (contra la base real)`

#### Eliminar lógicamente

```bash
curl -i -X DELETE -H "Authorization: Bearer <TOKEN>" http://localhost:8080/api/mascotas/<ID>
```

Debe responder `204`.

Estado: `Verificado con curl y SQL (contra la base real)`

### Verificación con SQL

```sql
SELECT id, usuario_id, deleted_at
FROM mascotas
WHERE id = <ID>;
```

Después de eliminar:

- La fila debe seguir existiendo.
- `deleted_at` debe ser distinto de `NULL`.

```sql
SELECT COUNT(*)
FROM mascotas
WHERE usuario_id = <USUARIO_ID>
  AND deleted_at IS NULL;
```

Debe devolver como máximo 50.

Estado: `Cubierto por pruebas automáticas`

```sql
SELECT usuario_id, accion, valores_anteriores, valores_nuevos
FROM historial_cambios
WHERE tabla_afectada = 'mascotas'
  AND registro_id = <ID>
ORDER BY created_at DESC;
```

Después de editar o eliminar, debe existir una fila `update` con
`usuario_id` igual al usuario del token.

Estado: `Verificado con curl y SQL (contra la base real)`

### Criterios cubiertos por pruebas automáticas

#### Especie obligatoria

Estado: `Cubierto por pruebas automáticas`

#### Raza incompatible

Estado: `Cubierto por pruebas automáticas`

#### Sexo inválido

Estado: `Cubierto por pruebas automáticas`

#### Peso no positivo

Estado: `Cubierto por pruebas automáticas`

#### Microchip duplicado

Estado: `Cubierto por pruebas automáticas`

#### Límite de 50 mascotas

Estado: `Cubierto por pruebas automáticas`

#### Preservación del microchip en edición

Estado: `Cubierto por pruebas automáticas`

La prueba de integración con la base real
(`EditarMascotaServiceIntegrationTest`) verifica que
`historial_cambios.usuario_id` coincide con el usuario del token tras una
edición.

## 12. Pruebas previstas

Las pruebas no usan la base real.

### Servicios

- Listar solo mascotas activas del usuario.
- Consultar una mascota propia.
- Responder 404 para una mascota ajena.
- Crear con `usuario_id` del token.
- Rechazar más de 50 mascotas activas.
- Rechazar fecha futura.
- Rechazar sexo inválido.
- Rechazar peso no positivo.
- Rechazar raza incompatible.
- Rechazar microchip duplicado.
- Editar una mascota propia.
- Eliminar lógicamente una mascota propia.
- Fijar `@usuario_actual` antes de editar y eliminar.

### Controladores

- Un caso por endpoint:
  - listar;
  - consultar;
  - crear;
  - editar;
  - eliminar;
  - listar especies con razas anidadas.
- Verificar 401 sin token.
- Verificar 403 sin permiso.
- Verificar 404 para mascota ajena.
- Verificar JSON camelCase.
- Verificar formato de error `{"error":"mensaje"}`.

## 13. Pendientes de confirmación

- El permiso del catálogo `mascotas.gestionar_propias` es provisional.
  Debe revisarse posteriormente antes de aprobar el contrato definitivo.

## 14. Fuera de alcance

- Galería `mascota_fotos`.
- Lectura de mascotas por veterinario.
- Administración de catálogos.
- Dashboard de administrador.
- Frontend de mascotas.
- Gestión de usuarios, roles o permisos.
