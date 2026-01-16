package es.udc.ws.app.thriftservice;

import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.appservice.exceptions.FechaFinInvalidaException;
import es.udc.ws.app.model.encuesta.Encuesta;
import es.udc.ws.app.thrift.*;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import org.apache.thrift.TException;
import es.udc.ws.app.model.appservice.exceptions.*;
import es.udc.ws.app.model.respuesta.Respuesta;
import es.udc.ws.app.model.appservice.exceptions.EncuestaYaCanceladaException;
import es.udc.ws.app.model.appservice.exceptions.EncuestaYaExpiradaException;

import java.util.List;

public class ThriftAppServiceImpl implements ThriftAppService.Iface {

    // [FUNC-1] Crear Encuesta
    @Override
    public long addEncuesta(ThriftEncuestaDto encuestaDto) throws ThriftInputValidationException, ThriftFechaFinInvalidaException, TException {

        Encuesta encuesta = EncuestaToThriftEncuestaDtoConversor.toEncuesta(encuestaDto);

        try {
            Encuesta createdEncuesta = AppServiceFactory.getService().createEncuesta(encuesta);
            return createdEncuesta.getEncuestaId();

        } catch (InputValidationException e) {
            throw new ThriftInputValidationException(e.getMessage());
        } catch (FechaFinInvalidaException e) {
            throw new ThriftFechaFinInvalidaException(e.getMessage(), e.getFechaFin().toString());
        }
    }

    // [FUNC-2] Buscar Encuestas por palabra clave
    @Override
    public List<ThriftEncuestaDto> findEncuestas(String palabraClave, boolean soloFuturas) {
        List<Encuesta> encuestas = AppServiceFactory.getService().findEncuestas(palabraClave, soloFuturas);
        return EncuestaToThriftEncuestaDtoConversor.toThriftEncuestaDtos(encuestas);
    }
}
