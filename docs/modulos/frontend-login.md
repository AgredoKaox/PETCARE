# Módulo: Frontend de inicio de sesión

## 1. Objetivo

Ofrecer una pantalla de inicio de sesión en HTML, CSS y JavaScript que consuma la API de autenticación del backend, muestre el rol del usuario y permita cerrar sesión.

## 2. Requisitos que cubre

- RF01: Inicio de sesión y cierre de sesión.
- RNF07: Mensajes de error claros, sin detalles técnicos.
- RNF08: Funciona en Chrome, Firefox y Edge, en computadores y móviles.
- RNF01: Interfaz clara e intuitiva, con diseño responsive.

## 3. Alcance

Incluye:
- Página de inicio de sesión.
- Página de panel después de iniciar sesión (muestra nombre, rol y permisos).
- Botón de cerrar sesión.

No incluye en esta fase:
- Registro de usuarios.
- Recuperación de contraseña.
- Dashboard con estadísticas (se implementa en otra fase).
- Módulos de mascotas, citas ni vacunas.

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
1. El usuario escribe correo y contraseña.
2. Si los campos están vacíos, se muestra un mensaje y no se envía la petición.
3. Se llama a `POST /api/auth/login`.
4. Si responde `200`, se guarda el token y se redirige a `pages/panel.html`.
5. Si responde `401`, se muestra "Correo o contraseña incorrectos" sin indicar cuál dato falló.
6. Si no hay conexión, se muestra "No hay conexión con el servidor".

### Almacenamiento del token
- Se guarda en `sessionStorage` (no en `localStorage`), para que se borre al cerrar la pestaña.
- Esta decisión se documenta aquí y se revisa en `docs/04-seguridad.md` antes de la sustentación.

### Panel
1. Al cargar, lee el token de `sessionStorage`.
2. Si no hay token, redirige a `index.html`.
3. Llama a `GET /api/auth/sesion` con cabecera `Authorization: Bearer <token>`.
4. Si responde `200`, muestra nombre, rol y permisos.
5. Si responde `401`, borra el token y redirige al login.

### Cerrar sesión
1. Llama a `POST /api/auth/logout` con el token.
2. Borra el token de `sessionStorage` (haya o no respuesta exitosa).
3. Redirige a `index.html`.

## 7. Reglas de interfaz

- Usar BEM para todas las clases CSS (`formulario-login`, `formulario-login__campo`, `formulario-login--error`).
- Sin estilos en línea ni `!important`.
- Sin `console.log` en el código final.
- El formulario debe poder usarse solo con teclado (Tab y Enter).
- Los mensajes de error se anuncian con `role="alert"`.
- Diseño responsive: funciona desde 360 px de ancho.

## 8. Criterios de aceptación

1. Con credenciales válidas, el login redirige al panel y muestra el rol.
2. Con credenciales incorrectas, aparece el mensaje genérico y no se redirige.
3. Con campos vacíos, no se envía ninguna petición.
4. En el panel, sin token, la página redirige al login.
5. Con token inválido o expirado, el panel redirige al login.
6. Cerrar sesión borra el token y vuelve al login.
7. Tras cerrar sesión, `GET /api/auth/sesion` con el mismo token responde `401` (verificable con la base).
8. Ningún mensaje de error revela si el correo existe.

## 9. Pendientes de confirmación

- Si se mostrarán los permisos como lista visible o solo se usarán internamente.
- Si el login debe devolver también usuario, rol y permisos (hoy solo devuelve el token; el panel hace una segunda llamada a `/api/auth/sesion`).
- Si el frontend se sirve con Live Server (`http://127.0.0.1:5500`), que ya está permitido en CORS.

## 10. Fase posterior

- Dashboard con estadísticas de `vista_dashboard_usuario`.
- Registro de usuarios y recuperación de contraseña.
- Módulo de mascotas.