package es.udc.ws.app.client.service.rest.json;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;

import es.udc.ws.app.client.service.dto.ClientEncuestaDto;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.json.exceptions.ParsingException;

public class JsonToClientEncuestaDtoConversor {

    public static ClientEncuestaDto toClientEncuestaDto(InputStream jsonEncuesta) throws ParsingException {
        try {
            ObjectMapper objectMapper = ObjectMapperFactory.instance();
            JsonNode rootNode = objectMapper.readTree(jsonEncuesta);

            return toClientEncuestaDto(rootNode);
        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }

    public static List<ClientEncuestaDto> toClientEncuestaDtos(InputStream jsonEncuestas) throws ParsingException {
        try {
            ObjectMapper objectMapper = ObjectMapperFactory.instance();
            JsonNode rootNode = objectMapper.readTree(jsonEncuestas);

            List<ClientEncuestaDto> encuestaDtos = new ArrayList<>();

            if (rootNode.getNodeType() == JsonNodeType.ARRAY) {
                ArrayNode encuestasNode = (ArrayNode) rootNode;
                for (int i = 0; i < encuestasNode.size(); i++) {
                    JsonNode encuestaNode = encuestasNode.get(i);
                    encuestaDtos.add(toClientEncuestaDto(encuestaNode));
                }
            } else {
                encuestaDtos.add(toClientEncuestaDto(rootNode));
            }

            return encuestaDtos;
        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }

    private static ClientEncuestaDto toClientEncuestaDto(JsonNode encuestaNode) {
        Long encuestaId = encuestaNode.get("encuestaId").asLong();
        String pregunta = encuestaNode.get("pregunta").asText();
        String fechaFinalizacion = encuestaNode.get("fechaFinalizacion").asText();
        boolean cancelado = encuestaNode.get("cancelado").asBoolean();
        int respPositivas = encuestaNode.get("respuestasPositivas").asInt();
        int respNegativas = encuestaNode.get("respuestasNegativas").asInt();

        return new ClientEncuestaDto(encuestaId, pregunta, fechaFinalizacion, cancelado, respPositivas, respNegativas);
    }
}