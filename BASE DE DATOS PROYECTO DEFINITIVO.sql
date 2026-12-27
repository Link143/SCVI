USE master;
GO

-- 1. Reiniciar base de datos
IF DB_ID('SCVI_DB') IS NOT NULL
BEGIN
    ALTER DATABASE SCVI_DB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE SCVI_DB;
END
GO

CREATE DATABASE SCVI_DB;
GO
USE SCVI_DB;
GO

-- ============================================================================
-- 2. TABLAS DEL SISTEMA
-- ============================================================================

CREATE TABLE dbo.Usuario (
    idUsuario INT NOT NULL PRIMARY KEY,
    nombres VARCHAR(50) NOT NULL,
    apellidoP VARCHAR(50) NOT NULL,
    apellidoM VARCHAR(50) NULL,
    contrasena VARCHAR(255) NOT NULL
);
GO

CREATE TABLE dbo.Coordinacion (
    idCoordinacion INT NOT NULL IDENTITY(1,1) PRIMARY KEY,
    usuario_id INT NOT NULL UNIQUE,
    FOREIGN KEY (usuario_id) REFERENCES dbo.Usuario(idUsuario)
);
GO

CREATE TABLE dbo.Docente (
    idDocente INT NOT NULL IDENTITY(1,1) PRIMARY KEY,
    academia VARCHAR(50) NOT NULL,
    usuario_id INT NOT NULL UNIQUE,
    FOREIGN KEY (usuario_id) REFERENCES dbo.Usuario(idUsuario),
    CONSTRAINT CK_Academia CHECK (academia IN (
        'Sistemas y Computacion',
        'Ciencias Basicas',
        'Ingenieria Electrica y Electronica',
        'Ciencias Economico Administrativas',
        'Ingenieria Industrial'
    ))
);
GO

CREATE TABLE dbo.Alumno (
    idAlumno INT NOT NULL PRIMARY KEY,
    nss VARCHAR(11) NOT NULL UNIQUE,
    carrera VARCHAR(20) NOT NULL,
    grupo VARCHAR(20) NOT NULL,
    semestre INT NOT NULL,
    usuario_id INT NOT NULL UNIQUE,
    FOREIGN KEY (usuario_id) REFERENCES dbo.Usuario(idUsuario),
    CONSTRAINT CH_Alumno_NSS CHECK (LEN(nss) = 11 AND nss NOT LIKE '%[^0-9]%'),
    CONSTRAINT CK_Alumno_Semestre CHECK (semestre BETWEEN 1 AND 12),
    CONSTRAINT CK_Carrera CHECK (carrera IN ('ISC', 'IGE', 'II', 'IE', 'CP', 'IM'))
);
GO

CREATE TABLE dbo.Transporte (
    idTransporte INT NOT NULL IDENTITY(1,1) PRIMARY KEY,
    nombre_chofer VARCHAR(50) NOT NULL,
    capacidad INT NOT NULL,
    coordinacion_id INT NOT NULL,
    FOREIGN KEY (coordinacion_id) REFERENCES dbo.Coordinacion(idCoordinacion),
    CONSTRAINT CH_Transporte_Capacidad CHECK (capacidad > 0)
);
GO

CREATE TABLE dbo.Empresa (
    idEmpresa INT NOT NULL IDENTITY(1,1) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    calle VARCHAR(50) NOT NULL,
    colonia VARCHAR(50) NOT NULL,
    numeroExt INT NULL,
    correo_electronico VARCHAR(100) NOT NULL,
    CONSTRAINT CH_Empresa_Correo CHECK (correo_electronico LIKE '%_@_%._%'),
    CONSTRAINT CH_Empresa_Numero CHECK (numeroExt > 0)
);
GO

CREATE TABLE dbo.Periodo (
    idPeriodo INT NOT NULL IDENTITY(1,1) PRIMARY KEY,
    fecha_inicio DATE NOT NULL,
    fecha_finalizacion DATE NOT NULL,
    CONSTRAINT CK_Periodo_Fechas CHECK (fecha_inicio <= fecha_finalizacion)
);
GO

CREATE TABLE dbo.Materia (
    idMateria INT NOT NULL IDENTITY(1,1) PRIMARY KEY,
    nombreMateria VARCHAR(100) NOT NULL,
    CONSTRAINT CK_NombreMateria CHECK (LEN(TRIM(nombreMateria)) > 0)
);
GO

CREATE TABLE dbo.Visita (
    idVisita INT NOT NULL IDENTITY(1,1) PRIMARY KEY,
    hora TIME NOT NULL,
    proposito VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL CONSTRAINT DF_Visita_Estado DEFAULT 'Pendiente',
    fecha DATE NOT NULL,
    docente_id INT NOT NULL,
    empresa_id INT NOT NULL,
    coordinacion_id INT NULL,
    periodo_id INT NOT NULL,
    materia_id INT NOT NULL,
    transporte_id INT NULL,
    carrera VARCHAR(20) NULL,
    grupo VARCHAR(20) NULL,
    semestre INT NULL,
    formulario_activo BIT NOT NULL CONSTRAINT DF_Visita_Formulario DEFAULT 0,
    RutaReporteGeneral VARCHAR(255) NULL,
    

    FOREIGN KEY (docente_id) REFERENCES dbo.Docente(idDocente),
    FOREIGN KEY (empresa_id) REFERENCES dbo.Empresa(idEmpresa),
    FOREIGN KEY (coordinacion_id) REFERENCES dbo.Coordinacion(idCoordinacion),
    FOREIGN KEY (periodo_id) REFERENCES dbo.Periodo(idPeriodo),
    FOREIGN KEY (materia_id) REFERENCES dbo.Materia(idMateria),
    FOREIGN KEY (transporte_id) REFERENCES dbo.Transporte(idTransporte),

    CONSTRAINT CK_Visita_Estado CHECK (estado IN ('Pendiente', 'Aceptada', 'Rechazada', 'Reprogramacion', 'Concluida')),
    CONSTRAINT CK_Hora_Visita CHECK (hora BETWEEN '08:00:00' AND '16:00:00')
);
GO

CREATE TABLE dbo.Alumno_Visita (
    alumno_id INT NOT NULL,
    visita_id INT NOT NULL,
    asistio BIT NOT NULL CONSTRAINT DF_AlumnoVisita_Asistio DEFAULT 0,
    reporte_completado BIT NOT NULL CONSTRAINT DF_AlumnoVisita_ReporteCompletado DEFAULT 0,
    PRIMARY KEY (alumno_id, visita_id),
    FOREIGN KEY (alumno_id) REFERENCES dbo.Alumno(idAlumno),
    FOREIGN KEY (visita_id) REFERENCES dbo.Visita(idVisita) ON DELETE CASCADE
);
GO

CREATE TABLE dbo.Alumno_Materia (
    alumno_id INT NOT NULL,
    materia_id INT NOT NULL,
    PRIMARY KEY (alumno_id, materia_id),
    FOREIGN KEY (alumno_id) REFERENCES dbo.Alumno(idAlumno),
    FOREIGN KEY (materia_id) REFERENCES dbo.Materia(idMateria)
);
GO

-- ============================================================================
-- 3. VISTAS
-- ============================================================================

CREATE OR ALTER VIEW dbo.vista_CatalogoMaterias AS
SELECT idMateria, nombreMateria FROM dbo.Materia;
GO

CREATE OR ALTER VIEW dbo.vista_docente AS
SELECT D.idDocente, U.nombres, U.apellidoP, U.apellidoM, D.academia
FROM dbo.Docente D INNER JOIN dbo.Usuario U ON D.usuario_id = U.idUsuario;
GO

CREATE OR ALTER VIEW dbo.vista_docente_alumnos AS
SELECT V.idVisita, V.docente_id, A.idAlumno, U.nombres, U.apellidoP, U.apellidoM, A.nss, A.carrera, A.grupo, A.semestre, AV.asistio
FROM dbo.Alumno A
INNER JOIN dbo.Usuario U ON A.usuario_id = U.idUsuario
INNER JOIN dbo.Alumno_Visita AV ON A.idAlumno = AV.alumno_id
INNER JOIN dbo.Visita V ON AV.visita_id = V.idVisita;
GO

CREATE OR ALTER VIEW dbo.vista_alumno AS
SELECT A.idAlumno, U.nombres, U.apellidoP, U.apellidoM, A.nss, A.carrera, A.grupo, A.semestre
FROM dbo.Alumno A INNER JOIN dbo.Usuario U ON A.usuario_id = U.idUsuario;
GO

CREATE OR ALTER VIEW dbo.vista_docente_visitas AS
SELECT V.idVisita, V.fecha, V.hora, V.proposito, V.estado, V.docente_id, E.nombre AS empresa, M.nombreMateria AS materia,
U.nombres AS docente_nombres, U.apellidoP AS docente_apellidoP
FROM dbo.Visita V
INNER JOIN dbo.Empresa E ON V.empresa_id = E.idEmpresa
INNER JOIN dbo.Materia M ON V.materia_id = M.idMateria
INNER JOIN dbo.Docente D ON V.docente_id = D.idDocente
INNER JOIN dbo.Usuario U ON D.usuario_id = U.idUsuario;
GO

CREATE OR ALTER VIEW dbo.vista_alumno_visitas AS
SELECT V.idVisita, V.fecha, V.hora, V.proposito, V.estado, E.nombre AS empresa, M.nombreMateria AS materia,
A.idAlumno, U.nombres, U.apellidoP, AV.asistio, AV.reporte_completado
FROM dbo.Visita V
INNER JOIN dbo.Empresa E ON V.empresa_id = E.idEmpresa
INNER JOIN dbo.Materia M ON V.materia_id = M.idMateria
INNER JOIN dbo.Alumno_Visita AV ON V.idVisita = AV.visita_id
INNER JOIN dbo.Alumno A ON AV.alumno_id = A.idAlumno
INNER JOIN dbo.Usuario U ON A.usuario_id = U.idUsuario;
GO

-- ============================================================================
-- 4. STORED PROCEDURES
-- ============================================================================

CREATE OR ALTER PROCEDURE dbo.sp_Login
    @IdUsuario INT, @Contrasena VARCHAR(255),
    @RegistrarDocente BIT = 0, @Nombres VARCHAR(50) = NULL,
    @ApellidoP VARCHAR(50) = NULL, @ApellidoM VARCHAR(50) = NULL,
    @NuevaContrasena VARCHAR(255) = NULL, @Academia VARCHAR(50) = NULL
AS
BEGIN
    SET NOCOUNT ON; SET XACT_ABORT ON;
    DECLARE @NuevoIdUsuario INT;

    BEGIN TRY
        IF @IdUsuario IS NULL OR @IdUsuario <= 0 THROW 50001, 'Identificador incorrecto.', 1;
        IF @Contrasena IS NULL OR LTRIM(RTRIM(@Contrasena)) = '' THROW 50002, 'Contraseña no valida.', 1;
        
        IF NOT EXISTS (SELECT 1 FROM dbo.Usuario WHERE idUsuario = @IdUsuario AND contrasena = @Contrasena)
            THROW 50003, 'Datos de acceso incorrectos.', 1;

        IF @RegistrarDocente = 1
        BEGIN
            BEGIN TRANSACTION;
            IF NOT EXISTS (SELECT 1 FROM dbo.Coordinacion C INNER JOIN dbo.Usuario U ON C.usuario_id = U.idUsuario WHERE U.idUsuario = @IdUsuario)
                THROW 50004, 'No tiene permiso para registrar docentes.', 1;

            SELECT @NuevoIdUsuario = ISNULL(MAX(idUsuario), 0) + 1 FROM dbo.Usuario;

            INSERT INTO dbo.Usuario (idUsuario, nombres, apellidoP, apellidoM, contrasena)
            VALUES (@NuevoIdUsuario, @Nombres, @ApellidoP, @ApellidoM, @NuevaContrasena);

            INSERT INTO dbo.Docente (academia, usuario_id) VALUES (@Academia, @NuevoIdUsuario);
            COMMIT TRANSACTION;
            PRINT 'Docente registrado correctamente.';
        END
        ELSE
        BEGIN
            SELECT 
                U.idUsuario, U.nombres, U.apellidoP, U.apellidoM,
                CASE WHEN A.idAlumno IS NOT NULL THEN 'Alumno' WHEN D.idDocente IS NOT NULL THEN 'Docente' WHEN C.idCoordinacion IS NOT NULL THEN 'Coordinacion' END AS Rol,
                A.idAlumno, A.nss, A.carrera, A.semestre, A.grupo,
                D.idDocente, D.academia,
                C.idCoordinacion
            FROM dbo.Usuario U
            LEFT JOIN dbo.Alumno A ON U.idUsuario = A.usuario_id
            LEFT JOIN dbo.Docente D ON U.idUsuario = D.usuario_id
            LEFT JOIN dbo.Coordinacion C ON U.idUsuario = C.usuario_id
            WHERE U.idUsuario = @IdUsuario AND U.contrasena = @Contrasena
              AND (A.idAlumno IS NOT NULL OR D.idDocente IS NOT NULL OR C.idCoordinacion IS NOT NULL);
        END;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_LoginAlumno @IdUsuario INT, @Contrasena VARCHAR(255) AS
BEGIN
    SET NOCOUNT ON;
    EXEC dbo.sp_Login @IdUsuario = @IdUsuario, @Contrasena = @Contrasena;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_CrearVisita
    @fecha DATE, @hora TIME, @proposito VARCHAR(255),
    @idDocente INT, @idEmpresa INT, @idMateria INT, @idPeriodo INT,
    @carrera VARCHAR(20), @grupo VARCHAR(20), @semestre INT
AS
BEGIN
    SET NOCOUNT ON;
    INSERT INTO dbo.Visita (fecha, hora, proposito, estado, docente_id, empresa_id, materia_id, periodo_id, carrera, grupo, semestre)
    VALUES (@fecha, @hora, @proposito, 'Pendiente', @idDocente, @idEmpresa, @idMateria, @idPeriodo, @carrera, @grupo, @semestre);
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_ListarVisitas
AS
BEGIN
    SET NOCOUNT ON;
    SELECT V.idVisita, E.nombre AS Empresa, U.nombres + ' ' + U.apellidoP AS Docente, M.nombreMateria AS Materia,
    V.fecha, V.hora, V.estado, V.proposito
    FROM dbo.Visita V
    INNER JOIN dbo.Empresa E ON V.empresa_id = E.idEmpresa
    INNER JOIN dbo.Docente D ON V.docente_id = D.idDocente
    INNER JOIN dbo.Usuario U ON D.usuario_id = U.idUsuario
    INNER JOIN dbo.Materia M ON V.materia_id = M.idMateria
    ORDER BY V.fecha DESC;
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_BuscarEmpresa @IdEmpresa INT AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (SELECT 1 FROM dbo.Empresa WHERE idEmpresa = @IdEmpresa)
        SELECT idEmpresa, nombre, correo_electronico, calle, colonia, numeroExt FROM dbo.Empresa WHERE idEmpresa = @IdEmpresa;
    ELSE PRINT 'Error: la empresa no existe.';
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_RegistrarAlumno
    @NSS VARCHAR(11), @Carrera VARCHAR(20), @Grupo VARCHAR(20), @Semestre INT, @Usuario_id INT
AS
BEGIN
    SET NOCOUNT ON;
    BEGIN TRY
        IF NOT EXISTS (SELECT 1 FROM dbo.Usuario WHERE idUsuario = @Usuario_id) THROW 50001, 'El usuario no existe.', 1;
        IF EXISTS (SELECT 1 FROM dbo.Alumno WHERE usuario_id = @Usuario_id) THROW 50002, 'El identificador ya existe.', 1;
        IF @NSS IS NULL OR LEN(@NSS) <> 11 OR @NSS LIKE '%[^0-9]%' THROW 50003, 'El NSS debe contener 11 digitos.', 1;
        IF EXISTS (SELECT 1 FROM dbo.Alumno WHERE nss = @NSS) THROW 50004, 'El NSS ya se encuentra registrado.', 1;
        IF @Carrera IS NULL OR LTRIM(RTRIM(@Carrera)) = '' THROW 50005, 'La carrera no puede estar vacia.', 1;
        IF @Grupo IS NULL OR LTRIM(RTRIM(@Grupo)) = '' THROW 50006, 'El grupo no puede estar vacio.', 1;
        IF @Semestre IS NULL OR @Semestre NOT BETWEEN 1 AND 12 THROW 50007, 'El semestre debe estar entre 1 y 12.', 1;

        INSERT INTO dbo.Alumno (idAlumno, nss, carrera, grupo, semestre, usuario_id)
        VALUES (@Usuario_id, @NSS, @Carrera, @Grupo, @Semestre, @Usuario_id);
        PRINT 'Alumno registrado correctamente.';
    END TRY
    BEGIN CATCH
        PRINT 'Error: ' + ERROR_MESSAGE();
    END CATCH
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_ActualizarFechaVisita @IdPeriodo INT, @FechaInicio DATE, @FechaFinalizacion DATE AS
BEGIN
    SET NOCOUNT ON; SET XACT_ABORT ON;
    BEGIN TRY
        BEGIN TRANSACTION;
        IF NOT EXISTS (SELECT 1 FROM dbo.Periodo WHERE idPeriodo = @IdPeriodo) THROW 50001, 'El periodo no existe.', 1;
        IF @FechaInicio IS NULL OR @FechaFinalizacion IS NULL OR @FechaInicio > @FechaFinalizacion THROW 50002, 'Fechas incorrectas.', 1;
        UPDATE dbo.Periodo SET fecha_inicio = @FechaInicio, fecha_finalizacion = @FechaFinalizacion WHERE idPeriodo = @IdPeriodo;
        COMMIT TRANSACTION;
        PRINT 'Periodo actualizado correctamente.';
    END TRY
    BEGIN CATCH IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION; PRINT 'Error: ' + ERROR_MESSAGE(); END CATCH
END;
GO

CREATE OR ALTER PROCEDURE dbo.sp_ContarVisitas @Estado VARCHAR(20), @TotalVisitas INT OUTPUT AS
BEGIN
    SET NOCOUNT ON;
    SELECT @TotalVisitas = COUNT(*) FROM dbo.Visita WHERE estado = @Estado;
END;
GO

-- ============================================================================
-- 5. TRIGGERS
-- ============================================================================

CREATE OR ALTER TRIGGER dbo.tr_ValidarEstadoVisita
ON dbo.Visita AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (SELECT 1 FROM inserted WHERE estado <> 'Pendiente')
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50001, 'Las visitas deben registrarse como pendientes.', 1;
    END;
END;
GO

CREATE OR ALTER TRIGGER dbo.tr_ValidarCambioEstado
ON dbo.Visita AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF UPDATE(estado)
    BEGIN
        IF EXISTS (
            SELECT 1 FROM inserted AS i INNER JOIN deleted AS d ON i.idVisita = d.idVisita
            WHERE i.estado <> d.estado AND d.estado IN ('Concluida', 'Rechazada')
        )
        BEGIN
            ROLLBACK TRANSACTION;
            THROW 50002, 'No se puede modificar el estado de una visita concluida o rechazada.', 1;
        END;
    END;
END;
GO

CREATE OR ALTER TRIGGER dbo.tr_ValidarEliminacionVisita
ON dbo.Visita AFTER DELETE
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (SELECT 1 FROM deleted AS d WHERE d.estado IN ('Aceptada', 'Concluida'))
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50003, 'No se permite eliminar visitas aceptadas o concluidas.', 1;
    END;
END;
GO

-- ============================================================================
-- 6. LOGINS, USUARIOS Y ROLES
-- ============================================================================

IF SUSER_ID('login_coordinacion') IS NOT NULL DROP LOGIN login_coordinacion;
IF SUSER_ID('login_docente') IS NOT NULL DROP LOGIN login_docente;
IF SUSER_ID('login_alumno') IS NOT NULL DROP LOGIN login_alumno;
GO

CREATE LOGIN login_coordinacion WITH PASSWORD = 'CoordinacionP1#';
CREATE LOGIN login_docente WITH PASSWORD = 'DocenteP1#';
CREATE LOGIN login_alumno WITH PASSWORD = 'AlumnoP1#';
GO

CREATE USER usuario_coordinacion FOR LOGIN login_coordinacion;
CREATE USER usuario_docente FOR LOGIN login_docente;
CREATE USER usuario_alumno FOR LOGIN login_alumno;
GO

CREATE ROLE rol_coordinacion;
CREATE ROLE rol_docente;
CREATE ROLE rol_alumno;
GO

ALTER ROLE rol_coordinacion ADD MEMBER usuario_coordinacion;
ALTER ROLE rol_docente ADD MEMBER usuario_docente;
ALTER ROLE rol_alumno ADD MEMBER usuario_alumno;
GO

GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Usuario TO rol_coordinacion;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Docente TO rol_coordinacion;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Alumno TO rol_coordinacion;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Coordinacion TO rol_coordinacion;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Transporte TO rol_coordinacion;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Empresa TO rol_coordinacion;
GRANT SELECT, INSERT, DELETE, UPDATE ON dbo.Visita TO rol_coordinacion;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.Periodo TO rol_coordinacion;
GRANT SELECT, INSERT ON dbo.Materia TO rol_coordinacion;
GRANT SELECT ON dbo.Alumno_Materia TO rol_coordinacion;
GRANT SELECT ON dbo.Alumno_Visita TO rol_coordinacion;
GRANT EXECUTE ON dbo.sp_ListarVisitas TO rol_coordinacion;
GRANT EXECUTE ON dbo.sp_BuscarEmpresa TO rol_coordinacion;
GRANT EXECUTE ON dbo.sp_RegistrarAlumno TO rol_coordinacion;
GRANT EXECUTE ON dbo.sp_ActualizarFechaVisita TO rol_coordinacion;
GRANT EXECUTE ON dbo.sp_ContarVisitas TO rol_coordinacion;
GO

GRANT SELECT ON dbo.vista_CatalogoMaterias TO rol_docente;
GRANT SELECT ON dbo.Empresa TO rol_docente;
GRANT SELECT ON dbo.Transporte TO rol_docente;
GRANT SELECT ON dbo.Periodo TO rol_docente;
GRANT EXECUTE ON dbo.sp_BuscarEmpresa TO rol_docente;
GO

GRANT EXECUTE ON dbo.sp_LoginAlumno TO rol_alumno;
GO

-- ============================================================================
-- 7. CATÁLOGOS Y USUARIOS BASE
-- ============================================================================

-- 1. Coordinadores
INSERT INTO dbo.Usuario (idUsuario, nombres, apellidoP, apellidoM, contrasena) VALUES
(3901, 'Ana', 'Rodriguez', 'Perez', 'Coord01'),
(3902, 'Oscar', 'Garcia', 'Herrera', 'Coord02');
INSERT INTO dbo.Coordinacion (usuario_id) VALUES (3901), (3902);
GO

-- 2. Docentes
INSERT INTO dbo.Usuario (idUsuario, nombres, apellidoP, apellidoM, contrasena) VALUES
(3101, 'Roberto', 'Martinez', 'Garcia', 'Docente01'),
(3102, 'Laura', 'Hernandez', 'Lopez', 'Docente02'),
(3103, 'Francisco', 'Ramirez', 'Torres', 'Docente03'),
(3104, 'Patricia', 'Gonzalez', 'Flores', 'Docente04'),
(3105, 'Manuel', 'Rodriguez', 'Perez', 'Docente05'),
(3106, 'Cecilia', 'Morales', 'Ruiz', 'Docente06'),
(3107, 'Alberto', 'Sanchez', 'Vargas', 'Docente07'),
(3108, 'Claudia', 'Reyes', 'Mendoza', 'Docente08');
INSERT INTO dbo.Docente (academia, usuario_id) VALUES
('Sistemas y Computacion', 3101), ('Sistemas y Computacion', 3102),
('Ciencias Basicas', 3103), ('Ingenieria Electrica y Electronica', 3104),
('Ingenieria Electrica y Electronica', 3105), ('Ciencias Economico Administrativas', 3106),
('Ingenieria Industrial', 3107), ('Ingenieria Industrial', 3108);
GO

-- 3. Alumnos (Matrícula de 8 dígitos y grupos unificados a GM1 / GV1)
INSERT INTO dbo.Usuario (idUsuario, nombres, apellidoP, apellidoM, contrasena) VALUES
(24430001, 'Jesus Eduardo', 'Rocha', 'Caamaño', 'Prueba01'),
(24430002, 'Ariel', 'Ortiz', 'Lucio', 'Prueba02'),
(24430003, 'Jose Luis', 'Rubio', 'Garcia', 'Prueba03'),
(24430004, 'Mario Oswaldo', 'Lopez', 'Cedillo', 'Prueba04'),
(24430005, 'Diego', 'Cardenas', 'Varela', 'Prueba05'),
(24430006, 'Daniel', 'Ramirez', 'Torres', 'Prueba06'),
(24430007, 'Andrea', 'Martinez', 'Flores', 'Prueba07'),
(24430008, 'Valeria', 'Sanchez', 'Garcia', 'Prueba08'),
(24430009, 'Miguel', 'Hernandez', 'Ruiz', 'Prueba09'),
(24430010, 'Sofia', 'Gonzalez', 'Perez', 'Prueba10'),
(24430011, 'Luis', 'Morales', 'Castillo', 'Prueba11'),
(24430012, 'Fernanda', 'Vargas', 'Mendoza', 'Prueba12'),
(24430013, 'Carlos', 'Reyes', 'Gutierrez', 'Prueba13'),
(24430014, 'Natalia', 'Cruz', 'Salazar', 'Prueba14'),
(24430015, 'Eduardo', 'Rivera', 'Santos', 'Prueba15'),
(24430016, 'Camila', 'Romero', 'Ramos', 'Prueba16'),
(24430017, 'Jorge', 'Aguilar', 'Vega', 'Prueba17'),
(24430018, 'Mariana', 'Medina', 'Silva', 'Prueba18'),
(24430019, 'Emiliano', 'Castro', 'Rojas', 'Prueba19'),
(24430020, 'Paola', 'Mendez', 'Luna', 'Prueba20'),
(24430021, 'Ricardo', 'Navarro', 'Leon', 'Prueba21'),
(24430022, 'Isabella', 'Rios', 'Campos', 'Prueba22'),
(24430023, 'Alejandro', 'Guerrero', 'Fuentes', 'Prueba23'),
(24430024, 'Lucia', 'Ortega', 'Delgado', 'Prueba24'),
(24430025, 'Sebastian', 'Molina', 'Solis', 'Prueba25'),
(24430026, 'Gabriela', 'Herrera', 'Mejia', 'Prueba26'),
(24430027, 'Adrian', 'Cortes', 'Nava', 'Prueba27'),
(24430028, 'Regina', 'Ponce', 'Acosta', 'Prueba28'),
(24430029, 'Fernando', 'Soto', 'Cabrera', 'Prueba29'),
(24430030, 'Victoria', 'Salinas', 'Miranda', 'Prueba30');

INSERT INTO dbo.Alumno (idAlumno, nss, carrera, grupo, semestre, usuario_id) VALUES
(24430001, '10000000001', 'ISC', 'GM1', 5, 24430001),
(24430002, '10000000002', 'ISC', 'GM1', 5, 24430002),
(24430003, '10000000003', 'ISC', 'GV1', 3, 24430003),
(24430004, '10000000004', 'ISC', 'GM1', 7, 24430004),
(24430005, '10000000005', 'ISC', 'GV1', 1, 24430005),
(24430006, '10000000006', 'IGE', 'GM1', 1, 24430006),
(24430007, '10000000007', 'IGE', 'GM1', 1, 24430007),
(24430008, '10000000008', 'IGE', 'GV1', 3, 24430008),
(24430009, '10000000009', 'IGE', 'GM1', 5, 24430009),
(24430010, '10000000010', 'IGE', 'GV1', 7, 24430010),
(24430011, '10000000011', 'II', 'GM1', 3, 24430011),
(24430012, '10000000012', 'II', 'GM1', 3, 24430012),
(24430013, '10000000013', 'II', 'GV1', 5, 24430013),
(24430014, '10000000014', 'II', 'GM1', 7, 24430014),
(24430015, '10000000015', 'II', 'GV1', 9, 24430015),
(24430016, '10000000016', 'IE', 'GM1', 5, 24430016),
(24430017, '10000000017', 'IE', 'GM1', 5, 24430017),
(24430018, '10000000018', 'IE', 'GV1', 7, 24430018),
(24430019, '10000000019', 'IE', 'GM1', 9, 24430019),
(24430020, '10000000020', 'IE', 'GV1', 12, 24430020),
(24430021, '10000000021', 'CP', 'GM1', 1, 24430021),
(24430022, '10000000022', 'CP', 'GM1', 1, 24430022),
(24430023, '10000000023', 'CP', 'GV1', 3, 24430023),
(24430024, '10000000024', 'CP', 'GM1', 5, 24430024),
(24430025, '10000000025', 'CP', 'GV1', 7, 24430025),
(24430026, '10000000026', 'IM', 'GM1', 3, 24430026),
(24430027, '10000000027', 'IM', 'GM1', 3, 24430027),
(24430028, '10000000028', 'IM', 'GV1', 5, 24430028),
(24430029, '10000000029', 'IM', 'GM1', 7, 24430029),
(24430030, '10000000030', 'IM', 'GV1', 9, 24430030);
GO

-- 4. Empresas
INSERT INTO dbo.Empresa (nombre, calle, colonia, numeroExt, correo_electronico) VALUES
('LANCERMEX', 'Av. Salvador Chavarria', 'Parque Industrial del Norte', 111, 'lancermex@example.com'),
('Constellation Brands', 'Carretera 57', 'Nava', 85, 'constellation@example.com'),
('Fujikura Automotive', 'Lib. Manuel Perez Treviño', 'Parque Industrial Amistad', NULL, 'fujikura@example.com'),
('Lear Corporation', 'Parque Industrial Rio Grande', 'Parque Industrial Rio Grande', NULL, 'lear@example.com'),
('Littelfuse', 'Parque Industrial', 'Parque Industrial', NULL, 'littelfuse@example.com'),
('Industrias del Norte', 'Av. Industrial', 'Parque Industrial Norte', 120, 'industrias@example.com'),
('Tecnologia Industrial', 'Av. Reforma', 'Parque Industrial Finsa', 250, 'tecnologia@example.com'),
('Manufacturas del Bravo', 'Av. Monterrey', 'Parque Industrial', 340, 'manufacturas@example.com'),
('Componentes Electricos', 'Av. Tecnologico', 'Parque Industrial', NULL, 'componentes@example.com'),
('Logistica Fronteriza', 'Blvd. Luis Donaldo Colosio', 'Parque Industrial', 450, 'logistica@example.com');
GO

-- 5. Materias
INSERT INTO dbo.Materia (nombreMateria) VALUES
('Fundamentos de Ingenieria de Software'), ('Taller de Base de Datos'), ('Analisis de Fluidos'),
('Termodinamica'), ('Mecanismos'), ('Almacenes'), ('Inventarios'), ('Gestion de Costos'),
('Ergonomia'), ('Mercadotecnia'), ('Diodos y Transistores'), ('Maquinas Electricas'),
('Macroeconomia'), ('Contabilidad Avanzada');
GO

-- 6. Catálogo de Transportes
INSERT INTO dbo.Transporte (nombre_chofer, capacidad, coordinacion_id) VALUES
('Juan Hernandez', 40, 1),
('Pedro Martinez', 30, 1),
('Miguel Rodriguez', 45, 2);
GO

IF COL_LENGTH('dbo.Visita', 'RutaAcuseFirmado') IS NOT NULL
ALTER TABLE dbo.Visita DROP COLUMN RutaAcuseFirmado;
GO
