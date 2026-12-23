# Veterinario: pacientes

## 1. Objetivo

Permitir que el veterinario consulte las mascotas de sus pacientes mediante
una vista distinta a la del dueño.

## 2. Requisitos que cubre

- RF16: acceso del veterinario a los pacientes asignados.
- RF04: consulta de historial médico y datos de pacientes, solo lectura.

## 3. Alcance

Incluye la lista de pacientes y la consulta de un paciente.

Fuera de alcance:

- Edición de mascotas.
- Gestión del dueño.
- Gestión del administrador.
- Edición de historial médico.

## 4. Regla de acceso

El veterinario solo puede ver mascotas con las que tiene una relación:

- Una cita registrada con el veterinario.
- Una vacuna aplicada por el veterinario.
- Un tratamiento registrado por el veterinario.

Una mascota sin relación responde `404`, igual que una mascota ajena para el
dueño. El mensaje no revela si la mascota existe.

El permiso de la lista es `mascotas.leer_todas`, leído de
`vista_permisos_rol`. No se reutiliza el permiso del dueño
`mascotas.gestionar_propias`.

## 5. Datos de prueba necesarios

Los valores propuestos son exactos y no deben insertarse hasta una tarea
posterior:

Antes de fijar `usuarios.id = 22` y `veterinarios.id = 21`, ejecutar esta
consulta para comprobar que ambos identificadores están libres:

```sql
SELECT 'usuarios' AS tabla, id
FROM usuarios
WHERE id = 22
UNION ALL
SELECT 'veterinarios' AS tabla, id
FROM veterinarios
WHERE id = 21;
```

La consulta debe devolver cero filas. Si devuelve alguna fila, elegir otros
identificadores antes de insertar los datos de prueba.

| Tabla | Valores |
|---|---|
| `usuarios` | `id = 22`, `rol_id = 2`, `nombre_completo = 'Veterinario Demo'`, `correo = 'vet.demo@example.test'`, `password_hash = <HASH_BCRYPT_DEMO_VET>` |
| `veterinarios` | `id = 21`, `usuario_id = 22`, `es_independiente = TRUE`, `clinica_id = NULL` |
| `mascotas` (Laura) | `id = 1`, `usuario_id = 1`, `nombre = 'Max'` |
| `mascotas` (sin relación) | `id = 2`, `usuario_id = 2`, `nombre = 'Luna'` |
| `citas` | `id = 101`, `mascota_id = 1`, `veterinario_id = 21`, `fecha_hora = '2027-01-15 10:00:00'`, `estado = 'programada'` |

`password_hash` debe ser un hash BCrypt real generado desde
`<CONTRASEÑA_DEMO_VET>`. No se debe usar `DEMO_HASH` ni escribir la contraseña
real en el documento.

## 6. Cómo se obtiene el token del veterinario

El token se obtiene con `POST /api/auth/login`:

```json
{
  "correo": "vet.demo@example.test",
  "password": "<CONTRASEÑA_DEMO_VET>"
}
```

La respuesta contiene `{"token":"..."}`. El valor devuelto se usa como
`<TOKEN_VETERINARIO>` en las pruebas.

## 7. Verificación de la regla con SQL

Antes de confiar en la API, ejecutar estas consultas con el veterinario
`veterinario_id = 21`.

### Mascota con relación

```sql
SELECT COUNT(*) AS total
FROM mascotas m
WHERE m.id = 1
  AND m.deleted_at IS NULL
  AND (
    EXISTS (
      SELECT 1 FROM citas c
      WHERE c.mascota_id = m.id AND c.veterinario_id = 21
    )
    OR EXISTS (
      SELECT 1 FROM vacunas_aplicadas va
      WHERE va.mascota_id = m.id AND va.veterinario_id = 21
    )
    OR EXISTS (
      SELECT 1 FROM tratamientos t
      WHERE t.mascota_id = m.id AND t.veterinario_id = 21
    )
  );
```

Debe devolver `1`; la mascota aparece en la lista.

### Mascota sin relación

```sql
SELECT COUNT(*) AS total
FROM mascotas m
WHERE m.id = 2
  AND m.deleted_at IS NULL
  AND (
    EXISTS (
      SELECT 1 FROM citas c
      WHERE c.mascota_id = m.id AND c.veterinario_id = 21
    )
    OR EXISTS (
      SELECT 1 FROM vacunas_aplicadas va
      WHERE va.mascota_id = m.id AND va.veterinario_id = 21
    )
    OR EXISTS (
      SELECT 1 FROM tratamientos t
      WHERE t.mascota_id = m.id AND t.veterinario_id = 21
    )
  );
```

Debe devolver `0`; la API responde `404` para esta mascota.

## 8. Pendientes de confirmación

- No hay pendientes de confirmación.
