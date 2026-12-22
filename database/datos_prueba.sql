-- ================================================================
-- PETCARE_DATOS_PRUEBA.sql
-- Datos de demostración para el esquema PetCare (MySQL 8.0+).
--
-- IMPORTANTE:
-- 1. Ejecutar DESPUÉS del script de creación completo de PetCare.
-- 2. El script de creación ya inserta roles, especies, canales,
--    permisos y roles_permisos. Aquí NO se duplican.
-- 3. Los IDs se especifican para que las relaciones sean predecibles.
-- 4. Pensado para una base recién creada/vacía en sus tablas operativas.
--    Si ya existen registros con estos IDs, no ejecutar sin revisar.
-- 5. Contraseñas son hashes ficticios de demostración: no permiten login.
-- ================================================================

USE pet_care;
SET time_zone = '+00:00';

START TRANSACTION;

-- ------------------------------------------------
-- 1. CATÁLOGOS COMPLEMENTARIOS
-- ------------------------------------------------

INSERT INTO clinicas
(id, nombre, direccion, telefono, correo, horario_atencion)
VALUES
(1,'Clínica Veterinaria Huellitas','Calle 35 # 18-20, Bucaramanga','6076001001','contacto@huellitas.test','Lunes a sábado 08:00-18:00'),
(2,'Centro Veterinario San Francisco','Carrera 27 # 42-15, Bucaramanga','6076001002','info@sanfrancisco.test','Lunes a viernes 08:00-17:00'),
(3,'Veterinaria Mundo Animal','Calle 45 # 20-30, Floridablanca','6076001003','citas@mundoanimal.test','Todos los días 09:00-19:00'),
(4,'Clínica Patitas','Carrera 10 # 8-40, Girón','6076001004','hola@patitas.test','Lunes a sábado 08:00-18:00'),
(5,'Hospital Veterinario del Parque','Calle 30 # 25-10, Bucaramanga','6076001005','servicio@hospitalparque.test','24 horas'),
(6,'Veterinaria Los Robles','Carrera 15 # 12-18, Piedecuesta','6076001006','agenda@losrobles.test','Lunes a sábado 08:00-17:00'),
(7,'Centro Animal La Quinta','Carrera 33 # 50-22, Bucaramanga','6076001007','contacto@laquinta.test','Lunes a viernes 07:30-18:00'),
(8,'Clínica VetVida','Calle 5 # 6-12, Floridablanca','6076001008','info@vetvida.test','Lunes a sábado 09:00-18:00'),
(9,'Veterinaria El Refugio','Carrera 8 # 20-16, Girón','6076001009','citas@refugio.test','Lunes a viernes 08:00-17:00'),
(10,'Centro Veterinario Campestre','Anillo Vial, Floridablanca','6076001010','agenda@campestre.test','Todos los días 08:00-20:00');

INSERT INTO razas (id, especie_id, nombre) VALUES
(1,1,'Labrador Retriever'),(2,1,'Golden Retriever'),(3,1,'Bulldog Francés'),
(4,1,'Criollo'),(5,1,'Pastor Alemán'),(6,2,'Persa'),(7,2,'Siamés'),
(8,2,'Maine Coon'),(9,2,'Criollo'),(10,2,'Angora');

INSERT INTO vacunas_catalogo
(id,nombre_comercial,nombre_generico,laboratorio,tipo,presentacion,dosis_por_envase,unidad,via_administracion,intervalo_refuerzo_dias,temperatura_almacenamiento,observaciones)
VALUES
(1,'Caniguard Puppy','Vacuna múltiple canina','VetLab','inactivada','Frasco 1 dosis',1,'ml','subcutanea',365,'2-8 °C','Uso veterinario.'),
(2,'Polivalente Canina','Vacuna polivalente','AnimalCare','atenuada','Frasco 1 dosis',1,'ml','subcutanea',365,'2-8 °C','Esquema según criterio veterinario.'),
(3,'Rabia Canina','Vacuna antirrábica','BioVet','inactivada','Frasco 1 dosis',1,'ml','intramuscular',365,'2-8 °C','Aplicar según normativa local.'),
(4,'Tos de Perrera','Vacuna bordetella','VetLab','inactivada','Frasco 1 dosis',1,'ml','otra',365,'2-8 °C','La vía se registra como otra en este catálogo.'),
(5,'Triple Felina','Vacuna triple felina','AnimalCare','atenuada','Frasco 1 dosis',1,'ml','subcutanea',365,'2-8 °C','Para felinos.'),
(6,'Rabia Felina','Vacuna antirrábica felina','BioVet','inactivada','Frasco 1 dosis',1,'ml','subcutanea',365,'2-8 °C','Para felinos.'),
(7,'Leucemia Felina','Vacuna FeLV','FelineLab','inactivada','Frasco 1 dosis',1,'ml','subcutanea',365,'2-8 °C','Evaluar previamente.'),
(8,'Parvovirus Canino','Vacuna parvovirus','VetLab','atenuada','Frasco 1 dosis',1,'ml','subcutanea',365,'2-8 °C','Para caninos.'),
(9,'Moquillo Canino','Vacuna distemper','AnimalCare','atenuada','Frasco 1 dosis',1,'ml','subcutanea',365,'2-8 °C','Para caninos.'),
(10,'Hepatitis Canina','Vacuna hepatitis','BioVet','atenuada','Frasco 1 dosis',1,'ml','subcutanea',365,'2-8 °C','Para caninos.');

-- Corregir vía del registro 4 al valor permitido por el CHECK ('otra').
UPDATE vacunas_catalogo SET via_administracion='otra' WHERE id=4;

INSERT INTO medicamentos (id,nombre,tipo,presentacion,concentracion,unidad) VALUES
(1,'Amoxicilina veterinaria','Antibiótico','Tabletas',250,'mg'),
(2,'Meloxicam veterinario','Antiinflamatorio','Suspensión',1.5,'mg'),
(3,'Cetirizina veterinaria','Antihistamínico','Tabletas',10,'mg'),
(4,'Metronidazol veterinario','Antibiótico','Tabletas',250,'mg'),
(5,'Omeprazol veterinario','Protector gástrico','Cápsulas',10,'mg'),
(6,'Prednisolona veterinaria','Corticosteroide','Tabletas',5,'mg'),
(7,'Enrofloxacina veterinaria','Antibiótico','Tabletas',50,'mg'),
(8,'Suplemento probiótico','Suplemento','Polvo',1,'g'),
(9,'Clorhexidina tópica','Antiséptico','Solución',2,'%'),
(10,'Lactulosa veterinaria','Laxante','Jarabe',3,'ml');

-- Reemplazar el décimo medicamento con una concentración numérica válida.
UPDATE medicamentos SET concentracion=3, unidad='g' WHERE id=10;

INSERT INTO etiquetas (id,nombre) VALUES
(1,'Control'),(2,'Vacunación'),(3,'Seguimiento'),(4,'Alimentación'),(5,'Peso'),
(6,'Recuperación'),(7,'Consulta'),(8,'Prevención'),(9,'Tratamiento'),(10,'Importante');

-- ------------------------------------------------
-- 2. USUARIOS: 10 propietarios, 10 veterinarios y 1 administrador
-- ------------------------------------------------

INSERT INTO usuarios
(id,rol_id,nombre_completo,correo,telefono,direccion,password_hash,correo_verificado,acepta_politica,fecha_consentimiento)
VALUES
(1,1,'Laura Gómez','laura.gomez@example.test','3001000001','Bucaramanga','DEMO_HASH_NO_VALIDO_001',TRUE,TRUE,'2026-01-10 10:00:00'),
(2,1,'Andrés Rodríguez','andres.rodriguez@example.test','3001000002','Floridablanca','DEMO_HASH_NO_VALIDO_002',TRUE,TRUE,'2026-01-11 10:00:00'),
(3,1,'Camila Pérez','camila.perez@example.test','3001000003','Girón','DEMO_HASH_NO_VALIDO_003',TRUE,TRUE,'2026-01-12 10:00:00'),
(4,1,'Daniela Martínez','daniela.martinez@example.test','3001000004','Piedecuesta','DEMO_HASH_NO_VALIDO_004',TRUE,TRUE,'2026-01-13 10:00:00'),
(5,1,'Santiago Torres','santiago.torres@example.test','3001000005','Bucaramanga','DEMO_HASH_NO_VALIDO_005',TRUE,TRUE,'2026-01-14 10:00:00'),
(6,1,'Valentina Rojas','valentina.rojas@example.test','3001000006','Floridablanca','DEMO_HASH_NO_VALIDO_006',TRUE,TRUE,'2026-01-15 10:00:00'),
(7,1,'Mateo Castro','mateo.castro@example.test','3001000007','Girón','DEMO_HASH_NO_VALIDO_007',TRUE,TRUE,'2026-01-16 10:00:00'),
(8,1,'Isabella Díaz','isabella.diaz@example.test','3001000008','Piedecuesta','DEMO_HASH_NO_VALIDO_008',TRUE,TRUE,'2026-01-17 10:00:00'),
(9,1,'Samuel Herrera','samuel.herrera@example.test','3001000009','Bucaramanga','DEMO_HASH_NO_VALIDO_009',TRUE,TRUE,'2026-01-18 10:00:00'),
(10,1,'Mariana Silva','mariana.silva@example.test','3001000010','Floridablanca','DEMO_HASH_NO_VALIDO_010',TRUE,TRUE,'2026-01-19 10:00:00'),
(11,2,'Dra. Natalia León','natalia.leon@example.test','3102000001','Bucaramanga','DEMO_HASH_NO_VALIDO_011',TRUE,TRUE,'2026-01-20 10:00:00'),
(12,2,'Dr. Felipe Vargas','felipe.vargas@example.test','3102000002','Floridablanca','DEMO_HASH_NO_VALIDO_012',TRUE,TRUE,'2026-01-20 10:00:00'),
(13,2,'Dra. Paula Rincón','paula.rincon@example.test','3102000003','Girón','DEMO_HASH_NO_VALIDO_013',TRUE,TRUE,'2026-01-20 10:00:00'),
(14,2,'Dr. Nicolás Peña','nicolas.pena@example.test','3102000004','Piedecuesta','DEMO_HASH_NO_VALIDO_014',TRUE,TRUE,'2026-01-20 10:00:00'),
(15,2,'Dra. Juliana Mora','juliana.mora@example.test','3102000005','Bucaramanga','DEMO_HASH_NO_VALIDO_015',TRUE,TRUE,'2026-01-20 10:00:00'),
(16,2,'Dr. Esteban Ruiz','esteban.ruiz@example.test','3102000006','Floridablanca','DEMO_HASH_NO_VALIDO_016',TRUE,TRUE,'2026-01-20 10:00:00'),
(17,2,'Dra. Sara Méndez','sara.mendez@example.test','3102000007','Girón','DEMO_HASH_NO_VALIDO_017',TRUE,TRUE,'2026-01-20 10:00:00'),
(18,2,'Dr. Tomás Acosta','tomas.acosta@example.test','3102000008','Piedecuesta','DEMO_HASH_NO_VALIDO_018',TRUE,TRUE,'2026-01-20 10:00:00'),
(19,2,'Dra. Elena Pardo','elena.pardo@example.test','3102000009','Bucaramanga','DEMO_HASH_NO_VALIDO_019',TRUE,TRUE,'2026-01-20 10:00:00'),
(20,2,'Dr. Martín Suárez','martin.suarez@example.test','3102000010','Floridablanca','DEMO_HASH_NO_VALIDO_020',TRUE,TRUE,'2026-01-20 10:00:00'),
(21,3,'Administrador PetCare','admin@example.test','3009000000','Bucaramanga','DEMO_HASH_NO_VALIDO_021',TRUE,TRUE,'2026-01-21 10:00:00');

INSERT INTO veterinarios
(id,usuario_id,clinica_id,es_independiente,especialidad,matricula_profesional,telefono_consultorio)
VALUES
(1,11,1,FALSE,'Medicina general','MP-DEMO-001','6076001001'),
(2,12,2,FALSE,'Dermatología','MP-DEMO-002','6076001002'),
(3,13,3,FALSE,'Medicina felina','MP-DEMO-003','6076001003'),
(4,14,4,FALSE,'Cirugía','MP-DEMO-004','6076001004'),
(5,15,5,FALSE,'Medicina interna','MP-DEMO-005','6076001005'),
(6,16,6,FALSE,'Odontología veterinaria','MP-DEMO-006','6076001006'),
(7,17,7,FALSE,'Nutrición animal','MP-DEMO-007','6076001007'),
(8,18,8,FALSE,'Medicina preventiva','MP-DEMO-008','6076001008'),
(9,19,9,FALSE,'Ortopedia','MP-DEMO-009','6076001009'),
(10,20,10,FALSE,'Urgencias','MP-DEMO-010','6076001010');

-- ------------------------------------------------
-- 3. MASCOTAS Y FOTOGRAFÍAS
-- ------------------------------------------------

INSERT INTO mascotas
(id,usuario_id,especie_id,raza_id,nombre,fecha_nacimiento,peso_kg,sexo,color,microchip)
VALUES
(1,1,1,1,'Max','2022-03-15',24.50,'macho','Dorado','PC-MICRO-0001'),
(2,2,1,2,'Luna','2021-07-20',22.30,'hembra','Crema','PC-MICRO-0002'),
(3,3,1,3,'Rocky','2023-01-08',12.40,'macho','Atigrado','PC-MICRO-0003'),
(4,4,1,4,'Toby','2020-11-02',15.00,'macho','Negro','PC-MICRO-0004'),
(5,5,1,5,'Nala','2022-09-11',27.10,'hembra','Café','PC-MICRO-0005'),
(6,6,2,6,'Mía','2021-05-05',4.20,'hembra','Blanco','PC-MICRO-0006'),
(7,7,2,7,'Simón','2022-12-17',4.80,'macho','Gris','PC-MICRO-0007'),
(8,8,2,8,'Oliver','2020-04-29',7.10,'macho','Marrón','PC-MICRO-0008'),
(9,9,2,9,'Coco','2023-06-14',3.90,'hembra','Tricolor','PC-MICRO-0009'),
(10,10,2,10,'Kira','2021-02-23',4.50,'hembra','Blanco','PC-MICRO-0010');

INSERT INTO mascota_fotos
(id,mascota_id,subida_por_usuario_id,url,mime_type,descripcion,orden)
VALUES
(1,1,1,'https://example.test/petcare/mascotas/max.jpg','image/jpeg','Fotografía principal de Max',1),
(2,2,2,'https://example.test/petcare/mascotas/luna.jpg','image/jpeg','Fotografía principal de Luna',1),
(3,3,3,'https://example.test/petcare/mascotas/rocky.jpg','image/jpeg','Fotografía principal de Rocky',1),
(4,4,4,'https://example.test/petcare/mascotas/toby.jpg','image/jpeg','Fotografía principal de Toby',1),
(5,5,5,'https://example.test/petcare/mascotas/nala.jpg','image/jpeg','Fotografía principal de Nala',1),
(6,6,6,'https://example.test/petcare/mascotas/mia.jpg','image/jpeg','Fotografía principal de Mía',1),
(7,7,7,'https://example.test/petcare/mascotas/simon.png','image/png','Fotografía principal de Simón',1),
(8,8,8,'https://example.test/petcare/mascotas/oliver.jpg','image/jpeg','Fotografía principal de Oliver',1),
(9,9,9,'https://example.test/petcare/mascotas/coco.png','image/png','Fotografía principal de Coco',1),
(10,10,10,'https://example.test/petcare/mascotas/kira.jpg','image/jpeg','Fotografía principal de Kira',1);

-- ------------------------------------------------
-- 4. INFORMACIÓN MÉDICA
-- ------------------------------------------------

INSERT INTO vacunas_aplicadas
(id,mascota_id,vacuna_id,veterinario_id,fecha_administracion,fecha_proxima_dosis,lote,activo)
VALUES
(1,1,1,1,'2026-01-10','2027-01-10','LOTE-CAN-001',TRUE),
(2,2,2,2,'2026-02-12','2027-02-12','LOTE-CAN-002',TRUE),
(3,3,3,3,'2026-03-14','2027-03-14','LOTE-CAN-003',TRUE),
(4,4,8,4,'2026-04-16','2027-04-16','LOTE-CAN-004',TRUE),
(5,5,9,5,'2026-05-18','2027-05-18','LOTE-CAN-005',TRUE),
(6,6,5,6,'2026-01-20','2027-01-20','LOTE-FEL-006',TRUE),
(7,7,6,7,'2026-02-22','2027-02-22','LOTE-FEL-007',TRUE),
(8,8,7,8,'2026-03-24','2027-03-24','LOTE-FEL-008',TRUE),
(9,9,5,9,'2026-04-26','2027-04-26','LOTE-FEL-009',TRUE),
(10,10,6,10,'2026-05-28','2027-05-28','LOTE-FEL-010',TRUE);

INSERT INTO tratamientos
(id,mascota_id,medicamento_id,veterinario_id,dosis_cantidad,dosis_unidad,frecuencia_horas,duracion_dias,fecha_inicio,fecha_fin,estado)
VALUES
(1,1,1,1,1,'tableta',12,7,'2026-12-01','2026-12-08','completado'),
(2,2,2,2,0.5,'ml',24,5,'2026-12-02','2026-12-07','completado'),
(3,3,3,3,1,'tableta',24,5,'2026-12-03','2026-12-08','completado'),
(4,4,4,4,1,'tableta',12,7,'2026-12-04','2026-12-11','completado'),
(5,5,5,5,1,'capsula',24,10,'2026-12-05','2026-12-15','completado'),
(6,6,6,6,0.5,'tableta',24,5,'2026-12-16',NULL,'activo'),
(7,7,7,7,1,'tableta',12,7,'2026-12-17',NULL,'activo'),
(8,8,8,8,1,'gramo',24,10,'2026-12-18',NULL,'activo'),
(9,9,9,9,1,'ml',12,7,'2026-12-19',NULL,'activo'),
(10,10,10,10,2,'ml',24,5,'2026-12-20',NULL,'activo');

INSERT INTO citas
(id,mascota_id,veterinario_id,clinica_id,fecha_hora,motivo,estado,recordatorio_24h,recordatorio_1h)
VALUES
(1,1,1,1,'2027-01-05 09:00:00','Control general','programada',TRUE,TRUE),
(2,2,2,2,'2027-01-06 10:00:00','Revisión dermatológica','confirmada',TRUE,TRUE),
(3,3,3,3,'2027-01-07 11:00:00','Control de peso','programada',TRUE,TRUE),
(4,4,4,4,'2027-01-08 09:30:00','Valoración prequirúrgica','programada',TRUE,TRUE),
(5,5,5,5,'2027-01-09 14:00:00','Medicina interna','confirmada',TRUE,TRUE),
(6,6,6,6,'2027-01-10 15:00:00','Limpieza dental','programada',TRUE,TRUE),
(7,7,7,7,'2027-01-11 08:30:00','Asesoría nutricional','programada',TRUE,TRUE),
(8,8,8,8,'2027-01-12 10:30:00','Vacunación preventiva','confirmada',TRUE,TRUE),
(9,9,9,9,'2027-01-13 13:00:00','Revisión de movilidad','programada',TRUE,TRUE),
(10,10,10,10,'2027-01-14 16:00:00','Control general','programada',TRUE,TRUE);

INSERT INTO notas
(id,mascota_id,autor_usuario_id,tratamiento_id,titulo,contenido,archivada)
VALUES
(1,1,11,1,'Control de Max','La mascota presentó buena respuesta al tratamiento. Se recomienda continuar con controles preventivos.',FALSE),
(2,2,12,2,'Revisión de Luna','Se observa mejoría en la piel. Mantener seguimiento y evitar cambios bruscos de alimentación.',FALSE),
(3,3,13,3,'Seguimiento de Rocky','Se revisaron signos generales y se indicó completar el manejo formulado.',FALSE),
(4,4,14,4,'Valoración de Toby','Paciente estable. Se deja registro para control posterior.',FALSE),
(5,5,15,5,'Control de Nala','Evolución favorable. Se recomienda revisión al finalizar el tratamiento.',FALSE),
(6,6,16,6,'Consulta de Mía','Se entregan recomendaciones de administración y observación de posibles reacciones.',FALSE),
(7,7,17,7,'Seguimiento de Simón','Se revisa condición corporal y se recomiendan porciones controladas.',FALSE),
(8,8,18,8,'Control de Oliver','Se registra evolución y se programa nueva valoración.',FALSE),
(9,9,19,9,'Consulta de Coco','Se recomienda mantener limpieza del área afectada y asistir al control.',FALSE),
(10,10,20,10,'Revisión de Kira','Paciente estable. Continuar el plan indicado y registrar cualquier cambio.',FALSE);

INSERT INTO notas_adjuntos
(id,nota_id,url,mime_type,nombre_original)
VALUES
(1,1,'https://example.test/petcare/notas/1.pdf','application/pdf','control_max.pdf'),
(2,2,'https://example.test/petcare/notas/2.jpg','image/jpeg','revision_luna.jpg'),
(3,3,'https://example.test/petcare/notas/3.pdf','application/pdf','seguimiento_rocky.pdf'),
(4,4,'https://example.test/petcare/notas/4.png','image/png','valoracion_toby.png'),
(5,5,'https://example.test/petcare/notas/5.pdf','application/pdf','control_nala.pdf'),
(6,6,'https://example.test/petcare/notas/6.jpg','image/jpeg','consulta_mia.jpg'),
(7,7,'https://example.test/petcare/notas/7.pdf','application/pdf','seguimiento_simon.pdf'),
(8,8,'https://example.test/petcare/notas/8.png','image/png','control_oliver.png'),
(9,9,'https://example.test/petcare/notas/9.pdf','application/pdf','consulta_coco.pdf'),
(10,10,'https://example.test/petcare/notas/10.jpg','image/jpeg','revision_kira.jpg');

INSERT INTO notas_etiquetas (nota_id,etiqueta_id) VALUES
(1,1),(2,2),(3,3),(4,7),(5,6),(6,8),(7,4),(8,5),(9,9),(10,10);

-- ------------------------------------------------
-- 5. ALERTAS Y NOTIFICACIONES
-- Cada alerta tiene exactamente un registro de origen.
-- ------------------------------------------------

INSERT INTO alertas
(id,usuario_id,tipo,vacuna_aplicada_id,cita_id,tratamiento_id,sesion_id,fecha_programada,estado)
VALUES
(1,1,'vacuna',1,NULL,NULL,NULL,'2027-01-09 09:00:00','pendiente'),
(2,2,'cita',NULL,2,NULL,NULL,'2027-01-05 10:00:00','pendiente'),
(3,3,'dosis',NULL,NULL,3,NULL,'2026-12-23 08:00:00','pendiente'),
(4,4,'cita',NULL,4,NULL,NULL,'2027-01-07 09:30:00','pendiente'),
(5,5,'vacuna',5,NULL,NULL,NULL,'2027-05-17 14:00:00','pendiente'),
(6,6,'dosis',NULL,NULL,6,NULL,'2026-12-23 08:00:00','pendiente'),
(7,7,'cita',NULL,7,NULL,NULL,'2027-01-10 08:30:00','pendiente'),
(8,8,'vacuna',8,NULL,NULL,NULL,'2027-03-23 10:00:00','pendiente'),
(9,9,'cita',NULL,9,NULL,NULL,'2027-01-12 13:00:00','pendiente'),
(10,10,'dosis',NULL,NULL,10,NULL,'2026-12-23 08:00:00','pendiente');

INSERT INTO notificaciones_enviadas
(id,alerta_id,canal_id,intento,destinatario,estado,codigo_proveedor,mensaje_error,enviada_en)
VALUES
(1,1,1,1,'laura.gomez@example.test','enviada','DEMO-ENV-001',NULL,'2026-12-20 09:00:00'),
(2,2,2,1,'3001000002','enviada','DEMO-ENV-002',NULL,'2026-12-20 09:05:00'),
(3,3,3,1,'usuario-3-device','en_cola',NULL,NULL,NULL),
(4,4,4,1,'usuario-4','enviada','DEMO-ENV-004',NULL,'2026-12-20 09:15:00'),
(5,5,1,1,'santiago.torres@example.test','fallida','DEMO-ENV-005','Servicio de correo de prueba no disponible',NULL),
(6,6,2,1,'3001000006','enviada','DEMO-ENV-006',NULL,'2026-12-20 09:25:00'),
(7,7,3,1,'usuario-7-device','en_cola',NULL,NULL,NULL),
(8,8,4,1,'usuario-8','enviada','DEMO-ENV-008',NULL,'2026-12-20 09:35:00'),
(9,9,1,1,'samuel.herrera@example.test','rebotada','DEMO-ENV-009','Dirección de prueba no disponible',NULL),
(10,10,2,1,'3001000010','enviada','DEMO-ENV-010',NULL,'2026-12-20 09:45:00');

-- ------------------------------------------------
-- 6. AUDITORÍA E HISTORIAL
-- Son datos de demostración insertados directamente. En operación
-- real deben ser generados por los procesos de la aplicación/triggers.
-- ------------------------------------------------

INSERT INTO auditoria (id,usuario_id,accion,tabla_afectada,registro_id,fecha) VALUES
(1,1,'login','usuarios',1,'2026-12-20 08:00:00.000'),
(2,2,'login','usuarios',2,'2026-12-20 08:10:00.000'),
(3,3,'codigo_verificado','usuarios',3,'2026-12-20 08:20:00.000'),
(4,4,'login','usuarios',4,'2026-12-20 08:30:00.000'),
(5,5,'login_fallido','usuarios',5,'2026-12-20 08:40:00.000'),
(6,6,'logout','usuarios',6,'2026-12-20 08:50:00.000'),
(7,7,'login','usuarios',7,'2026-12-20 09:00:00.000'),
(8,8,'cambio_correo','usuarios',8,'2026-12-20 09:10:00.000'),
(9,9,'codigo_enviado','usuarios',9,'2026-12-20 09:20:00.000'),
(10,21,'login','usuarios',21,'2026-12-20 09:30:00.000');

INSERT INTO historial_cambios
(id,tabla_afectada,registro_id,accion,usuario_id,valores_anteriores,valores_nuevos,created_at)
VALUES
(1,'mascotas',1,'insert',1,NULL,JSON_OBJECT('nombre','Max','especie_id',1), '2026-12-20 10:00:00.000'),
(2,'mascotas',2,'insert',2,NULL,JSON_OBJECT('nombre','Luna','especie_id',1), '2026-12-20 10:01:00.000'),
(3,'mascotas',3,'insert',3,NULL,JSON_OBJECT('nombre','Rocky','especie_id',1), '2026-12-20 10:02:00.000'),
(4,'mascotas',4,'insert',4,NULL,JSON_OBJECT('nombre','Toby','especie_id',1), '2026-12-20 10:03:00.000'),
(5,'mascotas',5,'insert',5,NULL,JSON_OBJECT('nombre','Nala','especie_id',1), '2026-12-20 10:04:00.000'),
(6,'mascotas',6,'insert',6,NULL,JSON_OBJECT('nombre','Mía','especie_id',2), '2026-12-20 10:05:00.000'),
(7,'mascotas',7,'insert',7,NULL,JSON_OBJECT('nombre','Simón','especie_id',2), '2026-12-20 10:06:00.000'),
(8,'mascotas',8,'insert',8,NULL,JSON_OBJECT('nombre','Oliver','especie_id',2), '2026-12-20 10:07:00.000'),
(9,'mascotas',9,'insert',9,NULL,JSON_OBJECT('nombre','Coco','especie_id',2), '2026-12-20 10:08:00.000'),
(10,'mascotas',10,'insert',10,NULL,JSON_OBJECT('nombre','Kira','especie_id',2), '2026-12-20 10:09:00.000');

COMMIT;

-- ------------------------------------------------
-- 7. COMPROBACIÓN RÁPIDA DE REGISTROS
-- ------------------------------------------------
SELECT 'usuarios' AS tabla, COUNT(*) AS registros FROM usuarios
UNION ALL SELECT 'clinicas', COUNT(*) FROM clinicas
UNION ALL SELECT 'razas', COUNT(*) FROM razas
UNION ALL SELECT 'vacunas_catalogo', COUNT(*) FROM vacunas_catalogo
UNION ALL SELECT 'medicamentos', COUNT(*) FROM medicamentos
UNION ALL SELECT 'etiquetas', COUNT(*) FROM etiquetas
UNION ALL SELECT 'veterinarios', COUNT(*) FROM veterinarios
UNION ALL SELECT 'mascotas', COUNT(*) FROM mascotas
UNION ALL SELECT 'mascota_fotos', COUNT(*) FROM mascota_fotos
UNION ALL SELECT 'vacunas_aplicadas', COUNT(*) FROM vacunas_aplicadas
UNION ALL SELECT 'tratamientos', COUNT(*) FROM tratamientos
UNION ALL SELECT 'citas', COUNT(*) FROM citas
UNION ALL SELECT 'notas', COUNT(*) FROM notas
UNION ALL SELECT 'notas_adjuntos', COUNT(*) FROM notas_adjuntos
UNION ALL SELECT 'alertas', COUNT(*) FROM alertas
UNION ALL SELECT 'notificaciones_enviadas', COUNT(*) FROM notificaciones_enviadas
UNION ALL SELECT 'auditoria', COUNT(*) FROM auditoria
UNION ALL SELECT 'historial_cambios', COUNT(*) FROM historial_cambios;

