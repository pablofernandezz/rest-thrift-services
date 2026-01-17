package es.udc.ws.app.thriftservice;

import es.udc.ws.app.model.respuesta.Respuesta;
import es.udc.ws.app.thrift.ThriftRespuestaDto;
import java.util.ArrayList;
import java.util.List;

public class RespuestaToThriftRespuestaDtoConversor {

    public static ThriftRespuestaDto toThriftRespuestaDto(Respuesta respuesta) {
        return new ThriftRespuestaDto(
                respuesta.getIdRespuesta(),
                respuesta.getIdEncuesta(),
                respuesta.getEmailEmpleado(),
                respuesta.isPositiva()
        );
    }

    public static List<ThriftRespuestaDto> toThriftRespuestaDtos(List<Respuesta> respuestas) {
        List<ThriftRespuestaDto> dtos = new ArrayList<>(respuestas.size());
        for (Respuesta respuesta : respuestas) {
            dtos.add(toThriftRespuestaDto(respuesta));
        }
        return dtos;
    }
}