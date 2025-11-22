package es.udc.ws.app.restservice.dto;

import es.udc.ws.app.model.encuesta.Encuesta;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EncuestaToRestEncuestaDtoConversor {

    public static List<RestEncuestaDto> toRestEncuestaDtos(List<Encuesta> encuestas) {
        List<RestEncuestaDto> encuestaDtos = new ArrayList<>(encuestas.size());
        for (Encuesta encuesta : encuestas) {
            encuestaDtos.add(toRestEncuestaDto(encuesta));
        }
        return encuestaDtos;
    }

    public static RestEncuestaDto toRestEncuestaDto(Encuesta encuesta) {
        return new RestEncuestaDto(encuesta.getEncuestaId(), encuesta.getPregunta(),
                encuesta.getFechaCreacion().toString(), encuesta.getFechaFinalizacion().toString(),
                encuesta.isCancelado(), encuesta.getRespuestasPositivas(),
                encuesta.getRespuestasNegativas());
    }

    public static Encuesta toEncuesta(RestEncuestaDto encuestaDto) {
        LocalDateTime fechaFinalizacion = LocalDateTime.parse(encuestaDto.getFechaFinalizacion());
        return new Encuesta(encuestaDto.getPregunta(), fechaFinalizacion);
    }
}