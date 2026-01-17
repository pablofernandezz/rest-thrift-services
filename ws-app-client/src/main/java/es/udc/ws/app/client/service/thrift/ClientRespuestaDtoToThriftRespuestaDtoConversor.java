package es.udc.ws.app.client.service.thrift;

import es.udc.ws.app.client.service.dto.ClientRespuestaDto;
import es.udc.ws.app.thrift.ThriftRespuestaDto;
import java.util.ArrayList;
import java.util.List;

public class ClientRespuestaDtoToThriftRespuestaDtoConversor {

    public static ClientRespuestaDto toClientRespuestaDto(ThriftRespuestaDto thriftDto) {
        return new ClientRespuestaDto(
                thriftDto.getIdRespuesta(),
                thriftDto.getIdEncuesta(),
                thriftDto.getEmailEmpleado(),
                thriftDto.isPositiva(),
                null // Fecha null porque no viaja en Thrift
        );
    }

    public static List<ClientRespuestaDto> toClientRespuestaDtos(List<ThriftRespuestaDto> thriftDtos) {
        List<ClientRespuestaDto> clientDtos = new ArrayList<>(thriftDtos.size());
        for (ThriftRespuestaDto thriftDto : thriftDtos) {
            clientDtos.add(toClientRespuestaDto(thriftDto));
        }
        return clientDtos;
    }
}