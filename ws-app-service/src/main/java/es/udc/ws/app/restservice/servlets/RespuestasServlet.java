package es.udc.ws.app.restservice.servlets;

import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.appservice.exceptions.EncuestaCanceladaException;
import es.udc.ws.app.model.appservice.exceptions.FechaDeRespuestaExpiradaException;
import es.udc.ws.app.model.respuesta.Respuesta;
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
import java.util.List;

public class RespuestasServlet extends RestHttpServletTemplate {

    @Override
    protected void processPost(HttpServletRequest req, HttpServletResponse resp) throws IOException,
            InputValidationException, InstanceNotFoundException {

        RestRespuestaDto respuestaDto = JsonToRestDtoConversor.toRestRespuestaDto(req.getInputStream());

        try {
            Respuesta respuesta = AppServiceFactory.getService().responderEncuesta(respuestaDto.getIdEncuesta(),
                    respuestaDto.getEmailEmpleado(), respuestaDto.isPositiva());

            RestRespuestaDto resDto = JsonToRestDtoConversor.toRestRespuestaDto(respuesta);
            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_OK,
                    JsonToRestDtoConversor.toObjectNode(resDto), null);

        } catch (EncuestaCanceladaException e) {
            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_FORBIDDEN,
                    AppExceptionToJsonConversor.toEncuestaCanceladaException(e), null);
        } catch (FechaDeRespuestaExpiradaException e) {
            ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_CONFLICT,
                    AppExceptionToJsonConversor.toFechaDeRespuestaExpiradaException(e), null);
        }
    }

    @Override
    protected void processGet(HttpServletRequest req, HttpServletResponse resp) throws IOException,
            InputValidationException, InstanceNotFoundException {

        String encuestaIdParam = req.getParameter("encuestaId");
        String soloPositivasParam = req.getParameter("soloPositivas");

        if (encuestaIdParam == null) {
            throw new InputValidationException("Es obligatorio indicar el parámetro 'encuestaId'");
        }

        Long encuestaId;
        try {
            encuestaId = Long.valueOf(encuestaIdParam);
        } catch (NumberFormatException e) {
            throw new InputValidationException("El 'encuestaId' no es válido: " + encuestaIdParam);
        }

        boolean soloPositivas = Boolean.parseBoolean(soloPositivasParam);

        List<Respuesta> respuestas = AppServiceFactory.getService().getRespuestas(encuestaId, soloPositivas);

        List<RestRespuestaDto> respuestaDtos = JsonToRestDtoConversor.toRestRespuestaDtos(respuestas);

        ServletUtils.writeServiceResponse(resp, HttpServletResponse.SC_OK,
                JsonToRestDtoConversor.toArrayNode(respuestaDtos), null);
    }
}