package es.udc.ws.app.restservice.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import es.udc.ws.app.model.respuesta.Respuesta;
import es.udc.ws.app.restservice.dto.RestEncuestaDto;
import es.udc.ws.app.restservice.dto.RestRespuestaDto;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.json.ObjectMapperFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class JsonToRestDtoConversor {

    public static ObjectNode toObjectNode(RestEncuestaDto encuesta) {
        ObjectMapper objectMapper = ObjectMapperFactory.instance();
        return objectMapper.valueToTree(encuesta);
    }

    public static ObjectNode toObjectNode(RestRespuestaDto respuesta) {
        ObjectMapper objectMapper = ObjectMapperFactory.instance();
        return objectMapper.valueToTree(respuesta);
    }

    public static RestEncuestaDto toRestEncuestaDto(InputStream json) throws InputValidationException {
        try {
            ObjectMapper objectMapper = ObjectMapperFactory.instance();
            return objectMapper.readValue(json, RestEncuestaDto.class);
        } catch (Exception e) {
            throw new InputValidationException(e.getMessage());
        }
    }

    public static RestRespuestaDto toRestRespuestaDto(InputStream json) throws InputValidationException {
        try {
            ObjectMapper objectMapper = ObjectMapperFactory.instance();
            return objectMapper.readValue(json, RestRespuestaDto.class);
        } catch (Exception e) {
            throw new InputValidationException(e.getMessage());
        }
    }


    public static RestRespuestaDto toRestRespuestaDto(Respuesta respuesta) {
        return new RestRespuestaDto(
                respuesta.getIdRespuesta(),
                respuesta.getIdEncuesta(),
                respuesta.getEmailEmpleado(),
                respuesta.isPositiva(),
                respuesta.getFechaRespuesta() != null ? respuesta.getFechaRespuesta().toString() : null
        );
    }

    public static List<RestRespuestaDto> toRestRespuestaDtos(List<Respuesta> respuestas) {
        List<RestRespuestaDto> respuestaDtos = new ArrayList<>();
        for (Respuesta r : respuestas) {
            respuestaDtos.add(toRestRespuestaDto(r));
        }
        return respuestaDtos;
    }

    public static ArrayNode toArrayNode(List<RestRespuestaDto> respuestas) {
        ObjectMapper objectMapper = ObjectMapperFactory.instance();
        return objectMapper.valueToTree(respuestas);
    }
}