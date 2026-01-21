package es.udc.ws.app.client.service;

import es.udc.ws.app.client.service.dto.ClientEncuestaDto;
import es.udc.ws.app.client.service.dto.ClientRespuestaDto;
import es.udc.ws.app.client.service.exceptions.*;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.util.List;

public interface ClientAppService {

    Long addEncuesta(ClientEncuestaDto encuesta) throws InputValidationException, ClientFechaFinInvalidaException;

    void cancelarEncuesta(Long encuestaId) throws InstanceNotFoundException,
            ClientEncuestaYaCanceladaException, ClientEncuestaYaExpiradaException;

    List<ClientEncuestaDto> findEncuestas(String palabraClave); //corrección eliminado parametro booleano

    ClientEncuestaDto findEncuesta(Long encuestaId) throws InstanceNotFoundException;

    ClientRespuestaDto responderEncuesta(Long encuestaId, String emailEmpleado, boolean esPositiva)
            throws InputValidationException, InstanceNotFoundException,
            ClientEncuestaCanceladaException, ClientFechaDeRespuestaExpiradaException;

    List<ClientRespuestaDto> getRespuestas(Long encuestaId, boolean soloPositivas)
            throws InstanceNotFoundException;
}