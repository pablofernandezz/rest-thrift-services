package es.udc.ws.app.restservice.dto;

public class RestRespuestaDto {

    private Long idRespuesta;
    private Long idEncuesta;
    private String emailEmpleado;
    private boolean positiva;
    private String fechaRespuesta;

    public RestRespuestaDto() {
    }

    public RestRespuestaDto(Long idRespuesta, Long idEncuesta, String emailEmpleado,
                            boolean positiva, String fechaRespuesta) {
        this.idRespuesta = idRespuesta;
        this.idEncuesta = idEncuesta;
        this.emailEmpleado = emailEmpleado;
        this.positiva = positiva;
        this.fechaRespuesta = fechaRespuesta;
    }

    public Long getIdRespuesta() {
        return idRespuesta;
    }

    public void setIdRespuesta(Long idRespuesta) {
        this.idRespuesta = idRespuesta;
    }

    public Long getIdEncuesta() {
        return idEncuesta;
    }

    public void setIdEncuesta(Long idEncuesta) {
        this.idEncuesta = idEncuesta;
    }

    public String getEmailEmpleado() {
        return emailEmpleado;
    }

    public void setEmailEmpleado(String emailEmpleado) {
        this.emailEmpleado = emailEmpleado;
    }

    public boolean isPositiva() {
        return positiva;
    }

    public void setPositiva(boolean positiva) {
        this.positiva = positiva;
    }

    public String getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(String fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }

    public Long getEncuestaId() {
        return 0L;
    }
}