package es.udc.ws.app.model.appservice;

import es.udc.ws.app.model.appservice.exceptions.*;
import es.udc.ws.app.model.encuesta.Encuesta;
import es.udc.ws.app.model.respuesta.Respuesta;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.util.List;

public interface AppService {

    Encuesta createEncuesta(Encuesta encuesta) throws InputValidationException, FechaFinInvalidaException;

    List<Encuesta> findEncuestas(String palabraClave, boolean soloFuturas);

    Encuesta findEncuesta(Long encuestaId) throws InstanceNotFoundException;

    void responderEncuesta(Long encuestaId, String emailEmpleado, boolean esPositiva)
            throws InputValidationException, InstanceNotFoundException, EncuestaCanceladaException, FechaDeRespuestaExpiradaException;

    void cancelarEncuesta(Long encuestaId)
            throws InstanceNotFoundException, EncuestaYaCanceladaException, EncuestaYaExpiradaException;

    List<Respuesta> getRespuestas(Long encuestaId, boolean soloPositivas) throws InstanceNotFoundException;
}