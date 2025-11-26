package es.udc.ws.app.client.service;

import es.udc.ws.app.client.service.dto.ClientEncuestaDto;
import es.udc.ws.app.client.service.dto.ClientRespuestaDto;
import es.udc.ws.app.client.service.exceptions.ClientEncuestaCanceladaException;
import es.udc.ws.app.client.service.exceptions.ClientEncuestaYaCanceladaException;
import es.udc.ws.app.client.service.exceptions.ClientEncuestaYaExpiradaException;
import es.udc.ws.app.client.service.exceptions.ClientFechaDeRespuestaExpiradaException;
import es.udc.ws.app.client.service.exceptions.ClientFechaFinInvalidaException;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import java.util.List;

public interface ClientAppService {

    Long addEncuesta(ClientEncuestaDto encuesta)
            throws InputValidationException, ClientFechaFinInvalidaException;

    List<ClientEncuestaDto> findEncuestas(String palabraClave, boolean soloFuturas);

    ClientEncuestaDto findEncuesta(Long encuestaId)
            throws InstanceNotFoundException;

    void responderEncuesta(Long encuestaId, String emailEmpleado, boolean esPositiva)
            throws InputValidationException, InstanceNotFoundException,
            ClientEncuestaCanceladaException, ClientFechaDeRespuestaExpiradaException;

    void cancelarEncuesta(Long encuestaId)
            throws InstanceNotFoundException, ClientEncuestaYaCanceladaException,
            ClientEncuestaYaExpiradaException;

    List<ClientRespuestaDto> getRespuestas(Long encuestaId, boolean soloPositivas)
            throws InstanceNotFoundException;
}