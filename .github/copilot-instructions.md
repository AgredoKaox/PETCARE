# Instrucciones para GitHub Copilot: Proyecto PetCare

Estas instrucciones aplican a todo el repositorio. Antes de escribir código,
lee la documentación del módulo indicado en `docs/modulos/`.

## 1. Contexto del proyecto

- Sistema web de gestión veterinaria (SENA, ADSO, proyecto individual).
- Backend: Java 21 + Spring Boot 4.2.1 + Spring Data JPA + Spring Security, en `backend/`.
- Frontend: HTML, CSS y JavaScript sin frameworks, en `frontend/`.
- Base de datos: MySQL 8, esquema `pet_care`, script de referencia en `database/`.
- Requisitos funcionales (RF) y no funcionales (RNF): `docs/requisitos.md`.

## 2. Reglas absolutas sobre la base de datos

- No crear, modificar ni eliminar tablas, columnas, vistas, triggers ni índices.
- No ejecutar INSERT masivos ni cambiar datos de prueba.
- `spring.jpa.hibernate.ddl-auto` debe quedarse en `validate`. Nunca `create`, `update` ni `create-drop`.
- Solo se mapean entidades para tablas que existen en la base.
- No inventar campos ni relaciones. Si falta algo, detente y pregunta.
- Las vistas `vista_*` son de solo lectura (consultas nativas o `@Immutable`).
- Los triggers son red de seguridad. Las validaciones de negocio se hacen primero en el servicio. El error `SQLState 45000` se traduce a HTTP 422.
- Los pendientes de revisión de la base no se implementan sin autorización: fechas relativas de vacunas, fechas de citas, tablas vacías (`sesiones`, `codigos_verificacion`, `preferencias_notificacion`), `foto_perfil_url`, relación notas-tratamientos, etiquetas, historial de actualizaciones y eliminaciones, y eventos de auditoría.

## 3. Principios de diseño (obligatorios)

### 3.1 Responsabilidad única
- Cada clase tiene una sola razón para cambiar.
- Prohibido crear clases con nombres genéricos: `Utils`, `Helper`, `Manager`, `Common`, `Gestor`, `AppService`, `MainController`, `SistemaService`.
- Si una clase supera unas 200 líneas o un método supera unas 20, divídela y explica por qué.

### 3.2 Organización por funcionalidad

```
backend/src/main/java/com/petcare/
├── PetcareBackendApplication.java
├── config/            → seguridad, CORS
├── common/            → excepciones y manejo global de errores
│   └── excepciones/
├── auth/              → login, logout, bloqueo, códigos de verificación
├── usuarios/
├── mascotas/
├── salud/             → vacunas, tratamientos, citas, historial
├── notas/
├── notificaciones/
├── dashboard/
├── catalogos/
└── auditoria/
```

Dentro de cada módulo:

```
modulo/
├── controller/   → solo HTTP: recibe, valida, delega y responde
├── service/      → lógica de negocio, una clase por caso de uso
├── repository/   → acceso a datos
├── entity/       → clases mapeadas a tablas existentes
├── dto/          → entrada y salida (records)
└── mapper/       → conversión entre entity y dto
```

### 3.3 Reglas por capa
- Controller: sin lógica de negocio, sin repositorios, sin devolver entidades.
- Service: no conoce HTTP (`HttpServletRequest`, `ResponseEntity`).
- Repository: solo consultas, sin lógica.
- Entity: nunca se expone en la API.
- DTO: `record` de Java.
- Dependencias siempre hacia adentro: controller → service → repository.
- Inyección por constructor. Prohibido `@Autowired` en campos.

### 3.4 Una clase, un caso de uso
En servicios, prefiere clases pequeñas por operación (`RegistrarMascotaService`, `ActualizarMascotaService`) en lugar de un `MascotaService` con diez métodos.

### 3.5 Excepciones
- Propias en `common/excepciones/`: `RecursoNoEncontradoException`, `ReglaNegocioException`, `NoAutenticadoException`, `SinPermisoException`.
- Nunca capturar `Exception` genérica ni dejar un `catch` vacío.
- Los mensajes al usuario no revelan detalles técnicos (RNF07).

## 4. Seguridad (resumen)

- Tokens opacos: un token aleatorio, guardando solo su hash SHA-256 en `sesiones`. No usar JWT.
- Contraseñas con BCrypt. Nunca guardar ni registrar contraseñas en claro.
- Permisos leídos de `vista_permisos_rol`. Cada endpoint protegido usa `@PreAuthorize`.
- Sesiones sin estado de Spring: no se crea cookie `JSESSIONID`.
- Nunca registrar datos sensibles en logs (RNF03, RNF10).
- Todo login, logout, cambio de rol y bloqueo se registra en `auditoria`.
- El bloqueo por intentos fallidos y la detección de inactividad son lógica del backend.
- Credenciales solo por variables de entorno. Nunca escritas en el código.

## 5. Frontend: HTML, CSS y JavaScript con BEM

### 5.1 Estructura

```
frontend/
├── index.html
├── pages/            → una página por archivo, solo maquetación y montaje
├── components/       → un bloque BEM por archivo
├── css/
│   ├── base/         → reset, variables, tipografía
│   ├── layout/       → estructura general
│   └── utilities/    → clases de ayuda aprobadas
├── js/
│   ├── api/          → una función por endpoint; solo fetch, sin DOM
│   ├── services/     → lógica de cada módulo; sin DOM ni fetch directo
│   ├── components/   → manipulación del DOM por componente
│   └── utils/        → funciones puras pequeñas con nombre específico
└── assets/
```

### 5.2 Metodología BEM

- Block: componente independiente (`tarjeta-mascota`).
- Element: parte del bloque, con `__` (`tarjeta-mascota__nombre`).
- Modifier: variante, con `--` (`tarjeta-mascota--destacada`).

Reglas:
- Minúsculas y kebab-case.
- Un bloque por archivo CSS (`components/tarjeta-mascota.css`).
- Prohibido anidar selectores (`.tarjeta .titulo span`).
- Prohibido usar IDs para estilos.
- Prohibido `!important`, estilos en línea y selectores por etiqueta dentro de bloques.
- Los modificadores se agregan como clase adicional: `class="tarjeta-mascota tarjeta-mascota--destacada"`.
- Estados temporales (activo, cargando, error) se expresan como modificadores.

Ejemplo:

```html
<article class="tarjeta-mascota tarjeta-mascota--destacada">
    <h3 class="tarjeta-mascota__nombre">Max</h3>
    <button class="tarjeta-mascota__boton tarjeta-mascota__boton--deshabilitado">Ver</button>
</article>
```

```css
/* components/tarjeta-mascota.css */
.tarjeta-mascota { display: grid; gap: 8px; }
.tarjeta-mascota--destacada { border: 2px solid var(--color-primario); }
.tarjeta-mascota__nombre { font-size: 1.25rem; }
.tarjeta-mascota__boton--deshabilitado { opacity: .5; pointer-events: none; }
```

### 5.3 JavaScript del frontend
- Módulos ES (`type="module"`). Sin variables globales.
- Una función exportada por archivo cuando sea posible.
- El token no se guarda en `localStorage` sin decisión aprobada, documentada en `docs/04-seguridad.md`.

## 6. Estándares de código

### Java
- Clases en PascalCase, métodos y variables en camelCase.
- Sin números mágicos: constantes con nombre (`MAX_MASCOTAS_POR_USUARIO = 50`).
- Métodos cortos, con un solo nivel de abstracción.
- Comentarios solo para explicar el porqué.

### JavaScript y CSS
- Funciones en camelCase, archivos en kebab-case.
- Sin código comentado ni `console.log` en las entregas.

### Commits
- Mensajes en modo imperativo y en español: `Agrega login con bloqueo tras intentos fallidos`.
- Formato opcional de tipo: `feat(auth): agrega login con bloqueo tras intentos fallidos`.

## 7. Pruebas

- Servicios: JUnit 5 + Mockito.
- Controladores: MockMvc, un caso por endpoint.
- Integración: base de pruebas separada, nunca la base real con datos de demostración.

## 8. Cómo debes trabajar

1. Antes de programar, resume en 3 a 5 líneas qué vas a crear, en qué paquetes y qué archivos vas a modificar.
2. Entrega primero un plan y espera confirmación antes de crear archivos.
3. Trabaja un módulo a la vez. No implementes funciones de otro módulo aunque aparezcan en la documentación.
4. No inventes requisitos. Si algo no está en `docs/`, pregunta antes.
5. No cambies archivos fuera del alcance de la tarea, salvo que sea imprescindible para que compile. En ese caso, explícalo.
6. Si una clase empieza a crecer, propón dividirla antes de seguir.
7. Si detectas un problema en la base de datos, repórtalo. No lo "arregles" en el código.
8. Entrega código completo y compilable, con sus pruebas y las instrucciones para verificarlo.

## 9. Lista de verificación antes de terminar una tarea

- [ ] Sigue la estructura de paquetes y capas.
- [ ] Ninguna clase tiene nombre genérico ni varias responsabilidades.
- [ ] Ningún controlador contiene lógica de negocio.
- [ ] Ninguna entidad se devuelve en la API.
- [ ] No se modificó la base ni se usó `ddl-auto` distinto de `validate`.
- [ ] Los permisos se validan con `@PreAuthorize`.
- [ ] El CSS sigue BEM, sin IDs, `!important` ni estilos en línea.
- [ ] Hay pruebas para la lógica nueva.
- [ ] No hay credenciales en el código.