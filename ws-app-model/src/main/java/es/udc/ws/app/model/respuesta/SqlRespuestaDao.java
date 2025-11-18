package es.udc.ws.app.model.respuesta;

import es.udc.ws.util.exceptions.InstanceNotFoundException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface SqlRespuestaDao {
    Respuesta create(Connection connection, Respuesta respuesta);
    Respuesta find(Connection connection, long idRespuesta) throws InstanceNotFoundException;
    List<Respuesta> findByEncuesta(Connection connection, long idEncuesta, boolean soloPositivas);
    Respuesta haRespondido(Connection connection, long idEncuesta, String emailEmpleado);
    void update(Connection connection, Respuesta respuesta) throws InstanceNotFoundException;
    void remove(Connection connection, long idRespuesta) throws InstanceNotFoundException;
}
