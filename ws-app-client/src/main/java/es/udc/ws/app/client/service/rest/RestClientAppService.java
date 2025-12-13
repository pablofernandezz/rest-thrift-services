package es.udc.ws.app.client.service.rest;

import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.udc.ws.app.client.service.ClientAppService;
import es.udc.ws.app.client.service.dto.ClientEncuestaDto;
import es.udc.ws.app.client.service.dto.ClientRespuestaDto;
import es.udc.ws.app.client.service.exceptions.ClientEncuestaCanceladaException;
import es.udc.ws.app.client.service.exceptions.ClientEncuestaYaCanceladaException;
import es.udc.ws.app.client.service.exceptions.ClientEncuestaYaExpiradaException;
import es.udc.ws.app.client.service.exceptions.ClientFechaDeRespuestaExpiradaException;
import es.udc.ws.app.client.service.exceptions.ClientFechaFinInvalidaException;
import es.udc.ws.app.client.service.rest.json.JsonToClientEncuestaDtoConversor;
import es.udc.ws.app.client.service.rest.json.JsonToClientRespuestaDtoConversor;
import es.udc.ws.util.configuration.ConfigurationParametersManager;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.json.exceptions.ParsingException;
import org.apache.hc.client5.http.HttpResponseException;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.fluent.Request;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class RestClientAppService implements ClientAppService {

    private final static String ENDPOINT_ADDRESS_PARAMETER = "RestClientAppService.endpointAddress";
    private String endpointAddress;

    public RestClientAppService() {
        endpointAddress = ConfigurationParametersManager.getParameter(ENDPOINT_ADDRESS_PARAMETER);
    }

    private InputStream toInputStream(ClientEncuestaDto encuestaDto) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ObjectMapper objectMapper = ObjectMapperFactory.instance();
            objectMapper.writer(new DefaultPrettyPrinter()).writeValue(outputStream, encuestaDto);
            return new ByteArrayInputStream(outputStream.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private InputStream toInputStream(ClientRespuestaDto respuestaDto) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ObjectMapper objectMapper = ObjectMapperFactory.instance();
            objectMapper.writer(new DefaultPrettyPrinter()).writeValue(outputStream, respuestaDto);
            return new ByteArrayInputStream(outputStream.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long addEncuesta(ClientEncuestaDto encuesta) throws InputValidationException, ClientFechaFinInvalidaException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(getEndpointAddress() + "encuestas");
            request.setEntity(new StringEntity(
                    new String(toInputStream(encuesta).readAllBytes()),
                    ContentType.APPLICATION_JSON));

            try (ClassicHttpResponse response = httpClient.executeOpen(null, request, null)) {
                if (response.getCode() == HttpStatus.SC_CREATED) {
                    return JsonToClientEncuestaDtoConversor.toClientEncuestaDto(response.getEntity().getContent()).getEncuestaId();
                }
                processErrorResponse(response, null);
                return null;
            }
        } catch (IOException | InstanceNotFoundException | ClientEncuestaYaCanceladaException | ClientEncuestaYaExpiradaException | ParsingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void cancelarEncuesta(Long encuestaId) throws InstanceNotFoundException,
            ClientEncuestaYaCanceladaException, ClientEncuestaYaExpiradaException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(getEndpointAddress() + "encuestas/" + encuestaId + "/cancelar");

            try (ClassicHttpResponse response = httpClient.executeOpen(null, request, null)) {
                if (response.getCode() == HttpStatus.SC_NO_CONTENT) {
                    return;
                }
                try {
                    processErrorResponse(response, encuestaId);
                } catch (InputValidationException | ClientFechaFinInvalidaException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ClientEncuestaDto> findEncuestas(String palabraClave, boolean soloFuturas) {
        try {
            String url = getEndpointAddress() + "encuestas?soloFuturas=" + soloFuturas;
            if (palabraClave != null && !palabraClave.isBlank()) {
                url += "&palabraClave=" + URLEncoder.encode(palabraClave, StandardCharsets.UTF_8);
            }

            String json = Request.get(url)
                    .execute()
                    .returnContent()
                    .asString();

            return JsonToClientEncuestaDtoConversor.toClientEncuestaDtos(
                    ObjectMapperFactory.instance().readTree(json));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ClientEncuestaDto findEncuesta(Long encuestaId) throws InstanceNotFoundException {
        try {
            String json = Request.get(getEndpointAddress() + "encuestas/" + encuestaId)
                    .execute()
                    .returnContent()
                    .asString();

            return JsonToClientEncuestaDtoConversor.toClientEncuestaDto(
                    ObjectMapperFactory.instance().readTree(json));

        } catch (HttpResponseException e) {
            if (e.getStatusCode() == HttpStatus.SC_NOT_FOUND) {
                throw new InstanceNotFoundException(encuestaId, "Encuesta");
            }
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ClientRespuestaDto responderEncuesta(Long encuestaId, String emailEmpleado, boolean esPositiva)
            throws InputValidationException, InstanceNotFoundException,
            ClientEncuestaCanceladaException, ClientFechaDeRespuestaExpiradaException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(getEndpointAddress() + "respuestas");
            ClientRespuestaDto respuestaDto = new ClientRespuestaDto(null, encuestaId, emailEmpleado, esPositiva, null);
            request.setEntity(new StringEntity(
                    new String(toInputStream(respuestaDto).readAllBytes()),
                    ContentType.APPLICATION_JSON));

            try (ClassicHttpResponse response = httpClient.executeOpen(null, request, null)) {
                if (response.getCode() == HttpStatus.SC_OK) {
                    return JsonToClientRespuestaDtoConversor.toClientRespuestaDto(response.getEntity().getContent());
                }

                // Leemos el error manualmente para sacar la fecha
                InputStream content = response.getEntity().getContent();
                ObjectMapper mapper = ObjectMapperFactory.instance();
                JsonNode node = mapper.readTree(content);
                String errorMessage = (node != null && node.has("message")) ? node.get("message").asText() : "Invalid Request";

                switch (response.getCode()) {
                    case HttpStatus.SC_BAD_REQUEST:
                        throw new InputValidationException(errorMessage);
                    case HttpStatus.SC_NOT_FOUND:
                        throw new InstanceNotFoundException(encuestaId, "Encuesta");
                    case HttpStatus.SC_FORBIDDEN:
                        throw new ClientEncuestaCanceladaException(encuestaId);
                    case HttpStatus.SC_CONFLICT:
                        // CORRECCIÓN CLAVE: Extraemos la fecha del JSON
                        String fechaFin = (node != null && node.has("fechaFin")) ? node.get("fechaFin").asText() : null;
                        throw new ClientFechaDeRespuestaExpiradaException(encuestaId, fechaFin);
                    default:
                        throw new RuntimeException("HTTP error; status code = " + response.getCode());
                }
            }
        } catch (IOException | ParsingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ClientRespuestaDto> getRespuestas(Long encuestaId, boolean soloPositivas)
            throws InstanceNotFoundException {
        try {
            String url = getEndpointAddress() + "respuestas?encuestaId=" + encuestaId + "&soloPositivas=" + soloPositivas;

            String json = Request.get(url)
                    .execute()
                    .returnContent()
                    .asString();

            return JsonToClientRespuestaDtoConversor.toClientRespuestaDtos(
                    new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));

        } catch (HttpResponseException e) {
            if (e.getStatusCode() == HttpStatus.SC_NOT_FOUND) {
                throw new InstanceNotFoundException(encuestaId, "Encuesta");
            }
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void processErrorResponse(ClassicHttpResponse response, Long encuestaId)
            throws InputValidationException, InstanceNotFoundException, ClientFechaFinInvalidaException,
            ClientEncuestaYaCanceladaException, ClientEncuestaYaExpiradaException {

        InputStream content = null;
        JsonNode node = null;
        try {
            content = response.getEntity().getContent();
            ObjectMapper mapper = ObjectMapperFactory.instance();
            node = mapper.readTree(content);
        } catch (Exception e) {
        }

        String errorMessage = (node != null && node.has("message")) ? node.get("message").asText() : "Invalid Request";

        switch (response.getCode()) {
            case HttpStatus.SC_BAD_REQUEST:
                throw new InputValidationException(errorMessage);
            case HttpStatus.SC_NOT_FOUND:
                throw new InstanceNotFoundException(encuestaId, "Encuesta");
            case HttpStatus.SC_GONE:
                throw new ClientFechaFinInvalidaException(errorMessage);
            case HttpStatus.SC_FORBIDDEN:
                throw new ClientEncuestaYaCanceladaException(encuestaId);
            case HttpStatus.SC_CONFLICT:
                throw new ClientEncuestaYaExpiradaException(encuestaId);
            default:
                throw new RuntimeException("HTTP error; status code = " + response.getCode());
        }
    }

    private synchronized String getEndpointAddress() {
        if (endpointAddress == null) {
            endpointAddress = ConfigurationParametersManager.getParameter(ENDPOINT_ADDRESS_PARAMETER);
        }
        return endpointAddress;
    }
}