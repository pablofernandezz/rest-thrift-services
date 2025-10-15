-- ----------------------------------------------------------------------------
-- Model
-------------------------------------------------------------------------------

-- eliminar tablas si existen
DROP TABLE IF EXISTS Respuesta;
DROP TABLE IF EXISTS Encuesta;

-- tabla de encuesta
CREATE TABLE Encuesta(
    encuestaId BIGINT NOT NULL AUTO_INCREMENT,
    pregunta VARCHAR(255) NOT NULL,
    fechaCreacion TIMESTAMP NOT NULL ,
    fechaFinalizacion TIMESTAMP NOT NULL ,
    cancelado BOOLEAN DEFAULT FALSE,
    CONSTRAINT EncuestaPK PRIMARY KEY (idEncuesta)
) ENGINE = InnoDB