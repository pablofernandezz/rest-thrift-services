package es.udc.ws.app.client.service.rest.json;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;

import es.udc.ws.app.client.service.dto.ClientRespuestaDto;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.json.exceptions.ParsingException;

public class JsonToClientRespuestaDtoConversor {

    public static ClientRespuestaDto toClientRespuestaDto(InputStream jsonRespuesta) throws ParsingException {
        try {
            ObjectMapper objectMapper = ObjectMapperFactory.instance();
            JsonNode rootNode = objectMapper.readTree(jsonRespuesta);

            return toClientRespuestaDto(rootNode);
        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }

    public static List<ClientRespuestaDto> toClientRespuestaDtos(InputStream jsonRespuestas) throws ParsingException {
        try {
            ObjectMapper objectMapper = ObjectMapperFactory.instance();
            JsonNode rootNode = objectMapper.readTree(jsonRespuestas);

            List<ClientRespuestaDto> respuestaDtos = new ArrayList<>();

            if (rootNode.getNodeType() == JsonNodeType.ARRAY) {
                ArrayNode respuestasNode = (ArrayNode) rootNode;
                for (int i = 0; i < respuestasNode.size(); i++) {
                    JsonNode respuestaNode = respuestasNode.get(i);
                    respuestaDtos.add(toClientRespuestaDto(respuestaNode));
                }
            } else {
                respuestaDtos.add(toClientRespuestaDto(rootNode));
            }

            return respuestaDtos;
        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }

    private static ClientRespuestaDto toClientRespuestaDto(JsonNode respuestaNode) {
        Long idRespuesta = respuestaNode.get("idRespuesta").asLong();
        Long idEncuesta = respuestaNode.get("idEncuesta").asLong();
        String emailEmpleado = respuestaNode.get("emailEmpleado").asText();
        boolean positiva = respuestaNode.get("positiva").asBoolean();

        String fechaRespuestaStr = respuestaNode.get("fechaRespuesta").asText();
        LocalDateTime fechaRespuesta = null;
        if (fechaRespuestaStr != null) {
            fechaRespuesta = LocalDateTime.parse(fechaRespuestaStr);
        }

        return new ClientRespuestaDto(idRespuesta, idEncuesta, emailEmpleado, positiva, fechaRespuesta);
    }
}