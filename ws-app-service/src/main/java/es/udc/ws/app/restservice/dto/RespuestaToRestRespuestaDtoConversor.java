package es.udc.ws.app.restservice.dto;

import es.udc.ws.app.model.respuesta.Respuesta;
import java.util.ArrayList;
import java.util.List;

public class RespuestaToRestRespuestaDtoConversor {

    public static List<RestRespuestaDto> toRestRespuestaDtos(List<Respuesta> respuestas) {
        List<RestRespuestaDto> respuestaDtos = new ArrayList<>(respuestas.size());
        for (Respuesta respuesta : respuestas) {
            respuestaDtos.add(toRestRespuestaDto(respuesta));
        }
        return respuestaDtos;
    }

    public static RestRespuestaDto toRestRespuestaDto(Respuesta respuesta) {
        return new RestRespuestaDto(respuesta.getIdRespuesta(), respuesta.getIdEncuesta(),
                respuesta.getEmailEmpleado(), respuesta.isPositiva(),
                respuesta.getFechaRespuesta() != null ? respuesta.getFechaRespuesta().toString() : null);
    }

    // No solemos necesitar toRespuesta para crear porque los datos de entrada
    // suelen venir desglosados (email, idEncuesta, positiva), pero lo dejamos por si acaso.
    public static Respuesta toRespuesta(RestRespuestaDto dto) {
        return new Respuesta(dto.getIdEncuesta(), dto.getEmailEmpleado(), dto.isPositiva());
    }
}