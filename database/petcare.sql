
USE pet_care;

SET time_zone = '+00:00';   -- Fechas en UTC; el backend convierte a zona_horaria (RNF13).

-- Nota: MySQL hace commit implícito en cada sentencia DDL. La transacción
-- de abajo protege los datos iniciales (seeds).

-- =====================================================================
-- 1. CATÁLOGOS SIN DEPENDENCIAS
-- =====================================================================

-- RF02: roles permitidos. CHECK impide roles inexistentes.
    CREATE TABLE roles (
    id      TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre  VARCHAR(30)      NOT NULL,
    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uq_roles_nombre UNIQUE (nombre),
    CONSTRAINT ck_roles_nombre CHECK (nombre IN ('Usuario', 'Veterinario', 'Administrador'))
    ) ENGINE=InnoDB;

    -- RF09/RF12: canales de notificación (catálogo cerrado).
    CREATE TABLE canales_notificacion (
    id      TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo  VARCHAR(12)      NOT NULL,
    nombre  VARCHAR(30)      NOT NULL,
    activo  BOOLEAN          NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_canales_notificacion PRIMARY KEY (id),
    CONSTRAINT uq_canales_notificacion_codigo UNIQUE (codigo),
    CONSTRAINT ck_canales_notificacion_codigo CHECK (codigo IN ('correo', 'sms', 'push', 'plataforma'))
    ) ENGINE=InnoDB;

    -- RF14: clínicas. Eliminación lógica (RF13).
    CREATE TABLE clinicas (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre           VARCHAR(150)    NOT NULL,
    direccion        VARCHAR(255)    NULL,
    telefono         VARCHAR(30)     NULL,
    correo           VARCHAR(255)    NULL,
    horario_atencion VARCHAR(255)    NULL,   -- texto libre; normalizar si se requiere consultar por día
    created_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at       TIMESTAMP       NULL,
    CONSTRAINT pk_clinicas PRIMARY KEY (id),
    CONSTRAINT uq_clinicas_nombre UNIQUE (nombre)
    ) ENGINE=InnoDB;

    -- RF17: especies permitidas.
    CREATE TABLE especies (
    id      INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre  VARCHAR(60)  NOT NULL,
    CONSTRAINT pk_especies PRIMARY KEY (id),
    CONSTRAINT uq_especies_nombre UNIQUE (nombre)
    ) ENGINE=InnoDB;

    -- RF17: razas por especie.
    CREATE TABLE razas (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    especie_id  INT UNSIGNED NOT NULL,
    nombre      VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_razas PRIMARY KEY (id),
    CONSTRAINT uq_razas_especie_nombre UNIQUE (especie_id, nombre),
    CONSTRAINT uq_razas_id_especie UNIQUE (id, especie_id),   -- permite FK compuesta desde mascotas
    CONSTRAINT fk_razas_especie FOREIGN KEY (especie_id) REFERENCES especies (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
    ) ENGINE=InnoDB;

    -- RF18: catálogo de vacunas.
    CREATE TABLE vacunas_catalogo (
    id                          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre_comercial            VARCHAR(150) NOT NULL,
    nombre_generico             VARCHAR(150) NULL,
    laboratorio                 VARCHAR(150) NULL,
    tipo                        VARCHAR(30)  NOT NULL,
    presentacion                VARCHAR(60)  NULL,
    dosis_por_envase            SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    unidad                      VARCHAR(10)  NULL,
    via_administracion          VARCHAR(30)  NOT NULL,
    intervalo_refuerzo_dias     SMALLINT UNSIGNED NOT NULL DEFAULT 365,
    temperatura_almacenamiento  VARCHAR(100) NULL,   -- campo opcional en texto
    observaciones               TEXT         NULL,
    created_at                  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_vacunas_catalogo PRIMARY KEY (id),
    CONSTRAINT uq_vacunas_catalogo_nombre UNIQUE (nombre_comercial),
    CONSTRAINT ck_vacunas_catalogo_tipo CHECK (tipo IN ('atenuada', 'inactivada', 'recombinante', 'otra')),
    CONSTRAINT ck_vacunas_catalogo_via CHECK (via_administracion IN ('subcutanea', 'intramuscular', 'oral', 'otra')),
    CONSTRAINT ck_vacunas_catalogo_intervalo CHECK (intervalo_refuerzo_dias > 0),
    CONSTRAINT ck_vacunas_catalogo_dosis CHECK (dosis_por_envase > 0)
    ) ENGINE=InnoDB;

    -- RF15: medicamentos. Concentración y unidad van juntas.
    CREATE TABLE medicamentos (
    id             INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(150) NOT NULL,
    tipo           VARCHAR(50)  NOT NULL,
    presentacion   VARCHAR(60)  NULL,
    concentracion  DECIMAL(10,3) NULL,
    unidad         VARCHAR(10)  NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_medicamentos PRIMARY KEY (id),
    CONSTRAINT uq_medicamentos_nombre UNIQUE (nombre),
    CONSTRAINT ck_medicamentos_concentracion CHECK (concentracion IS NULL OR concentracion > 0),
    CONSTRAINT ck_medicamentos_unidad CHECK ((concentracion IS NULL AND unidad IS NULL)
                                            OR (concentracion IS NOT NULL AND unidad IS NOT NULL))
    ) ENGINE=InnoDB;

    -- RF08: etiquetas de notas.
    CREATE TABLE etiquetas (
    id      INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre  VARCHAR(50)  NOT NULL,
    CONSTRAINT pk_etiquetas PRIMARY KEY (id),
    CONSTRAINT uq_etiquetas_nombre UNIQUE (nombre)
    ) ENGINE=InnoDB;

    -- RF02: permisos y su asignación a roles. El backend valida con vista_permisos_rol.
    CREATE TABLE permisos (
    id           INT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo       VARCHAR(60)  NOT NULL,
    descripcion  VARCHAR(255) NOT NULL,
    CONSTRAINT pk_permisos PRIMARY KEY (id),
    CONSTRAINT uq_permisos_codigo UNIQUE (codigo)
    ) ENGINE=InnoDB;

    CREATE TABLE roles_permisos (
    rol_id      TINYINT UNSIGNED NOT NULL,
    permiso_id  INT UNSIGNED     NOT NULL,
    CONSTRAINT pk_roles_permisos PRIMARY KEY (rol_id, permiso_id),
    CONSTRAINT fk_roles_permisos_rol FOREIGN KEY (rol_id) REFERENCES roles (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_roles_permisos_permiso FOREIGN KEY (permiso_id) REFERENCES permisos (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
    ) ENGINE=InnoDB;

    -- =====================================================================
    -- 2. USUARIOS, SESIONES, CÓDIGOS, VETERINARIOS
    -- =====================================================================

    -- RF01, RF12, RNF03, RNF11, RNF13.
    -- correo_pendiente: nuevo correo mientras se valida (RF12).
    -- Bloqueo temporal: el backend escribe intentos_fallidos y bloqueado_hasta.
    CREATE TABLE usuarios (
    id                   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    rol_id               TINYINT UNSIGNED NOT NULL,
    nombre_completo      VARCHAR(150)    NOT NULL,
    correo               VARCHAR(255)    NOT NULL,
    correo_pendiente     VARCHAR(255)    NULL,
    telefono             VARCHAR(30)     NULL,
    direccion            VARCHAR(255)    NULL,
    password_hash        VARCHAR(255)    NOT NULL,
    correo_verificado    BOOLEAN         NOT NULL DEFAULT FALSE,
    intentos_fallidos    TINYINT UNSIGNED NOT NULL DEFAULT 0,
    bloqueado_hasta      DATETIME        NULL,
    ultimo_acceso        DATETIME        NULL,
    acepta_politica      BOOLEAN         NOT NULL DEFAULT FALSE,
    fecha_consentimiento DATETIME        NULL,
    idioma               VARCHAR(10)     NOT NULL DEFAULT 'es-CO',
    zona_horaria         VARCHAR(50)     NOT NULL DEFAULT 'America/Bogota',
    foto_perfil_url      VARCHAR(500)    NULL,
    created_at           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at           TIMESTAMP       NULL,
    CONSTRAINT pk_usuarios PRIMARY KEY (id),
    CONSTRAINT uq_usuarios_correo UNIQUE (correo),
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (rol_id) REFERENCES roles (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_usuarios_intentos CHECK (intentos_fallidos <= 10),
    CONSTRAINT ck_usuarios_consentimiento CHECK (acepta_politica = FALSE OR fecha_consentimiento IS NOT NULL),
    CONSTRAINT ck_usuarios_correo_pendiente CHECK (correo_pendiente IS NULL OR correo_pendiente <> correo),
    INDEX idx_usuarios_rol (rol_id),
    INDEX idx_usuarios_deleted (deleted_at)
    ) ENGINE=InnoDB;

    -- RF01: sesiones. Cierre por inactividad con aviso previo, y cierre
    -- por cambio de rol (RF02). token_hash: nunca se guarda el token en claro.
    CREATE TABLE sesiones (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    usuario_id            BIGINT UNSIGNED NOT NULL,
    token_hash            CHAR(64)        NOT NULL,
    dispositivo           VARCHAR(150)    NULL,
    ip                    VARCHAR(45)     NULL,
    creada_en             DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ultima_actividad      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expira_en             DATETIME        NOT NULL,
    aviso_inactividad_en  DATETIME        NULL,
    cerrada_en            DATETIME        NULL,
    motivo_cierre         VARCHAR(20)     NULL,
    CONSTRAINT pk_sesiones PRIMARY KEY (id),
    CONSTRAINT uq_sesiones_token UNIQUE (token_hash),
    CONSTRAINT fk_sesiones_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_sesiones_motivo CHECK (motivo_cierre IS NULL OR
        motivo_cierre IN ('logout', 'inactividad', 'cambio_rol', 'expirada', 'admin')),
    CONSTRAINT ck_sesiones_cierre CHECK ((cerrada_en IS NULL AND motivo_cierre IS NULL) OR
        (cerrada_en IS NOT NULL AND motivo_cierre IS NOT NULL)),
    CONSTRAINT ck_sesiones_expira CHECK (expira_en > creada_en),
    INDEX idx_sesiones_usuario_activas (usuario_id, cerrada_en),
    INDEX idx_sesiones_inactividad (cerrada_en, ultima_actividad)
    ) ENGINE=InnoDB;

    -- RF01: códigos de verificación y recuperación por correo.
    -- codigo_hash: HMAC del código, nunca el código en claro.
    CREATE TABLE codigos_verificacion (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    usuario_id    BIGINT UNSIGNED NOT NULL,
    proposito     VARCHAR(30)     NOT NULL,
    codigo_hash   CHAR(64)        NOT NULL,
    intentos      TINYINT UNSIGNED NOT NULL DEFAULT 0,
    expira_en     DATETIME        NOT NULL,
    usado_en      DATETIME        NULL,
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_codigos_verificacion PRIMARY KEY (id),
    CONSTRAINT fk_codigos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_codigos_proposito CHECK (proposito IN
        ('verificar_correo', 'recuperar_contrasena', 'confirmar_cambio_correo')),
    CONSTRAINT ck_codigos_intentos CHECK (intentos <= 5),
    CONSTRAINT ck_codigos_expira CHECK (expira_en > created_at),
    INDEX idx_codigos_usuario_proposito (usuario_id, proposito, expira_en)
    ) ENGINE=InnoDB;

    -- RF16: perfil profesional del veterinario.
    CREATE TABLE veterinarios (
    id                     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    usuario_id             BIGINT UNSIGNED NOT NULL,
    clinica_id             BIGINT UNSIGNED NULL,
    es_independiente       BOOLEAN         NOT NULL DEFAULT FALSE,
    especialidad           VARCHAR(100)    NULL,
    matricula_profesional  VARCHAR(50)     NULL,
    telefono_consultorio   VARCHAR(30)     NULL,
    created_at             TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at             TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_veterinarios PRIMARY KEY (id),
    CONSTRAINT uq_veterinarios_usuario UNIQUE (usuario_id),
    CONSTRAINT uq_veterinarios_matricula UNIQUE (matricula_profesional),
    CONSTRAINT fk_veterinarios_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_veterinarios_clinica FOREIGN KEY (clinica_id) REFERENCES clinicas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_veterinarios_afiliacion CHECK (
        (es_independiente = TRUE  AND clinica_id IS NULL) OR
        (es_independiente = FALSE AND clinica_id IS NOT NULL)),
    INDEX idx_veterinarios_clinica (clinica_id)
    ) ENGINE=InnoDB;

    -- RF09/RF12: canales y antelación por usuario.
    CREATE TABLE preferencias_notificacion (
    usuario_id        BIGINT UNSIGNED  NOT NULL,
    canal_id          TINYINT UNSIGNED NOT NULL,
    activo            BOOLEAN          NOT NULL DEFAULT TRUE,
    antelacion_horas  SMALLINT UNSIGNED NOT NULL DEFAULT 24,
    created_at        TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_preferencias_notificacion PRIMARY KEY (usuario_id, canal_id),
    CONSTRAINT fk_preferencias_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_preferencias_canal FOREIGN KEY (canal_id) REFERENCES canales_notificacion (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_preferencias_antelacion CHECK (antelacion_horas > 0)
    ) ENGINE=InnoDB;

    -- =====================================================================
    -- 3. MASCOTAS Y FOTOS
    -- =====================================================================

    -- RF03. foto_perfil_url es la foto de perfil; la galería está en mascota_fotos.
    CREATE TABLE mascotas (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    usuario_id       BIGINT UNSIGNED NOT NULL,
    especie_id       INT UNSIGNED    NOT NULL,
    raza_id          INT UNSIGNED    NULL,
    nombre           VARCHAR(100)    NOT NULL,
    fecha_nacimiento DATE            NULL,
    peso_kg          DECIMAL(6,2)    NULL,
    sexo             VARCHAR(12)     NOT NULL DEFAULT 'desconocido',
    color            VARCHAR(60)     NULL,
    microchip        VARCHAR(30)     NULL,
    foto_perfil_url  VARCHAR(500)    NULL,
    created_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at       TIMESTAMP       NULL,
    CONSTRAINT pk_mascotas PRIMARY KEY (id),
    CONSTRAINT uq_mascotas_microchip UNIQUE (microchip),
    CONSTRAINT fk_mascotas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_mascotas_especie FOREIGN KEY (especie_id) REFERENCES especies (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_mascotas_raza_especie FOREIGN KEY (raza_id, especie_id) REFERENCES razas (id, especie_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_mascotas_peso CHECK (peso_kg IS NULL OR peso_kg > 0),
    CONSTRAINT ck_mascotas_sexo CHECK (sexo IN ('macho', 'hembra', 'desconocido')),
    INDEX idx_mascotas_usuario (usuario_id, deleted_at),
    INDEX idx_mascotas_especie (especie_id),
    INDEX idx_mascotas_raza_especie (raza_id, especie_id),
    INDEX idx_mascotas_nombre (nombre)
    ) ENGINE=InnoDB;

    -- RF03: galería de fotos adicionales.
    CREATE TABLE mascota_fotos (
    id                     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    mascota_id             BIGINT UNSIGNED NOT NULL,
    subida_por_usuario_id  BIGINT UNSIGNED NOT NULL,
    url                    VARCHAR(500)    NOT NULL,
    mime_type              VARCHAR(20)     NOT NULL,
    descripcion            VARCHAR(150)    NULL,
    orden                  SMALLINT UNSIGNED NOT NULL DEFAULT 0,
    created_at             TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at             TIMESTAMP       NULL,
    CONSTRAINT pk_mascota_fotos PRIMARY KEY (id),
    CONSTRAINT fk_mascota_fotos_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_mascota_fotos_usuario FOREIGN KEY (subida_por_usuario_id) REFERENCES usuarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_mascota_fotos_mime CHECK (mime_type IN ('image/jpeg', 'image/png')),
    INDEX idx_mascota_fotos_mascota (mascota_id, orden)
    ) ENGINE=InnoDB;

    -- =====================================================================
    -- 4. SALUD: VACUNAS, TRATAMIENTOS, CITAS
    -- =====================================================================

    -- RF05. fecha_proxima_dosis se calcula en trigger si no llega informada.
    CREATE TABLE vacunas_aplicadas (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    mascota_id            BIGINT UNSIGNED NOT NULL,
    vacuna_id             INT UNSIGNED    NOT NULL,
    veterinario_id        BIGINT UNSIGNED NOT NULL,
    fecha_administracion  DATE            NOT NULL,
    fecha_proxima_dosis   DATE            NULL,
    lote                  VARCHAR(60)     NULL,
    activo                BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at            TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_vacunas_aplicadas PRIMARY KEY (id),
    CONSTRAINT fk_vacunas_aplicadas_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_vacunas_aplicadas_vacuna FOREIGN KEY (vacuna_id) REFERENCES vacunas_catalogo (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_vacunas_aplicadas_veterinario FOREIGN KEY (veterinario_id) REFERENCES veterinarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_vacunas_aplicadas_proxima CHECK (fecha_proxima_dosis IS NULL
        OR fecha_proxima_dosis >= fecha_administracion),
    INDEX idx_vacunas_aplicadas_mascota (mascota_id, fecha_administracion),
    INDEX idx_vacunas_aplicadas_vacuna (vacuna_id),
    INDEX idx_vacunas_aplicadas_veterinario (veterinario_id),
    INDEX idx_vacunas_aplicadas_proxima (fecha_proxima_dosis)
    ) ENGINE=InnoDB;

    -- RF07.
    CREATE TABLE tratamientos (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    mascota_id        BIGINT UNSIGNED NOT NULL,
    medicamento_id    INT UNSIGNED    NOT NULL,
    veterinario_id    BIGINT UNSIGNED NULL,
    dosis_cantidad    DECIMAL(10,3)   NOT NULL,
    dosis_unidad      VARCHAR(10)     NOT NULL,
    frecuencia_horas  SMALLINT UNSIGNED NOT NULL,
    duracion_dias     SMALLINT UNSIGNED NULL,
    fecha_inicio      DATE            NOT NULL,
    fecha_fin         DATE            NULL,
    estado            VARCHAR(12)     NOT NULL DEFAULT 'activo',
    created_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_tratamientos PRIMARY KEY (id),
    CONSTRAINT fk_tratamientos_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_tratamientos_medicamento FOREIGN KEY (medicamento_id) REFERENCES medicamentos (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_tratamientos_veterinario FOREIGN KEY (veterinario_id) REFERENCES veterinarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_tratamientos_dosis CHECK (dosis_cantidad > 0),
    CONSTRAINT ck_tratamientos_frecuencia CHECK (frecuencia_horas > 0),
    CONSTRAINT ck_tratamientos_duracion CHECK (duracion_dias IS NULL OR duracion_dias > 0),
    CONSTRAINT ck_tratamientos_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio),
    CONSTRAINT ck_tratamientos_estado CHECK (estado IN ('activo', 'completado')),
    INDEX idx_tratamientos_mascota_estado (mascota_id, estado),
    INDEX idx_tratamientos_medicamento (medicamento_id),
    INDEX idx_tratamientos_veterinario (veterinario_id)
    ) ENGINE=InnoDB;

    -- RF06. clinica_id es un snapshot al agendar. Índice de citas para el dashboard
    -- (citas próximas por estado y fecha) incluido en la definición.
    CREATE TABLE citas (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    mascota_id        BIGINT UNSIGNED NOT NULL,
    veterinario_id    BIGINT UNSIGNED NOT NULL,
    clinica_id        BIGINT UNSIGNED NULL,
    fecha_hora        DATETIME        NOT NULL,
    motivo            VARCHAR(255)    NULL,
    estado            VARCHAR(12)     NOT NULL DEFAULT 'programada',
    recordatorio_24h  BOOLEAN         NOT NULL DEFAULT TRUE,
    recordatorio_1h   BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_citas PRIMARY KEY (id),
    CONSTRAINT fk_citas_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_citas_veterinario FOREIGN KEY (veterinario_id) REFERENCES veterinarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_citas_clinica FOREIGN KEY (clinica_id) REFERENCES clinicas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_citas_estado CHECK (estado IN ('programada', 'confirmada', 'cancelada', 'realizada')),
    INDEX idx_citas_mascota_fecha (mascota_id, fecha_hora),
    INDEX idx_citas_veterinario_fecha (veterinario_id, fecha_hora),
    INDEX idx_citas_clinica (clinica_id),
    INDEX idx_citas_estado_fecha (estado, fecha_hora)
    ) ENGINE=InnoDB;

    -- =====================================================================
    -- 5. NOTAS, ADJUNTOS Y ETIQUETAS
    -- =====================================================================

    -- RF08 y RF07. Notas de evolución pueden ligarse a un tratamiento.
    CREATE TABLE notas (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    mascota_id        BIGINT UNSIGNED NOT NULL,
    autor_usuario_id  BIGINT UNSIGNED NOT NULL,
    tratamiento_id    BIGINT UNSIGNED NULL,
    titulo            VARCHAR(150)    NULL,
    contenido         TEXT            NOT NULL,
    archivada         BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at        TIMESTAMP       NULL,
    CONSTRAINT pk_notas PRIMARY KEY (id),
    CONSTRAINT fk_notas_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_notas_autor FOREIGN KEY (autor_usuario_id) REFERENCES usuarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_notas_tratamiento FOREIGN KEY (tratamiento_id) REFERENCES tratamientos (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_notas_contenido CHECK (CHAR_LENGTH(TRIM(contenido)) > 0),
    INDEX idx_notas_mascota (mascota_id, created_at),
    INDEX idx_notas_autor (autor_usuario_id),
    INDEX idx_notas_tratamiento (tratamiento_id),
    FULLTEXT INDEX ft_notas_busqueda (titulo, contenido)
    ) ENGINE=InnoDB;

    -- RF08: adjuntos (imágenes y PDF). Solo se guarda la URL o ruta.
    CREATE TABLE notas_adjuntos (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nota_id          BIGINT UNSIGNED NOT NULL,
    url              VARCHAR(500)    NOT NULL,
    mime_type        VARCHAR(30)     NOT NULL,
    nombre_original  VARCHAR(255)    NULL,
    created_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at       TIMESTAMP       NULL,
    CONSTRAINT pk_notas_adjuntos PRIMARY KEY (id),
    CONSTRAINT fk_notas_adjuntos_nota FOREIGN KEY (nota_id) REFERENCES notas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_notas_adjuntos_mime CHECK (mime_type IN ('image/jpeg', 'image/png', 'application/pdf')),
    INDEX idx_notas_adjuntos_nota (nota_id)
    ) ENGINE=InnoDB;

    -- RF08: M:N notas <-> etiquetas. CASCADE solo afecta borrados físicos (admin).
    CREATE TABLE notas_etiquetas (
    nota_id      BIGINT UNSIGNED NOT NULL,
    etiqueta_id  INT UNSIGNED    NOT NULL,
    CONSTRAINT pk_notas_etiquetas PRIMARY KEY (nota_id, etiqueta_id),
    CONSTRAINT fk_notas_etiquetas_nota FOREIGN KEY (nota_id) REFERENCES notas (id)
        ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_notas_etiquetas_etiqueta FOREIGN KEY (etiqueta_id) REFERENCES etiquetas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_notas_etiquetas_etiqueta (etiqueta_id)
    ) ENGINE=InnoDB;

    -- =====================================================================
    -- 6. NOTIFICACIONES
    -- =====================================================================

    -- RF09: alertas programadas. Un único origen por alerta.
    -- Se crea después de citas, tratamientos, vacunas_aplicadas y sesiones.
    CREATE TABLE alertas (
    id                   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    usuario_id           BIGINT UNSIGNED NOT NULL,
    tipo                 VARCHAR(20)     NOT NULL,
    vacuna_aplicada_id   BIGINT UNSIGNED NULL,
    cita_id              BIGINT UNSIGNED NULL,
    tratamiento_id       BIGINT UNSIGNED NULL,
    sesion_id            BIGINT UNSIGNED NULL,
    referencia_id        BIGINT UNSIGNED GENERATED ALWAYS AS
                            (COALESCE(vacuna_aplicada_id, cita_id, tratamiento_id, sesion_id)) STORED,
    fecha_programada     DATETIME        NOT NULL,
    estado               VARCHAR(12)     NOT NULL DEFAULT 'pendiente',
    created_at           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_alertas PRIMARY KEY (id),
    CONSTRAINT uq_alertas_no_duplicar UNIQUE (tipo, referencia_id, fecha_programada),
    CONSTRAINT fk_alertas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_alertas_vacuna FOREIGN KEY (vacuna_aplicada_id) REFERENCES vacunas_aplicadas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_alertas_cita FOREIGN KEY (cita_id) REFERENCES citas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_alertas_tratamiento FOREIGN KEY (tratamiento_id) REFERENCES tratamientos (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_alertas_sesion FOREIGN KEY (sesion_id) REFERENCES sesiones (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_alertas_tipo CHECK (tipo IN ('vacuna', 'cita', 'dosis', 'sesion_inactiva')),
    CONSTRAINT ck_alertas_estado CHECK (estado IN ('pendiente', 'procesada', 'cancelada')),
    CONSTRAINT ck_alertas_origen_unico CHECK (
        (vacuna_aplicada_id IS NOT NULL) + (cita_id IS NOT NULL) +
        (tratamiento_id IS NOT NULL) + (sesion_id IS NOT NULL) = 1),
    CONSTRAINT ck_alertas_tipo_origen CHECK (
        (tipo = 'vacuna'          AND vacuna_aplicada_id IS NOT NULL) OR
        (tipo = 'cita'            AND cita_id IS NOT NULL) OR
        (tipo = 'dosis'           AND tratamiento_id IS NOT NULL) OR
        (tipo = 'sesion_inactiva' AND sesion_id IS NOT NULL)),
    INDEX idx_alertas_usuario (usuario_id),
    INDEX idx_alertas_pendientes (estado, fecha_programada)
    ) ENGINE=InnoDB;

    -- RF09: historial de cada envío por canal (trazabilidad y reintentos).
    -- mensaje_error nunca debe contener datos sensibles.
    CREATE TABLE notificaciones_enviadas (
    id                BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT,
    alerta_id         BIGINT UNSIGNED  NOT NULL,
    canal_id          TINYINT UNSIGNED NOT NULL,
    intento           TINYINT UNSIGNED NOT NULL DEFAULT 1,
    destinatario      VARCHAR(255)     NOT NULL,
    estado            VARCHAR(12)      NOT NULL DEFAULT 'en_cola',
    codigo_proveedor  VARCHAR(50)      NULL,
    mensaje_error     VARCHAR(255)     NULL,
    created_at        TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    enviada_en        DATETIME         NULL,
    CONSTRAINT pk_notificaciones_enviadas PRIMARY KEY (id),
    CONSTRAINT uq_notificaciones_intento UNIQUE (alerta_id, canal_id, intento),
    CONSTRAINT fk_notificaciones_alerta FOREIGN KEY (alerta_id) REFERENCES alertas (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_notificaciones_canal FOREIGN KEY (canal_id) REFERENCES canales_notificacion (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_notificaciones_estado CHECK (estado IN ('en_cola', 'enviada', 'fallida', 'rebotada')),
    CONSTRAINT ck_notificaciones_intento CHECK (intento BETWEEN 1 AND 5),
    CONSTRAINT ck_notificaciones_enviada CHECK (estado <> 'enviada' OR enviada_en IS NOT NULL),
    INDEX idx_notificaciones_estado (estado, created_at),
    INDEX idx_notificaciones_canal (canal_id)
    ) ENGINE=InnoDB;

    -- =====================================================================
    -- 7. AUDITORÍA E HISTORIAL (solo anexar)
    -- ON DELETE RESTRICT: SET NULL haría un UPDATE que los triggers bloquean.
    -- =====================================================================

    -- RNF10: eventos de acceso y seguridad (sin datos sensibles).
    CREATE TABLE auditoria (
        id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        usuario_id      BIGINT UNSIGNED NULL,
        accion          VARCHAR(30)     NOT NULL,
        tabla_afectada  VARCHAR(64)     NOT NULL,
        registro_id     BIGINT UNSIGNED NULL,
        fecha           DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
        CONSTRAINT pk_auditoria PRIMARY KEY (id),
        CONSTRAINT fk_auditoria_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
            ON DELETE RESTRICT ON UPDATE RESTRICT,
        CONSTRAINT ck_auditoria_accion CHECK (accion IN (
        'login', 'login_fallido', 'logout', 'cierre_inactividad',
        'codigo_enviado', 'codigo_verificado', 'recuperacion_contrasena',
        'cambio_correo', 'cambio_rol', 'bloqueo_temporal')),
        INDEX idx_auditoria_usuario_fecha (usuario_id, fecha),
        INDEX idx_auditoria_tabla_registro (tabla_afectada, registro_id),
        INDEX idx_auditoria_fecha (fecha)
    ) ENGINE=InnoDB;

    -- Historial de versiones (valores anteriores y nuevos en JSON).
    -- No se usa para usuarios: contiene password_hash.
    CREATE TABLE historial_cambios (
        id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
        tabla_afectada      VARCHAR(64)     NOT NULL,
        registro_id         BIGINT UNSIGNED NOT NULL,
        accion              VARCHAR(10)     NOT NULL,
        usuario_id          BIGINT UNSIGNED NULL,
        valores_anteriores  JSON            NULL,
        valores_nuevos      JSON            NULL,
        created_at          DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
        CONSTRAINT pk_historial_cambios PRIMARY KEY (id),
        CONSTRAINT fk_historial_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
            ON DELETE RESTRICT ON UPDATE RESTRICT,
        CONSTRAINT ck_historial_accion CHECK (accion IN ('insert', 'update', 'delete')),
        CONSTRAINT ck_historial_valores CHECK (
        (accion = 'insert' AND valores_anteriores IS NULL AND valores_nuevos IS NOT NULL) OR
        (accion = 'update' AND valores_anteriores IS NOT NULL AND valores_nuevos IS NOT NULL) OR
        (accion = 'delete' AND valores_anteriores IS NOT NULL AND valores_nuevos IS NULL)),
        INDEX idx_historial_registro (tabla_afectada, registro_id, created_at),
        INDEX idx_historial_usuario (usuario_id, created_at)
    ) ENGINE=InnoDB;

    -- =====================================================================
    -- 8. TRIGGERS DE NEGOCIO Y DE HISTORIAL
    -- =====================================================================
    DELIMITER $$

    -- RF03: fecha de nacimiento no futura y máximo 50 mascotas activas por usuario.
    CREATE TRIGGER trg_mascotas_bi
    BEFORE INSERT ON mascotas FOR EACH ROW
    BEGIN
        DECLARE total INT DEFAULT 0;
        IF NEW.fecha_nacimiento IS NOT NULL AND NEW.fecha_nacimiento > CURDATE() THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha de nacimiento no puede ser futura';
        END IF;
        SELECT COUNT(*) INTO total FROM mascotas
        WHERE usuario_id = NEW.usuario_id AND deleted_at IS NULL;
        IF total >= 50 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Máximo 50 mascotas por usuario';
        END IF;
    END$$

    -- RF03: historial de cambios de mascota (patrón replicable a otras tablas).
    CREATE TRIGGER trg_mascotas_hau
    AFTER UPDATE ON mascotas FOR EACH ROW
    BEGIN
        INSERT INTO historial_cambios (tabla_afectada, registro_id, accion, usuario_id,
                                        valores_anteriores, valores_nuevos)
        VALUES ('mascotas', OLD.id, 'update', @usuario_actual,
        JSON_OBJECT('nombre', OLD.nombre, 'especie_id', OLD.especie_id, 'raza_id', OLD.raza_id,
                    'fecha_nacimiento', OLD.fecha_nacimiento, 'peso_kg', OLD.peso_kg,
                    'sexo', OLD.sexo, 'color', OLD.color, 'microchip', OLD.microchip,
                    'foto_perfil_url', OLD.foto_perfil_url),
        JSON_OBJECT('nombre', NEW.nombre, 'especie_id', NEW.especie_id, 'raza_id', NEW.raza_id,
                    'fecha_nacimiento', NEW.fecha_nacimiento, 'peso_kg', NEW.peso_kg,
                    'sexo', NEW.sexo, 'color', NEW.color, 'microchip', NEW.microchip,
                    'foto_perfil_url', NEW.foto_perfil_url));
    END$$

    -- RF05: fecha de administración no futura y cálculo de próxima dosis.
    CREATE TRIGGER trg_vacunas_aplicadas_bi
    BEFORE INSERT ON vacunas_aplicadas FOR EACH ROW
    BEGIN
        DECLARE v_intervalo SMALLINT UNSIGNED;
        IF NEW.fecha_administracion > CURDATE() THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha de administración no puede ser futura';
        END IF;
        IF NEW.fecha_proxima_dosis IS NULL THEN
            SELECT intervalo_refuerzo_dias INTO v_intervalo
            FROM vacunas_catalogo WHERE id = NEW.vacuna_id;
            SET NEW.fecha_proxima_dosis = DATE_ADD(NEW.fecha_administracion, INTERVAL v_intervalo DAY);
        END IF;
    END$$

    CREATE TRIGGER trg_vacunas_aplicadas_bu
    BEFORE UPDATE ON vacunas_aplicadas FOR EACH ROW
    BEGIN
        IF NEW.fecha_administracion > CURDATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha de administración no puede ser futura';
        END IF;
    END$$

    -- RF06: no agendar citas en el pasado.
    CREATE TRIGGER trg_citas_bi
    BEFORE INSERT ON citas FOR EACH ROW
    BEGIN
        IF NEW.fecha_hora < NOW() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se pueden crear citas en fechas pasadas';
        END IF;
    END$$

    -- RF08: máximo 50 notas por mascota.
    CREATE TRIGGER trg_notas_bi
    BEFORE INSERT ON notas FOR EACH ROW
    BEGIN
        DECLARE total INT DEFAULT 0;
        SELECT COUNT(*) INTO total FROM notas WHERE mascota_id = NEW.mascota_id;
        IF total >= 50 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Máximo 50 notas por mascota';
        END IF;
    END$$

    -- RF16: solo usuarios con rol 'Veterinario' pueden tener perfil veterinario.
    CREATE TRIGGER trg_veterinarios_bi
    BEFORE INSERT ON veterinarios FOR EACH ROW
    BEGIN
        DECLARE v_rol VARCHAR(30);
        SELECT r.nombre INTO v_rol
        FROM usuarios u JOIN roles r ON r.id = u.rol_id
        WHERE u.id = NEW.usuario_id;
        IF COALESCE(v_rol, '') <> 'Veterinario' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El usuario debe tener el rol Veterinario';
        END IF;
    END$$

    -- RNF10 / RF03: auditoría e historial son de solo anexar.
    CREATE TRIGGER trg_auditoria_bu BEFORE UPDATE ON auditoria FOR EACH ROW
    BEGIN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La auditoría es de solo anexar'; END$$

    CREATE TRIGGER trg_auditoria_bd BEFORE DELETE ON auditoria FOR EACH ROW
    BEGIN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La auditoría es de solo anexar'; END$$

    CREATE TRIGGER trg_historial_bu BEFORE UPDATE ON historial_cambios FOR EACH ROW
    BEGIN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El historial es de solo anexar'; END$$

    CREATE TRIGGER trg_historial_bd BEFORE DELETE ON historial_cambios FOR EACH ROW
    BEGIN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El historial es de solo anexar'; END$$

    DELIMITER ;

    -- =====================================================================
    -- 9. VISTAS (RF04 línea de tiempo, RF02 permisos, RF10 dashboard)
    -- Se crean al final, cuando ya existen todas las tablas que consultan.
    -- =====================================================================

    -- RF04: línea de tiempo del historial médico (sin tabla adicional).
    CREATE OR REPLACE VIEW vista_linea_tiempo AS
    SELECT va.mascota_id,
            va.fecha_administracion AS fecha,
            'vacuna'                AS tipo,
            vc.nombre_comercial     AS descripcion,
            va.id                   AS referencia_id
        FROM vacunas_aplicadas va
        JOIN vacunas_catalogo vc ON vc.id = va.vacuna_id
        WHERE va.activo = TRUE
    UNION ALL
    SELECT c.mascota_id, DATE(c.fecha_hora), 'cita',
            COALESCE(c.motivo, 'Cita veterinaria'), c.id
        FROM citas c
    UNION ALL
    SELECT t.mascota_id, t.fecha_inicio, 'tratamiento', m.nombre, t.id
        FROM tratamientos t
        JOIN medicamentos m ON m.id = t.medicamento_id
    UNION ALL
    SELECT n.mascota_id, DATE(n.created_at), 'nota', COALESCE(n.titulo, 'Nota'), n.id
        FROM notas n
        WHERE n.deleted_at IS NULL;

    -- RF02: permisos efectivos por rol. El backend lee esta vista al iniciar sesión.
    CREATE OR REPLACE VIEW vista_permisos_rol AS
    SELECT r.id AS rol_id, r.nombre AS rol, p.codigo AS permiso
        FROM roles_permisos rp
        JOIN roles r    ON r.id = rp.rol_id
        JOIN permisos p ON p.id = rp.permiso_id;

    -- RF10: KPIs por usuario propietario. El backend filtra con WHERE usuario_id = ?.
    CREATE OR REPLACE VIEW vista_dashboard_usuario AS
    SELECT u.id AS usuario_id,
        (SELECT COUNT(*) FROM mascotas m
        WHERE m.usuario_id = u.id AND m.deleted_at IS NULL) AS total_mascotas,

        (SELECT COUNT(*) FROM citas c
            JOIN mascotas m ON m.id = c.mascota_id
        WHERE m.usuario_id = u.id AND m.deleted_at IS NULL
            AND c.estado IN ('programada', 'confirmada')
            AND c.fecha_hora BETWEEN NOW() AND NOW() + INTERVAL 7 DAY) AS citas_proximas_7d,

        -- Vacuna pendiente: última aplicación de cada vacuna por mascota cuya
        -- próxima dosis vence en 30 días o ya venció.
        (SELECT COUNT(*) FROM vacunas_aplicadas va
            JOIN mascotas m ON m.id = va.mascota_id
        WHERE m.usuario_id = u.id AND m.deleted_at IS NULL AND va.activo = TRUE
            AND va.fecha_proxima_dosis <= CURDATE() + INTERVAL 30 DAY
            AND NOT EXISTS (
            SELECT 1 FROM vacunas_aplicadas v2
                WHERE v2.mascota_id = va.mascota_id
                AND v2.vacuna_id = va.vacuna_id
                AND v2.activo = TRUE
                AND v2.fecha_administracion > va.fecha_administracion)) AS vacunas_pendientes_30d,

        (SELECT COUNT(*) FROM vacunas_aplicadas va
            JOIN mascotas m ON m.id = va.mascota_id
        WHERE m.usuario_id = u.id AND m.deleted_at IS NULL AND va.activo = TRUE
            AND va.fecha_proxima_dosis < CURDATE()
            AND NOT EXISTS (
            SELECT 1 FROM vacunas_aplicadas v2
                WHERE v2.mascota_id = va.mascota_id
                AND v2.vacuna_id = va.vacuna_id
                AND v2.activo = TRUE
                AND v2.fecha_administracion > va.fecha_administracion)) AS vacunas_vencidas,

        (SELECT COUNT(*) FROM tratamientos t
            JOIN mascotas m ON m.id = t.mascota_id
        WHERE m.usuario_id = u.id AND m.deleted_at IS NULL
            AND t.estado = 'activo') AS tratamientos_activos,

        (SELECT COUNT(*) FROM alertas a
        WHERE a.usuario_id = u.id AND a.estado = 'pendiente') AS alertas_pendientes
    FROM usuarios u
    WHERE u.deleted_at IS NULL;

    -- RF10: gráfico de barras, mascotas por especie.
    CREATE OR REPLACE VIEW vista_dashboard_mascotas_especie AS
    SELECT m.usuario_id, e.nombre AS especie, COUNT(*) AS total
        FROM mascotas m
        JOIN especies e ON e.id = m.especie_id
        WHERE m.deleted_at IS NULL
        GROUP BY m.usuario_id, e.nombre;

    -- RF10: widget de próximas citas (lista).
    CREATE OR REPLACE VIEW vista_dashboard_citas_proximas AS
    SELECT m.usuario_id, c.id AS cita_id, m.nombre AS mascota,
            c.fecha_hora, c.estado, cl.nombre AS clinica
        FROM citas c
        JOIN mascotas m ON m.id = c.mascota_id AND m.deleted_at IS NULL
        LEFT JOIN clinicas cl ON cl.id = c.clinica_id
        WHERE c.estado IN ('programada', 'confirmada')
        AND c.fecha_hora >= NOW();

    -- RF10: panel global del administrador (requiere permiso dashboard.ver_global).
    CREATE OR REPLACE VIEW vista_dashboard_global AS
    SELECT
        (SELECT COUNT(*) FROM usuarios WHERE deleted_at IS NULL)              AS usuarios_activos,
        (SELECT COUNT(*) FROM mascotas WHERE deleted_at IS NULL)              AS mascotas_activas,
        (SELECT COUNT(*) FROM citas
        WHERE estado IN ('programada', 'confirmada')
            AND fecha_hora BETWEEN NOW() AND NOW() + INTERVAL 7 DAY)          AS citas_proximas_7d,
        (SELECT COUNT(*) FROM alertas WHERE estado = 'pendiente')             AS alertas_pendientes,
        (SELECT COUNT(*) FROM notificaciones_enviadas
        WHERE estado = 'fallida'
            AND created_at >= NOW() - INTERVAL 24 HOUR)                       AS notificaciones_fallidas_24h;

    -- =====================================================================
    -- 10. DATOS INICIALES
    -- =====================================================================
    BEGIN;

    INSERT INTO roles (nombre) VALUES ('Usuario'), ('Veterinario'), ('Administrador');

    INSERT INTO especies (nombre) VALUES ('Perro'), ('Gato');

    INSERT INTO canales_notificacion (codigo, nombre) VALUES
        ('correo', 'Correo electrónico'),
        ('sms', 'Mensaje de texto'),
        ('push', 'Notificación push'),
        ('plataforma', 'Notificación en la plataforma');

    INSERT INTO permisos (codigo, descripcion) VALUES
        ('perfil.editar_propio',           'Editar datos del propio perfil'),
        ('mascotas.gestionar_propias',     'Crear, editar y eliminar lógicamente mascotas propias'),
        ('mascotas.leer_todas',            'Consultar mascotas de cualquier usuario'),
        ('salud.gestionar_propia',         'Registrar vacunas, tratamientos y notas de mascotas propias'),
        ('salud.gestionar_pacientes',      'Registrar eventos médicos de pacientes'),
        ('salud.leer_todas',               'Solo lectura de datos médicos'),
        ('citas.gestionar_propias',        'Gestionar citas propias o de pacientes asignados'),
        ('notas.gestionar_propias',        'Gestionar notas de mascotas propias o de pacientes'),
        ('dashboard.ver_propio',           'Ver el dashboard del propio usuario'),
        ('dashboard.ver_global',           'Ver el panel global del sistema'),
        ('veterinario.editar_propio',      'Editar el perfil profesional propio'),
        ('veterinario.gestionar_perfiles', 'Crear, editar y eliminar perfiles de veterinarios'),
        ('clinicas.gestionar',             'Gestionar catálogo de clínicas'),
        ('catalogos.gestionar',            'Gestionar especies, razas, vacunas y medicamentos'),
        ('usuarios.gestionar',             'Administrar cuentas de usuario'),
        ('roles.asignar',                  'Asignar o revocar roles (nunca a sí mismo)'),
        ('auditoria.leer',                 'Consultar auditoría e historial de cambios');

    -- Usuario (dueño de mascotas)
    INSERT INTO roles_permisos (rol_id, permiso_id)
    SELECT r.id, p.id FROM roles r JOIN permisos p
        WHERE r.nombre = 'Usuario' AND p.codigo IN (
        'perfil.editar_propio', 'mascotas.gestionar_propias', 'salud.gestionar_propia',
        'citas.gestionar_propias', 'notas.gestionar_propias', 'dashboard.ver_propio');

    -- Veterinario (accede a historiales de sus pacientes)
    INSERT INTO roles_permisos (rol_id, permiso_id)
    SELECT r.id, p.id FROM roles r JOIN permisos p
        WHERE r.nombre = 'Veterinario' AND p.codigo IN (
        'perfil.editar_propio', 'veterinario.editar_propio', 'mascotas.leer_todas',
        'salud.gestionar_pacientes', 'citas.gestionar_propias', 'notas.gestionar_propias',
        'dashboard.ver_propio');

    -- Administrador: supervisión; lectura médica, sin escritura sobre salud
    INSERT INTO roles_permisos (rol_id, permiso_id)
    SELECT r.id, p.id FROM roles r JOIN permisos p
        WHERE r.nombre = 'Administrador' AND p.codigo IN (
        'perfil.editar_propio', 'mascotas.leer_todas', 'salud.leer_todas',
        'dashboard.ver_global', 'veterinario.gestionar_perfiles', 'clinicas.gestionar',
        'catalogos.gestionar', 'usuarios.gestionar', 'roles.asignar', 'auditoria.leer');

    COMMIT;

    SELECT COUNT(*) AS total_clinicas FROM clinicas;
    SELECT COUNT(*) AS total_usuarios FROM usuarios;
    SELECT COUNT(*) AS total_mascotas FROM mascotas;
    SELECT COUNT(*) AS total_citas FROM citas;

