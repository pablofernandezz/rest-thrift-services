package es.udc.ws.app.thriftservice;

import es.udc.ws.app.model.encuesta.Encuesta;
import es.udc.ws.app.thrift.ThriftEncuestaDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EncuestaToThriftEncuestaDtoConversor {

    public static ThriftEncuestaDto toThriftEncuestaDto(Encuesta encuesta) {

        // CORRECCIÓN: Calculamos el total aqui
        int total = encuesta.getRespuestasPositivas() + encuesta.getRespuestasNegativas();

        return new ThriftEncuestaDto(
                encuesta.getEncuestaId(),
                encuesta.getPregunta(),
                // FechaCreacion ELIMINADA del DTO
                encuesta.getFechaFinalizacion().toString(),
                encuesta.isCancelado(),
                encuesta.getRespuestasPositivas(),
                encuesta.getRespuestasNegativas(),
                total // Asignamos el total calculado
        );
    }

    public static List<ThriftEncuestaDto> toThriftEncuestaDtos(List<Encuesta> encuestas) {
        List<ThriftEncuestaDto> dtos = new ArrayList<>(encuestas.size());
        for (Encuesta encuesta : encuestas) {
            dtos.add(toThriftEncuestaDto(encuesta));
        }
        return dtos;
    }

    public static Encuesta toEncuesta(ThriftEncuestaDto dto) {
        return new Encuesta(
                dto.getEncuestaId(),
                dto.getPregunta(),
                null, // CORRECCIÓN: El DTO ya no trae fecha creación, pasamos null
                LocalDateTime.parse(dto.getFechaFinalizacion()),
                dto.isCancelado(),
                dto.getRespuestasPositivas(),
                dto.getRespuestasNegativas()
        );
    }
}