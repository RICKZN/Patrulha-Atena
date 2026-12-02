package com.ifba.atena.dto;

public class OcorrenciaDTO {
    private String titulo;
    private String descricao;
    private String bairro;
    private String nivelRisco;
    private Double latitude;
    private Double longitude;
    private Long vitimaId;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getNivelRisco() { return nivelRisco; }
    public void setNivelRisco(String nivelRisco) { this.nivelRisco = nivelRisco; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Long getVitimaId() { return vitimaId; }
    public void setVitimaId(Long vitimaId) { this.vitimaId = vitimaId; }
}
