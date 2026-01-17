package es.udc.ws.app.client.service.thrift;

import es.udc.ws.app.client.service.ClientAppService;
import es.udc.ws.app.client.service.dto.ClientEncuestaDto;
import es.udc.ws.app.client.service.dto.ClientRespuestaDto;
import es.udc.ws.app.client.service.exceptions.*;
import es.udc.ws.app.thrift.*;
import es.udc.ws.util.configuration.ConfigurationParametersManager;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TProtocol;
import org.apache.thrift.transport.THttpClient;
import org.apache.thrift.transport.TTransport;
import org.apache.thrift.transport.TTransportException;

import java.util.List;

public class ThriftClientAppService implements ClientAppService {

    private final static String ENDPOINT_ADDRESS_PARAMETER = "ThriftClientAppService.endpointAddress";
    private final static String ENDPOINT_ADDRESS_DEFAULT = "http://localhost:8080/ws-app-service/thrift";
    private String endpointAddress;

    private synchronized String getEndpointAddress() {
        if (endpointAddress == null) {
            endpointAddress = ConfigurationParametersManager.getParameter(ENDPOINT_ADDRESS_PARAMETER);
        }
        return endpointAddress;
    }

    private ThriftAppService.Client getClient() {
        try {
            TTransport transport = new THttpClient(getEndpointAddress());
            TProtocol protocol = new TBinaryProtocol(transport);
            return new ThriftAppService.Client(protocol);
        } catch (TTransportException e) {
            throw new RuntimeException(e);
        }
    }

    // [FUNC-1] Crear Encuesta
    @Override
    public Long addEncuesta(ClientEncuestaDto encuesta) throws InputValidationException, ClientFechaFinInvalidaException {

        ThriftAppService.Client client = getClient();
        TTransport transport = client.getInputProtocol().getTransport();

        try {
            transport.open();
            return client.addEncuesta(ClientEncuestaDtoToThriftEncuestaDtoConversor.toThriftEncuestaDto(encuesta));

        } catch (ThriftInputValidationException e) {
            throw new InputValidationException(e.getMessage());
        } catch (ThriftFechaFinInvalidaException e) {
            throw new ClientFechaFinInvalidaException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            transport.close();
        }
    }

    // [FUNC-2] Buscar Encuestas
    @Override
    public List<ClientEncuestaDto> findEncuestas(String palabraClave, boolean soloFuturas) {

        ThriftAppService.Client client = getClient();
        TTransport transport = client.getInputProtocol().getTransport();

        try {
            transport.open();
            return ClientEncuestaDtoToThriftEncuestaDtoConversor.toClientEncuestaDtos(
                    client.findEncuestas(palabraClave, soloFuturas));
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            transport.close();
        }
    }

    // [TT-2] Func-3: Buscar Encuesta por ID
    @Override
    public ClientEncuestaDto findEncuesta(Long encuestaId) throws InstanceNotFoundException {
        ThriftAppService.Client client = getClient();
        TTransport transport = client.getInputProtocol().getTransport();
        try {
            transport.open();
            return ClientEncuestaDtoToThriftEncuestaDtoConversor.toClientEncuestaDto(client.findEncuesta(encuestaId));
        } catch (ThriftInstanceNotFoundException e) {
            throw new InstanceNotFoundException(e.getInstanceId(), e.getInstanceType());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            transport.close();
        }
    }

    // [TT-2] Func-4: Responder Encuesta
    @Override
    public ClientRespuestaDto responderEncuesta(Long encuestaId, String emailEmpleado, boolean esPositiva)
            throws InputValidationException, InstanceNotFoundException, ClientEncuestaCanceladaException, ClientFechaDeRespuestaExpiradaException {

        ThriftAppService.Client client = getClient();
        TTransport transport = client.getInputProtocol().getTransport();
        try {
            transport.open();
            return ClientRespuestaDtoToThriftRespuestaDtoConversor.toClientRespuestaDto(
                    client.responderEncuesta(encuestaId, emailEmpleado, esPositiva));

        } catch (ThriftInputValidationException e) {
            throw new InputValidationException(e.getMessage());
        } catch (ThriftInstanceNotFoundException e) {
            throw new InstanceNotFoundException(e.getInstanceId(), e.getInstanceType());
        } catch (ThriftEncuestaCanceladaException e) {
            throw new ClientEncuestaCanceladaException(e.getEncuestaId());
        } catch (ThriftFechaDeRespuestaExpiradaException e) {
            throw new ClientFechaDeRespuestaExpiradaException(e.getEncuestaId(), e.getFechaFin());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            transport.close();
        }
    }

    // [FUNC-5] Cancelar Encuesta
    @Override
    public void cancelarEncuesta(Long encuestaId)
            throws InstanceNotFoundException, ClientEncuestaYaCanceladaException, ClientEncuestaYaExpiradaException {

        ThriftAppService.Client client = getClient();
        TTransport transport = client.getInputProtocol().getTransport();

        try {
            transport.open();
            client.cancelarEncuesta(encuestaId);

        } catch (ThriftInstanceNotFoundException e) {
            throw new InstanceNotFoundException(e.getInstanceId(), e.getInstanceType());
        } catch (ThriftEncuestaYaCanceladaException e) {
            throw new ClientEncuestaYaCanceladaException(e.getEncuestaId());
        } catch (ThriftEncuestaYaExpiradaException e) {
            throw new ClientEncuestaYaExpiradaException(e.getEncuestaId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            transport.close();
        }
    }

    // [FUNC-6] Obtener Respuestas
    @Override
    public List<ClientRespuestaDto> getRespuestas(Long encuestaId, boolean soloPositivas) throws InstanceNotFoundException {

        ThriftAppService.Client client = getClient();
        TTransport transport = client.getInputProtocol().getTransport();

        try {
            transport.open();
            return ClientRespuestaDtoToThriftRespuestaDtoConversor.toClientRespuestaDtos(
                    client.getRespuestas(encuestaId, soloPositivas));

        } catch (ThriftInstanceNotFoundException e) {
            throw new InstanceNotFoundException(e.getInstanceId(), e.getInstanceType());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            transport.close();
        }
    }
}