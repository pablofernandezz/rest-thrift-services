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

    // [TT-2] Func-3: Buscar Encuesta por ID
    @Override
    public ThriftEncuestaDto findEncuesta(long encuestaId) throws ThriftInstanceNotFoundException, TException {
        try {
            Encuesta encuesta = AppServiceFactory.getService().findEncuesta(encuestaId);
            return EncuestaToThriftEncuestaDtoConversor.toThriftEncuestaDto(encuesta);
        } catch (InstanceNotFoundException e) {
            throw new ThriftInstanceNotFoundException(e.getInstanceId().toString(),
                    e.getInstanceType().substring(e.getInstanceType().lastIndexOf('.') + 1));
        }
    }

    // [TT-2] Func-4: Responder Encuesta
    @Override
    public ThriftRespuestaDto responderEncuesta(long encuestaId, String emailEmpleado, boolean esPositiva)
            throws ThriftInputValidationException, ThriftInstanceNotFoundException,
            ThriftEncuestaCanceladaException, ThriftFechaDeRespuestaExpiradaException, TException {
        try {
            Respuesta respuesta = AppServiceFactory.getService().responderEncuesta(encuestaId, emailEmpleado, esPositiva);
            return RespuestaToThriftRespuestaDtoConversor.toThriftRespuestaDto(respuesta);

        } catch (InputValidationException e) {
            throw new ThriftInputValidationException(e.getMessage());
        } catch (InstanceNotFoundException e) {
            throw new ThriftInstanceNotFoundException(e.getInstanceId().toString(),
                    e.getInstanceType().substring(e.getInstanceType().lastIndexOf('.') + 1));
        } catch (es.udc.ws.app.model.appservice.exceptions.EncuestaCanceladaException e) {
            throw new ThriftEncuestaCanceladaException(e.getEncuestaId());
        } catch (es.udc.ws.app.model.appservice.exceptions.FechaDeRespuestaExpiradaException e) {
            throw new ThriftFechaDeRespuestaExpiradaException(e.getEncuestaId(), e.getFechaFin().toString());
        }
    }

    // [FUNC-5] Cancelar Encuesta
    @Override
    public void cancelarEncuesta(long encuestaId) throws ThriftInstanceNotFoundException, ThriftEncuestaYaCanceladaException, ThriftEncuestaYaExpiradaException, TException {
        try {
            AppServiceFactory.getService().cancelarEncuesta(encuestaId);
        } catch (InstanceNotFoundException e) {
            throw new ThriftInstanceNotFoundException(e.getInstanceId().toString(),
                    e.getInstanceType().substring(e.getInstanceType().lastIndexOf('.') + 1));
        } catch (EncuestaYaCanceladaException e) {
            throw new ThriftEncuestaYaCanceladaException(e.getEncuestaId());
        } catch (EncuestaYaExpiradaException e) {
            throw new ThriftEncuestaYaExpiradaException(e.getEncuestaId());
        }
    }

    // [FUNC-6] Obtener Respuestas
    @Override
    public List<ThriftRespuestaDto> getRespuestas(long encuestaId, boolean soloPositivas) throws ThriftInstanceNotFoundException, TException {
        try {
            List<Respuesta> respuestas = AppServiceFactory.getService().getRespuestas(encuestaId, soloPositivas);
            return RespuestaToThriftRespuestaDtoConversor.toThriftRespuestaDtos(respuestas);
        } catch (InstanceNotFoundException e) {
            throw new ThriftInstanceNotFoundException(e.getInstanceId().toString(),
                    e.getInstanceType().substring(e.getInstanceType().lastIndexOf('.') + 1));
        }
    }
}
