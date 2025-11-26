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
import es.udc.ws.util.servlet.RestHttpServletTemplate;
import es.udc.ws.util.servlet.ServletUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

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
}