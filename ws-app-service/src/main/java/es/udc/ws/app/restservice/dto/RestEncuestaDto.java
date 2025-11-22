package es.udc.ws.app.restservice.dto;

public class RestEncuestaDto {

    private Long encuestaId;
    private String pregunta;
    private String fechaCreacion;
    private String fechaFinalizacion;
    private boolean cancelado;
    private int respuestasPositivas;
    private int respuestasNegativas;

    public RestEncuestaDto() {
    }

    public RestEncuestaDto(Long encuestaId, String pregunta, String fechaCreacion,
                           String fechaFinalizacion, boolean cancelado,
                           int respuestasPositivas, int respuestasNegativas) {
        this.encuestaId = encuestaId;
        this.pregunta = pregunta;
        this.fechaCreacion = fechaCreacion;
        this.fechaFinalizacion = fechaFinalizacion;
        this.cancelado = cancelado;
        this.respuestasPositivas = respuestasPositivas;
        this.respuestasNegativas = respuestasNegativas;
    }

    public Long getEncuestaId() {
        return encuestaId;
    }

    public void setEncuestaId(Long encuestaId) {
        this.encuestaId = encuestaId;
    }

    public String getPregunta() {
        return pregunta;
    }

    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getFechaFinalizacion() {
        return fechaFinalizacion;
    }

    public void setFechaFinalizacion(String fechaFinalizacion) {
        this.fechaFinalizacion = fechaFinalizacion;
    }

    public boolean isCancelado() {
        return cancelado;
    }

    public void setCancelado(boolean cancelado) {
        this.cancelado = cancelado;
    }

    public int getRespuestasPositivas() {
        return respuestasPositivas;
    }

    public void setRespuestasPositivas(int respuestasPositivas) {
        this.respuestasPositivas = respuestasPositivas;
    }

    public int getRespuestasNegativas() {
        return respuestasNegativas;
    }

    public void setRespuestasNegativas(int respuestasNegativas) {
        this.respuestasNegativas = respuestasNegativas;
    }
}