# Módulo: Frontend de inicio de sesión

## 1. Objetivo

Ofrecer una pantalla de inicio de sesión en HTML, CSS y JavaScript que consuma la API de autenticación del backend, muestre el nombre y el rol del usuario y permita cerrar sesión.

## 2. Requisitos que cubre

- RF01: Inicio de sesión y cierre de sesión.
- RNF07: Mensajes de error claros, sin detalles técnicos.
- RNF08: Funciona en Chrome, Firefox y Edge, en computadores y móviles.
- RNF01: Interfaz clara e intuitiva, con diseño responsive.

## 3. Alcance

Incluye:
- Página de inicio de sesión.
- Página de panel después de iniciar sesión.
- Cabecera del panel (`cabecera-panel.html`) con nombre, rol y botón de cerrar sesión.
- Uso interno de los permisos devueltos por la sesión para decidir qué elementos se muestran.

No incluye en esta fase:
- Sidebar del panel.
- Pantallas de administrador, dueño y veterinario.
- Registro de usuarios.
- Recuperación de contraseña.
- Solicitud para ser veterinario.
- Asignación de roles.
- Dashboard con estadísticas.
- Módulos de mascotas, citas, vacunas, notas o notificaciones.

Las pantallas de administrador, dueño y veterinario se conservan en el repositorio, pero quedan ocultas con el atributo `hidden`. No se adaptan, conectan ni eliminan en esta fase. El panel actual solo usa la cabecera.

## 4. Ubicación de archivos

```
frontend/
├── index.html              → página de inicio de sesión
├── pages/
│   └── panel.html          → página después del login
├── components/
│   ├── formulario-login.html
│   └── cabecera-panel.html
├── css/
│   ├── base/               → variables y reset
│   └── layout/             → estructura general
├── components/             → un bloque BEM por archivo CSS (formulario-login.css, cabecera-panel.css)
└── js/
    ├── api/
    │   └── autenticacion.js     → solo fetch a /api/auth/*
    ├── services/
    │   └── sesion.js            → guardar y leer el token, verificar sesión
    ├── components/
    │   ├── formulario-login.js  → manipula el formulario de login
    │   └── cabecera-panel.js    → manipula la cabecera del panel
    └── utils/
        └── mensajes.js          → muestra mensajes de error o éxito
```

Reglas: cada archivo tiene una sola responsabilidad. `api/` no toca el DOM. `services/` no hace `fetch` directo. `components/` solo cambia su propio elemento. Las páginas solo orquestan.

## 5. Endpoints que consume

Base URL: `http://localhost:8080`

| Método | Ruta | Requiere token | Uso en el frontend |
|---|---|---|---|
| POST | `/api/auth/login` | No | Enviar correo y contraseña. Recibir token. |
| GET | `/api/auth/sesion` | Sí | Obtener usuario, rol y permisos al cargar el panel. |
| POST | `/api/auth/logout` | Sí | Cerrar la sesión y volver al login. |

No existe `POST /api/auth/registro` en esta fase. El frontend no diseña ni consume un endpoint de registro.

### Cuerpo de login
```json
{ "correo": "string", "password": "string" }
```

### Respuesta de login exitoso (actual)
```json
{ "token": "string" }
```

### Respuesta de sesión (actual)
```json
{
  "usuario": { "id": 1, "correo": "string", "nombreCompleto": "string" },
  "rol": "string",
  "permisos": ["string"]
}
```

### Errores
Todo error llega como `{ "error": "mensaje" }`.

## 6. Comportamiento

### Inicio de sesión
1. El usuario escribe correo electrónico y contraseña.
2. Si los campos están vacíos, se muestra un mensaje y no se envía la petición.
3. Se llama a `POST /api/auth/login`.
4. Si responde `200`, se guarda el token y se redirige a `pages/panel.html`.
5. Si responde `401`, se muestra "Correo o contraseña incorrectos" sin indicar cuál dato falló.
6. Si no hay conexión, se muestra "No hay conexión con el servidor".

El texto del campo es "Correo electrónico". No se ofrece selección de documento, selección de rol ni opción para registrarse.

### Almacenamiento del token
- Se guarda en `sessionStorage` (no en `localStorage`), para que se borre al cerrar la pestaña.
- `sessionStorage` se usa solo para el token de sesión.
- Los datos de demostración que antes se guardaban en `sessionStorage` se eliminan.
- "Recordarme" se elimina porque `sessionStorage` no conserva la sesión al cerrar la pestaña.
- Esta decisión se documenta aquí y se revisa en `docs/04-seguridad.md` antes de la sustentación.

### Panel
1. Al cargar, lee el token de `sessionStorage`.
2. Si no hay token, redirige a `index.html`.
3. Llama a `GET /api/auth/sesion` con cabecera `Authorization: Bearer <token>`.
4. Si responde `200`, muestra nombre y rol.
5. Si responde `401`, borra el token y redirige al login.

La lista de permisos se usa internamente para decidir qué elementos se muestran. No se presenta como lista visible.

El panel contiene solo la cabecera. El sidebar y los módulos de administrador, dueño y veterinario quedan ocultos con `hidden`; no se conectan a la API en esta fase.

### Cerrar sesión
1. Llama a `POST /api/auth/logout` con el token.
2. Borra el token de `sessionStorage` (haya o no respuesta exitosa).
3. Redirige a `index.html`.

## 7. Reglas de interfaz

- Usar BEM para todas las clases CSS (`formulario-login`, `formulario-login__campo`, `formulario-login--error`).
- Sin estilos en línea ni `!important`.
- Sin `console.log` en el código final.
- Sin datos fijos o inventados en el HTML del alcance actual.
- Los datos reales de nombre, rol y permisos vienen de `GET /api/auth/sesion`.
- Los elementos de registro se eliminan del HTML del alcance actual.
- Los elementos de recuperación de contraseña y solicitud de veterinario se eliminan del HTML del alcance actual.
- El formulario debe poder usarse solo con teclado (Tab y Enter).
- Los mensajes de error se anuncian con `role="alert"`.
- Diseño responsive: funciona desde 360 px de ancho.

## 8. Criterios de aceptación

1. Con credenciales válidas, el login redirige al panel y muestra el nombre y el rol.
2. Con credenciales incorrectas, aparece el mensaje genérico y no se redirige.
3. Con campos vacíos, no se envía ninguna petición.
4. En el panel, sin token, la página redirige al login.
5. Con token inválido o expirado, el panel redirige al login.
6. Cerrar sesión borra el token y vuelve al login.
7. Tras cerrar sesión, `GET /api/auth/sesion` con el mismo token responde `401` (verificable con la base).
8. Ningún mensaje de error revela si el correo existe.
9. El panel muestra solo la cabecera; el sidebar permanece oculto.
10. Los permisos se usan internamente y no se muestran como lista.
11. El login no concede el rol administrador.
12. No aparece el formulario de registro ni la opción "Recordarme".

## 9. Decisiones de seguridad

- La cuenta administradora inicial se crea una sola vez en la base de datos como cuenta semilla, fuera de la aplicación.
- Ni el login ni el registro conceden roles.
- Solo un administrador puede asignar roles mediante el módulo posterior de roles.
- Ningún endpoint de esta fase asigna roles.
- Los cambios de rol quedan registrados en `auditoria` con el tipo `cambio_rol`.
- El login devuelve solo el token. El panel obtiene nombre, rol y permisos mediante `GET /api/auth/sesion`.
- `sessionStorage` contiene únicamente el token de sesión; no contiene datos de demostración.

## 10. Configuración de desarrollo

- El frontend puede servirse con Live Server en `http://127.0.0.1:5500`; esta URL está permitida en CORS.

## 11. Fuera de alcance en esta fase

- Registro de usuarios.
- Recuperación de contraseña.
- Solicitud de veterinario.
- Asignación de roles.
- Módulos de mascotas.
- Módulos de citas.
- Módulos de vacunas.
- Módulos de notas.
- Módulos de notificaciones.
- Dashboard con estadísticas.

## 12. Pendientes posteriores

- Módulo de roles: `docs/modulos/roles.md`.
- Flujo de registro: `docs/modulos/registro.md`.
- Flujo de solicitud de veterinario.