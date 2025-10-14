package es.udc.ws.app.model.encuesta;

import es.udc.ws.util.exceptions.InstanceNotFoundException;
import java.sql.Connection;
import java.util.List;

public interface SqlEncuestaDao {

    Encuesta create(Connection connection, Encuesta encuesta);

    Encuesta find(Connection connection, Long id_encuesta) throws InstanceNotFoundException;

    List<Encuesta> findByKeywords(Connection connection, String keywords, boolean futureOnly);

    void update(Connection connection, Encuesta encuesta) throws InstanceNotFoundException;

    void remove(Connection connection, Long id_encuesta) throws InstanceNotFoundException;

}
