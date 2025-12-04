package es.udc.ws.app.restservice.servlets;

import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.appservice.exceptions.EncuestaCanceladaException;
import es.udc.ws.app.model.appservice.exceptions.FechaDeRespuestaExpiradaException;
import es.udc.ws.app.restservice.dto.RestRespuestaDto;
import es.udc.ws.app.restservice.json.AppExceptionToJsonConversor;
import es.udc.ws.app.restservice.json.JsonToRestDtoConversor;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.servlet.RestHttpServletTemplate;
import es.udc.ws.util.servlet.ServletUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class RespuestasServlet extends RestHttpServletTemplate {

    @Override
    protected void processPost(HttpServletRequest req, HttpServletResponse resp) throws IOException,
            InputValidationException {

        RestRespuestaDto respuestaDto = JsonToRestDtoConversor.toRestRespuestaDto(req.getInputStream());

        try {
            AppServiceFactory.getService().responderEncuesta(respuestaDto.getEncuestaId(),
                    respuestaDto.getEmailEmpleado(), respuestaDto.isPositiva());

            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_NO_CONTENT, null, null);

        } catch (EncuestaCanceladaException e) {
            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_FORBIDDEN,
                    AppExceptionToJsonConversor.toEncuestaCanceladaException(e), null);
        } catch (FechaDeRespuestaExpiradaException e) {
            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_CONFLICT,
                    AppExceptionToJsonConversor.toFechaDeRespuestaExpiradaException(e), null);
        } catch (InstanceNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void processGet(HttpServletRequest req, HttpServletResponse resp) throws IOException,
            InputValidationException {
        ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_NOT_IMPLEMENTED, null, null);
    }
}