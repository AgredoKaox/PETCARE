# Frontend: Mascotas del propietario

## 1. Objetivo

Ofrecer una interfaz para que el propietario consulte y gestione sus mascotas desde el frontend.

## 2. Requisitos que cubre

- RF03: gestión de mascotas propias.
- RNF01: interfaz clara, intuitiva y responsive.
- RNF07: mensajes de error comprensibles sin revelar detalles técnicos.

## 3. Alcance y fuera de alcance

Incluye la gestión visual de mascotas propias: listar, consultar, crear, editar y eliminar lógicamente.

Fuera de alcance: galería de fotos, lectura de mascotas por veterinario, administración de catálogos y frontend de otros módulos.

## 4. Pantallas y estados

La interfaz debe cubrir los estados vacío, cargando, error, lista, formulario de creación, formulario de edición y confirmación de eliminación.

Cada estado debe mostrar información clara y permitir continuar o recuperar la operación sin perder el contexto del usuario.

## 5. Pendientes de confirmación

- No hay pendientes de confirmación.

## 6. Endpoints que consume

| Método | Ruta | Cuerpo de entrada | Respuesta esperada |
|---|---|---|---|
| `GET` | `/api/mascotas` | Ninguno | `200` con arreglo de mascotas |
| `GET` | `/api/mascotas/{id}` | Ninguno | `200` con una mascota |
| `POST` | `/api/mascotas` | Datos de mascota sin `usuario_id` | `201` con la mascota creada |
| `PUT` | `/api/mascotas/{id}` | Datos completos de mascota sin `usuario_id` | `200` con la mascota editada |
| `DELETE` | `/api/mascotas/{id}` | Ninguno | `204` sin cuerpo |
| `GET` | `/api/catalogos/especies` | Ninguno | `200` con especies y razas anidadas |

## 7. Textos de la interfaz

- Título: `Mascotas`.
- Botones: `Crear mascota`, `Guardar`, `Editar`, `Eliminar`, `Cancelar`.
- Etiquetas: `Nombre`, `Especie`, `Raza`, `Fecha de nacimiento`, `Peso`, `Sexo`, `Color`, `Microchip`, `Foto de perfil`.
- Estado cargando: `Cargando`.
- Estado vacío: `No hay mascotas`.
- Estado error: mostrar el texto exacto devuelto por el backend en `{"error":"mensaje"}`.

## 8. Criterios de aceptación

1. El usuario autenticado puede abrir la pantalla y ver sus mascotas activas.
2. Si no tiene mascotas, la interfaz muestra el estado vacío.
3. Mientras carga la lista, la interfaz muestra el estado cargando.
4. Crear una mascota valida los campos y muestra la nueva mascota al recibir `201`.
5. Editar una mascota carga sus datos actuales y muestra la mascota actualizada al recibir `200`.
6. Eliminar solicita confirmación y elimina la mascota de la lista al recibir `204`.
7. Los errores del backend se muestran con el texto recibido, sin agregar detalles técnicos.
8. El catálogo muestra especies y razas anidadas al recibir `200`.
