namespace java es.udc.ws.app.thrift

struct ThriftEncuestaDto {
    1: i64 encuestaId;
    2: string pregunta;
    // 3: fechaCreacion ELIMINADA (Corrección it-2)
    4: string fechaFinalizacion;
    5: bool cancelado;
    6: i32 respuestasPositivas;
    7: i32 respuestasNegativas;
    8: i32 respuestasTotales; // AÑADIDO (Corrección it-2: cálculo en servidor, no en UI)
}

struct ThriftRespuestaDto {
    1: i64 idRespuesta;
    2: i64 idEncuesta;
    3: string emailEmpleado;
    4: bool positiva;
    // 5: fechaRespuesta ELIMINADA (Corrección it-2)
}

// Excepciones

exception ThriftInputValidationException {
    1: string message;
}

exception ThriftInstanceNotFoundException {
    1: string instanceId;
    2: string instanceType;
}

// Excepciones especificas de Func-1 (Crear)
exception ThriftFechaFinInvalidaException {
    1: string message;
    2: string fechaFin;
}

// Excepciones especificas de Func-4 (Responder)
exception ThriftEncuestaCanceladaException {
    1: i64 encuestaId;
}

exception ThriftFechaDeRespuestaExpiradaException {
    1: i64 encuestaId;
    2: string fechaFin;
}

// Excepciones especificas de Func-5 (Cancelar)
exception ThriftEncuestaYaCanceladaException {
    1: i64 encuestaId;
}

exception ThriftEncuestaYaExpiradaException {
    1: i64 encuestaId;
}

// Definición del Servicio

service ThriftAppService {

    // [FUNC-1] Crear Encuesta
    i64 addEncuesta(1: ThriftEncuestaDto encuestaDto)
        throws (1: ThriftInputValidationException e, 2: ThriftFechaFinInvalidaException ee);

    // [FUNC-2] Buscar Encuestas
        list<ThriftEncuestaDto> findEncuestas(1: string palabraClave, 2: bool soloFuturas);

// [TT-2] Func-3: Buscar Encuesta por ID
    ThriftEncuestaDto findEncuesta(1: i64 encuestaId)
        throws (1: ThriftInstanceNotFoundException e);

    // [TT-2] Func-4: Responder Encuesta
    ThriftRespuestaDto responderEncuesta(1: i64 encuestaId, 2: string emailEmpleado, 3: bool esPositiva)
            throws (1: ThriftInputValidationException e,
                    2: ThriftInstanceNotFoundException ee,
                    3: ThriftEncuestaCanceladaException eee,
                    4: ThriftFechaDeRespuestaExpiradaException eeee);

    // [FUNC-5] Cancelar Encuesta (Añadir esto)
    void cancelarEncuesta(1: i64 encuestaId)
        throws (1: ThriftInstanceNotFoundException e,
                2: ThriftEncuestaYaCanceladaException ee,
                3: ThriftEncuestaYaExpiradaException eee);

    // [FUNC-6] Obtener Respuestas (Añadir esto)
    list<ThriftRespuestaDto> getRespuestas(1: i64 encuestaId, 2: bool soloPositivas)
        throws (1: ThriftInstanceNotFoundException e);
}