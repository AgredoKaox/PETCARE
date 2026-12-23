# Módulo de autenticación

## 1. Objetivo

Definir el comportamiento esperado del módulo de autenticación del backend de PetCare.

El módulo debe:

- Autenticar usuarios por correo y contraseña.
- Verificar contraseñas con BCrypt.
- Emitir tokens opacos propios mediante `Authorization: Bearer <token>`.
- Guardar únicamente el hash SHA-256 del token en la tabla `sesiones`.
- Mantener las sesiones sin estado de Spring, sin crear cookies `JSESSIONID`.
- Cargar el rol y los permisos efectivos desde `roles` y `vista_permisos_rol`.
- Registrar los eventos de acceso y seguridad en `auditoria`.
- Aplicar bloqueo temporal por intentos fallidos desde el backend.

Este documento describe el contrato esperado. No implementa el módulo ni modifica el backend.

## 2. Requisitos que cubre

El archivo `docs/requisitos.md` solicitado y el PDF de requisitos no existen en el repositorio actual. Por ello, los requisitos siguientes se toman del contexto de esta tarea y quedan pendientes de validación contra el documento oficial.

| Requisito | Aplicación al módulo | Estado |
|---|---|---|
| RF01: Registro y autenticación de usuarios | Cubre la parte de autenticación. El registro no forma parte de este documento. | Aplicable; pendiente de verificación documental |
| RF12: Cambio de correo y contraseña | Cubre únicamente las dependencias de autenticación. Los endpoints de cambio no forman parte de este documento. | Aplicable; pendiente de verificación documental |
| RNF03: Seguridad de acceso y protección de datos | Contraseñas BCrypt, tokens opacos, hash SHA-256 y ausencia de datos sensibles en respuestas y logs. | Aplicable; pendiente de verificación documental |
| RNF10: Auditoría y trazabilidad | Eventos de login, login fallido, logout y cierre por inactividad. | Aplicable; pendiente de verificación documental |
| RNF07: Manejo de errores sin detalles técnicos | Respuestas genéricas que no revelan detalles técnicos ni si un correo existe. | Aplicable; pendiente de verificación documental |

## 3. Tablas que usa

Las tablas siguientes son las únicas fuentes de datos consideradas por este módulo.

### `usuarios`

| Columna | Uso en autenticación |
|---|---|
| `id` | Identifica al usuario y se guarda como `usuario_id` en sesiones y auditoría. |
| `correo` | Se usa para localizar al usuario durante el login. |
| `password_hash` | Contiene el hash BCrypt utilizado para verificar la contraseña. |
| `intentos_fallidos` | Cuenta los intentos fallidos consecutivos. |
| `bloqueado_hasta` | Indica hasta cuándo el usuario permanece bloqueado. |
| `ultimo_acceso` | Conserva la última fecha de acceso del usuario. |
| `correo_verificado` | Estado de verificación del correo. |
| `deleted_at` | Si no es `NULL`, el usuario no puede iniciar sesión. |
| `rol_id` | Relaciona al usuario con su rol. |

### `sesiones`

| Columna | Uso en autenticación |
|---|---|
| `id` | Identifica la sesión. |
| `usuario_id` | Relaciona la sesión con el usuario autenticado. |
| `token_hash` | Guarda solo el hash SHA-256 del token enviado por el cliente. |
| `creada_en` | Fecha de creación de la sesión. |
| `ultima_actividad` | Se usa para detectar cierre por inactividad. |
| `expira_en` | Define cuándo el token deja de ser válido. |
| `cerrada_en` | Indica que la sesión ya fue cerrada. |
| `motivo_cierre` | Describe el motivo; el logout usa `logout`. |
| `ip` | Registra la dirección IP asociada a la sesión. |
| `dispositivo` | Registra el dispositivo asociado a la sesión. |

La IP se obtiene de `request.getRemoteAddr()`. No se debe confiar en
`X-Forwarded-For` sin configurar previamente un proxy de confianza. El
`User-Agent` se guarda recortado a 150 caracteres y puede quedar en `NULL`
si la cabecera no llega. Ambos datos son opcionales y no deben impedir el
login.

### `codigos_verificacion`

| Columna | Uso en autenticación |
|---|---|
| `id` | Identifica el código de verificación. |
| `usuario_id` | Relaciona el código con el usuario. |
| `proposito` | Indica el flujo al que pertenece el código. |
| `codigo_hash` | Guarda siempre un hash del código, nunca el código en claro. |
| `intentos` | Cuenta los intentos de verificación. |
| `expira_en` | Define cuándo vence el código. |
| `usado_en` | Indica cuándo se consumió el código. |

Esta tabla se reserva para la fase posterior de recuperación y verificación por código. Los endpoints actuales no la usan.

### `auditoria`

| Columna | Uso en autenticación |
|---|---|
| `id` | Identifica el evento de auditoría. |
| `usuario_id` | Identifica al usuario relacionado, cuando sea posible. |
| `accion` | Contiene acciones como `login`, `login_fallido`, `logout` y `cierre_inactividad`. |
| `tabla_afectada` | Indica la tabla relacionada con el evento. |
| `registro_id` | Identifica el registro relacionado, cuando aplique. |
| `fecha` | Fecha y hora del evento. |

### `roles` y `vista_permisos_rol`

- `roles` es de solo lectura. Se usa para obtener el rol del usuario autenticado.
- `vista_permisos_rol` es de solo lectura. Se usa para cargar los permisos efectivos del rol al iniciar sesión.

No se deben modificar ni insertar datos en estas estructuras desde el módulo de autenticación.

## 4. Endpoints

Todos los endpoints se sirven bajo `/api/auth`. Las solicitudes protegidas usan la cabecera `Authorization: Bearer <token>`.

### 4.1 `POST /api/auth/login`

| Aspecto | Definición |
|---|---|
| Acceso | Público |
| Permiso | Ninguno |
| Cuerpo de entrada | Correo y contraseña |
| Respuesta exitosa | HTTP 200. Devuelve el token opaco una sola vez. |
| Errores | HTTP 401 para credenciales inválidas o bloqueo temporal; HTTP 500 con mensaje genérico para error interno |

#### Flujo esperado

1. Buscar el usuario por correo.
2. Si el usuario existe y `deleted_at` no es `NULL`, responder con el mismo error genérico de credenciales.
3. Si `bloqueado_hasta` es mayor que la hora actual, responder con el mismo error genérico sin comparar la contraseña.
4. Comparar la contraseña recibida con `password_hash` mediante BCrypt.
5. Si la contraseña es incorrecta:
   - Incrementar `intentos_fallidos`.
   - Registrar `login_fallido` en `auditoria`.
   - Al llegar al quinto intento consecutivo, fijar `bloqueado_hasta` y registrar también el bloqueo temporal.
   - Responder con el error genérico.
6. Si la contraseña es correcta:
   - Reiniciar `intentos_fallidos` a 0.
   - Dejar `bloqueado_hasta` en `NULL`.
   - Crear una fila en `sesiones`.
   - Guardar en `token_hash` solo el hash SHA-256 del token.
   - Registrar `login` en `auditoria`.
   - Devolver el token en claro una sola vez.

Si el correo no existe, el backend debe responder con el mismo error genérico y registrar `login_fallido` sin revelar el correo. Cuando no sea posible asociar el evento a un usuario, `usuario_id` puede quedar en `NULL`.

### 4.2 `POST /api/auth/logout`

| Aspecto | Definición |
|---|---|
| Acceso | Requiere token |
| Permiso | Ninguno específico; el token debe ser válido |
| Cuerpo de entrada | Ninguno |
| Respuesta exitosa | HTTP 200 con confirmación de cierre |
| Errores | HTTP 401 para token inválido, vencido o cerrado; HTTP 500 con mensaje genérico |

#### Efectos sobre la base de datos

- Actualizar la sesión actual:
  - `cerrada_en` con la hora actual.
  - `motivo_cierre` con `logout`.
- Registrar `logout` en `auditoria`.

El token utilizado no debe volver a aceptarse después del logout.

### 4.3 `GET /api/auth/sesion`

| Aspecto | Definición |
|---|---|
| Acceso | Requiere token |
| Permiso | Ninguno específico; el token debe ser válido |
| Cuerpo de entrada | Ninguno |
| Respuesta exitosa | HTTP 200 con usuario, rol y permisos de la sesión actual |
| Errores | HTTP 401 para token inválido, vencido o cerrado; HTTP 500 con mensaje genérico |

#### Efectos sobre la base de datos

- Leer la sesión, el usuario y el rol asociados.
- Leer los permisos efectivos desde `vista_permisos_rol`.
- No modificar datos en esta operación.

La respuesta permite que el frontend determine qué información y acciones mostrar.

## 5. Reglas de negocio

Estas reglas pertenecen al backend. La base de datos no debe implementar el bloqueo ni la comparación de contraseñas.

| Regla | Responsabilidad del backend |
|---|---|
| Bloqueo temporal | Después de 5 intentos fallidos consecutivos, fijar `bloqueado_hasta` en la hora actual más 15 minutos. |
| Reinicio tras login exitoso | Dejar `intentos_fallidos` en 0 y `bloqueado_hasta` en `NULL`. |
| Bloqueo vigente | Si `bloqueado_hasta` es mayor que la hora actual, responder con error sin comparar la contraseña. |
| Usuario eliminado | Si `deleted_at` no es `NULL`, el usuario no puede iniciar sesión. |
| Sesión vencida o cerrada | Una sesión con `expira_en` vencida o `cerrada_en` distinto de `NULL` recibe HTTP 401. |
| Cierre por inactividad | Si `ultima_actividad` supera 30 minutos de inactividad configurable, cerrar la sesión y registrar `cierre_inactividad` en `auditoria`. |
| Contraseñas | Comparar con BCrypt; nunca guardar ni registrar contraseñas en claro. |
| Tokens | Generar token opaco con una expiración de 8 horas, guardar solo su hash SHA-256 y devolver el token una sola vez. |
| Permisos | Cargar permisos desde `vista_permisos_rol` según el rol de la sesión. |

El cierre por inactividad se describe aquí, pero no se implementa en esta tarea.

### 5.1 Transacciones de intentos fallidos

La excepción `NoAutenticadoException` revierte la transacción principal de
`IniciarSesionService`. Por ello, el registro de un intento fallido no se
realiza en esa transacción.

`RegistrarIntentoFallidoService` es un bean separado y ejecuta su método con
`@Transactional(propagation = Propagation.REQUIRES_NEW)`. Dentro de esa
transacción nueva:

- carga el usuario por `id` mediante `UsuarioRepository`;
- incrementa `intentos_fallidos`;
- al quinto intento, fija `bloqueado_hasta` en la hora actual más 15 minutos;
- llama explícitamente a `usuarioRepository.save(usuario)`;
- registra `login_fallido` y, en el quinto intento, `bloqueo_temporal`.

`IniciarSesionService` llama al nuevo servicio cuando la contraseña es
incorrecta y luego lanza `NoAutenticadoException`. No se usa `noRollbackFor`.

## 6. Mensajes de error

Los mensajes deben ser genéricos y no revelar detalles técnicos ni si el correo existe.

| Situación | Mensaje recomendado |
|---|---|
| Correo inexistente, contraseña incorrecta o usuario bloqueado | `Correo o contraseña incorrectos` |
| Token inválido, vencido o cerrado | `No autenticado` |
| Error interno | `Error interno del servidor.` |
| Error de negocio aprobado por el backend | Mensaje de negocio aprobado, sin detalles técnicos |

No se deben devolver:

- El hash de contraseña.
- El token almacenado.
- El hash del token.
- SQL, SQLState, nombres de tablas o trazas.
- Información que permita distinguir si el correo existe.

## 7. Criterios de aceptación

- [ ] Un login correcto devuelve un token opaco una sola vez.
- [ ] El token no se guarda en claro; `sesiones.token_hash` contiene su hash SHA-256.
- [ ] Un login correcto crea una fila en `sesiones`.
- [ ] Un login correcto reinicia `intentos_fallidos` a 0 y deja `bloqueado_hasta` en `NULL`.
- [ ] Cinco intentos fallidos seguidos dejan `bloqueado_hasta` en el futuro.
- [ ] Un login durante el bloqueo responde error sin comparar la contraseña.
- [ ] Una contraseña incorrecta registra `login_fallido` en `auditoria`.
- [ ] Un login correcto registra `login` en `auditoria`.
- [ ] Un usuario con `deleted_at` distinto de `NULL` no puede iniciar sesión.
- [ ] Logout actualiza `cerrada_en` y deja `motivo_cierre = 'logout'`.
- [ ] Logout registra `logout` en `auditoria`.
- [ ] Una petición con token inválido, vencido o cerrado responde HTTP 401.
- [ ] `GET /api/auth/sesion` devuelve usuario, rol y permisos de la sesión actual.
- [ ] Los permisos provienen de `vista_permisos_rol`.
- [ ] Ninguna respuesta de error revela si el correo existe.
- [ ] Ninguna respuesta de error revela detalles técnicos.
- [ ] El backend no crea cookies `JSESSIONID`.
- [ ] Las contraseñas se verifican con BCrypt y nunca se registran en claro.

## 8. Pendientes de confirmación

- Confirmar la estructura exacta de las respuestas JSON de login, logout y sesión. El documento actual no contiene una sección de respuestas ni un ejemplo JSON.
- Confirmar el documento oficial de requisitos. `docs/requisitos.md` no existe en el repositorio actual y tampoco se encontró un PDF.

## 9. Fase posterior

Los siguientes endpoints se documentan solo como alcance futuro:

- `POST /api/auth/recuperar`
- `POST /api/auth/verificar-codigo`

Esta fase deberá usar `codigos_verificacion` y guardar `codigo_hash`, nunca el código en claro. Su implementación, formato de entrada, respuestas y reglas de expiración no se definen en esta tarea.
