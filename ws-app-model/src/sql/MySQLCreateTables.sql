-- ----------------------------------------------------------------------------
-- Model
-------------------------------------------------------------------------------

-- eliminar tablas si existen
DROP TABLE IF EXISTS Respuesta;
DROP TABLE IF EXISTS Encuesta;

CREATE TABLE Encuesta (
    encuestaId BIGINT NOT NULL AUTO_INCREMENT,
    pregunta VARCHAR(255) NOT NULL,
    fechaCreacion DATETIME NOT NULL,
    fechaFinalizacion DATETIME NOT NULL,
    cancelado BOOLEAN NOT NULL DEFAULT false,
    respPositivas INT NOT NULL DEFAULT 0,
    respNegativas INT NOT NULL DEFAULT 0,
    CONSTRAINT EncuestaPK PRIMARY KEY(encuestaId)
) ENGINE = InnoDB;

CREATE TABLE Respuesta (
    idRespuesta BIGINT NOT NULL AUTO_INCREMENT,
    idEncuesta BIGINT NOT NULL,
    emailEmpleado VARCHAR(255) NOT NULL,
    positiva BOOLEAN NOT NULL,
    fechaRespuesta DATETIME NOT NULL,
    CONSTRAINT RespuestaPK PRIMARY KEY(idRespuesta),
    CONSTRAINT RespuestaEncuestaFK FOREIGN KEY(idEncuesta)
        REFERENCES Encuesta(encuestaId) ON DELETE CASCADE
) ENGINE = InnoDB;