package es.udc.ws.app.model.respuesta;

public class SqlRespuestaDaoFactory {
    private final static String CLASS_NAME_PARAMETER="SqlRespuestaDaoFactory.className";
    static SqlRespuestaDao dao = null;

    private SqlRespuestaDaoFactory() {}

    @SuppressWarnings("unchecked")
    private static SqlRespuestaDao getInstance(){
        try{
            String daoClassName= "es.udc.ws.app.model.respuesta.Jdbc3CcSqlRespuestaDao"; // Implementación por defecto
            Class<SqlRespuestaDao> daoClass = (Class<SqlRespuestaDao>) Class.forName(daoClassName);
            return daoClass.getDeclaredConstructor().newInstance();
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    public synchronized static SqlRespuestaDao getDao() {
        if (dao == null) {
            dao = getInstance();
        }
        return dao;
    }
}
