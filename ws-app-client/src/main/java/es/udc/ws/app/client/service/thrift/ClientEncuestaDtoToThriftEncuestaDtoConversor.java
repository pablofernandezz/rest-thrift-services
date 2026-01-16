package es.udc.ws.app.client.service.thrift;

import es.udc.ws.app.client.service.dto.ClientEncuestaDto;
import es.udc.ws.app.thrift.ThriftEncuestaDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClientEncuestaDtoToThriftEncuestaDtoConversor {

    public static ThriftEncuestaDto toThriftEncuestaDto(ClientEncuestaDto clientDto) {
        return new ThriftEncuestaDto(
                clientDto.getEncuestaId() != null ? clientDto.getEncuestaId() : -1,
                clientDto.getPregunta(),
                clientDto.getFechaFinalizacion().toString(),
                clientDto.isCancelado(),
                clientDto.getRespuestasPositivas(),
                clientDto.getRespuestasNegativas(),
                clientDto.getRespuestasPositivas() + clientDto.getRespuestasNegativas()
        );
    }

    public static ClientEncuestaDto toClientEncuestaDto(ThriftEncuestaDto thriftDto) {
        return new ClientEncuestaDto(
                thriftDto.getEncuestaId(),
                thriftDto.getPregunta(),
                LocalDateTime.parse(thriftDto.getFechaFinalizacion()),
                thriftDto.isCancelado(),
                thriftDto.getRespuestasPositivas(),
                thriftDto.getRespuestasNegativas()
        );
    }

    public static List<ClientEncuestaDto> toClientEncuestaDtos(List<ThriftEncuestaDto> thriftDtos) {
        List<ClientEncuestaDto> clientDtos = new ArrayList<>(thriftDtos.size());
        for (ThriftEncuestaDto thriftDto : thriftDtos) {
            clientDtos.add(toClientEncuestaDto(thriftDto));
        }
        return clientDtos;
    }
}