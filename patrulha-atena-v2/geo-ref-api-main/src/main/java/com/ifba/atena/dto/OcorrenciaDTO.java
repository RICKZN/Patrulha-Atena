package com.ifba.atena.dto;

import lombok.Data;

@Data
public class OcorrenciaDTO {
    private String titulo;
    private String descricao;
    private String bairro;
    private String nivelRisco;
    private Double latitude;
    private Double longitude;
    private Long vitimaId;
}
