package es.udc.ws.app.restservice.servlets;

import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.appservice.exceptions.EncuestaYaCanceladaException;
import es.udc.ws.app.model.appservice.exceptions.EncuestaYaExpiradaException;
import es.udc.ws.app.model.appservice.exceptions.FechaFinInvalidaException;
import es.udc.ws.app.model.encuesta.Encuesta;
import es.udc.ws.app.restservice.dto.EncuestaToRestEncuestaDtoConversor;
import es.udc.ws.app.restservice.dto.RestEncuestaDto;
import es.udc.ws.app.restservice.json.AppExceptionToJsonConversor;
import es.udc.ws.app.restservice.json.JsonToRestDtoConversor;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.servlet.RestHttpServletTemplate;
import es.udc.ws.util.servlet.ServletUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;

public class EncuestasServlet extends RestHttpServletTemplate {

    @Override
    protected void processPost(HttpServletRequest req, HttpServletResponse resp) throws IOException,
            InputValidationException, InstanceNotFoundException {

        String path = ServletUtils.normalizePath(req.getPathInfo());

        // Funcionalidad 1: Crear Encuesta -> POST /encuestas
        if (path == null || path.length() == 0 || "/".equals(path)) {
            RestEncuestaDto encuestaDto = JsonToRestDtoConversor.toRestEncuestaDto(req.getInputStream());

            Encuesta encuesta = EncuestaToRestEncuestaDtoConversor.toEncuesta(encuestaDto);

            try {
                encuesta = AppServiceFactory.getService().createEncuesta(encuesta);
            } catch (FechaFinInvalidaException e) {
                throw new InputValidationException(e.getMessage());
            }

            encuestaDto = EncuestaToRestEncuestaDtoConversor.toRestEncuestaDto(encuesta);
            String encuestaURL = ServletUtils.normalizePath(req.getRequestURL().toString()) + "/" + encuesta.getEncuestaId();
            Map<String, String> headers = new HashMap<>();
            headers.put("Location", encuestaURL);

            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_CREATED, JsonToRestDtoConversor.toObjectNode(encuestaDto), headers);

        } else {
            // Analizar la ruta. Ahora solo esperamos: /{id}/cancelar
            String idAndAction = path.substring(1);
            int slashIndex = idAndAction.indexOf('/');

            if (slashIndex == -1) {
                throw new InputValidationException("Invalid Request: invalid path " + path);
            }

            Long encuestaId;
            try {
                encuestaId = Long.valueOf(idAndAction.substring(0, slashIndex));
            } catch (NumberFormatException e) {
                throw new InputValidationException("Invalid Request: invalid encuesta id");
            }

            String action = idAndAction.substring(slashIndex + 1);

            // Funcionalidad 5: Cancelar Encuesta
            if ("cancelar".equals(action)) {
                try {
                    AppServiceFactory.getService().cancelarEncuesta(encuestaId);
                } catch (EncuestaYaCanceladaException e) {
                    ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_FORBIDDEN,
                            AppExceptionToJsonConversor.toEncuestaYaCanceladaException(e), null);
                    return;
                } catch (EncuestaYaExpiradaException e) {
                    ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_CONFLICT,
                            AppExceptionToJsonConversor.toEncuestaYaExpiradaException(e), null);
                    return;
                }
                ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_NO_CONTENT, null, null);

            } else {
                // Si la acción no es "cancelar" (y "respuestas" ya no se gestiona aquí), es un error
                throw new InputValidationException("Invalid Request: invalid action '" + action + "'");
            }
        }
    }

    @Override
    protected void processGet(HttpServletRequest req, HttpServletResponse resp) throws IOException,
            InputValidationException, InstanceNotFoundException {

        String path = ServletUtils.normalizePath(req.getPathInfo());

        // Caso 1: Buscar encuestas (F2) -> GET /encuestas?palabraClave=...
        if (path == null || path.length() == 0 || "/".equals(path)) {
            String palabraClave = req.getParameter("palabraClave");
            boolean soloFuturas = true; // F2: Solo futuras

            List<Encuesta> encuestas = AppServiceFactory.getService().findEncuestas(palabraClave, soloFuturas);
            List<RestEncuestaDto> encuestaDtos = EncuestaToRestEncuestaDtoConversor.toRestEncuestaDtos(encuestas);

            for (RestEncuestaDto dto : encuestaDtos) {
                dto.setFechaCreacion(null);
            }

            JsonNode jsonNode = ObjectMapperFactory.instance().valueToTree(encuestaDtos);
            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_OK, jsonNode, null);
            return;
        }

        // Caso 2: Buscar una encuesta por ID (F3) -> GET /encuestas/{id}
        String idAsString = path.substring(1);
        Long encuestaId;
        try {
            encuestaId = Long.valueOf(idAsString);
        } catch (NumberFormatException ex) {
            throw new InputValidationException("Invalid Request: " + "invalid encuesta id '" + idAsString + "'");
        }

        Encuesta encuesta = AppServiceFactory.getService().findEncuesta(encuestaId);
        RestEncuestaDto encuestaDto = EncuestaToRestEncuestaDtoConversor.toRestEncuestaDto(encuesta);

        JsonNode jsonNode = ObjectMapperFactory.instance().valueToTree(encuestaDto);
        ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_OK, jsonNode, null);
    }
}