package es.udc.ws.app.client.service.dto;

import java.time.LocalDateTime;

public class ClientEncuestaDto {

    private Long encuestaId;
    private String pregunta;
    private String fechaFinalizacion;
    private boolean cancelado;
    private int respPositivas;
    private int respNegativas;
    private int respuestasTotales;

    public ClientEncuestaDto(Long encuestaId, String pregunta, LocalDateTime fechaFin, boolean cancelado, int respPositivas, int respNegativas) {
        this.encuestaId = encuestaId;
        this.pregunta = pregunta;
        this.fechaFinalizacion = (fechaFin != null) ? fechaFin.toString() : null;
        this.cancelado = cancelado;
        this.respPositivas = respPositivas;
        this.respNegativas = respNegativas;
        this.respuestasTotales = respPositivas + respNegativas;
    }

    public ClientEncuestaDto(Long encuestaId, String pregunta, String fechaFinalizacion, boolean cancelado, int respPositivas, int respNegativas) {
        this.encuestaId = encuestaId;
        this.pregunta = pregunta;
        this.fechaFinalizacion = fechaFinalizacion;
        this.cancelado = cancelado;
        this.respPositivas = respPositivas;
        this.respNegativas = respNegativas;
        this.respuestasTotales = respPositivas + respNegativas;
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
        return respPositivas;
    }

    public void setRespuestasPositivas(int respPositivas) {
        this.respPositivas = respPositivas;
        this.respuestasTotales = this.respPositivas + this.respNegativas;   // recalcular total si cambia las resp pos
    }

    public int getRespuestasNegativas() {
        return respNegativas;
    }

    public void setRespuestasNegativas(int respNegativas) {
        this.respNegativas = respNegativas;
        this.respuestasTotales = this.respPositivas + this.respNegativas; //recalculamos si se cambian las resp neg
    }

    public int getRespuestasTotales() {return respuestasTotales;}

    @Override
    public String toString() {
        return "ClientEncuestaDto [encuestaId=" + encuestaId + ", pregunta=" + pregunta + ", fechaFinalizacion="
                + fechaFinalizacion + ", cancelado=" + cancelado + ", respPositivas=" + respPositivas
                + ", respNegativas=" + respNegativas + "]";
    }
}