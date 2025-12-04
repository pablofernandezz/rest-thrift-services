package es.udc.ws.app.restservice.servlets;

import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.appservice.exceptions.EncuestaYaCanceladaException;
import es.udc.ws.app.model.appservice.exceptions.EncuestaYaExpiradaException;
import es.udc.ws.app.model.appservice.exceptions.FechaFinInvalidaException;
import es.udc.ws.app.model.encuesta.Encuesta;
import es.udc.ws.app.restservice.dto.EncuestaToRestEncuestaDtoConversor;
import es.udc.ws.app.restservice.dto.RestEncuestaDto;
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

        if (path == null || path.length() == 0) {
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
            Long encuestaId = ServletUtils.getIdFromPath(req, "cancelar");
            try {
                AppServiceFactory.getService().cancelarEncuesta(encuestaId);
            } catch (EncuestaYaCanceladaException | EncuestaYaExpiradaException e) {
                throw new InputValidationException(e.getMessage());
            }
            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_NO_CONTENT, null, null);
        }
    }

    @Override
    protected void processGet(HttpServletRequest req, HttpServletResponse resp) throws IOException,
            InputValidationException, InstanceNotFoundException {

        // modificar el path para quitar barras extra    "/encuestas/" -> "/encuestas"
        String path = ServletUtils.normalizePath(req.getPathInfo());

        // caso 1: buscar encuestas (F2) -> GET /encuestas?palabraClave=...&soloFuturas=...
        if (path == null || path.length() == 0) {
            String palabraClave = req.getParameter("palabraClave");
            // leer param. "soloFuturas" por defecto false si va vacio
            String soloFuturasParam = req.getParameter("soloFuturas");
            boolean soloFuturas = "true".equalsIgnoreCase(soloFuturasParam);

            List<Encuesta> encuestas = AppServiceFactory.getService().findEncuestas(palabraClave, soloFuturas);
            List<RestEncuestaDto> encuestaDtos = EncuestaToRestEncuestaDtoConversor.toRestEncuestaDtos(encuestas);

            JsonNode jsonNode = ObjectMapperFactory.instance().valueToTree(encuestaDtos);
            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_OK, jsonNode, null);
            return;
        }
        // caso 2: buscar una encuesta por ID (F3) -> GET /encuestas/{id}
        // Obtenemos el ID de la URL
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