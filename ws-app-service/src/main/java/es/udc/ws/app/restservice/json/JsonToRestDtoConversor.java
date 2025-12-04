package es.udc.ws.app.restservice.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import es.udc.ws.app.restservice.dto.RestEncuestaDto;
import es.udc.ws.app.restservice.dto.RestRespuestaDto;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.json.ObjectMapperFactory;
import java.io.InputStream;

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
}