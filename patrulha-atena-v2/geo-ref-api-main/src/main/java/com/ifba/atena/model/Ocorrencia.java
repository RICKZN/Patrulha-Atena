package com.ifba.atena.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
public class Ocorrencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String descricao;
    private String bairro;
    private String nivelRisco; // BAIXO, MEDIO, ALTO, CRITICO
    private String status;     // ABERTA, EM_ATENDIMENTO, CONCLUIDA

    @Embedded
    private CoordenadasGeo coordenadas;

    private LocalDateTime dataHora = LocalDateTime.now();

    // Notificacao critica exigida no Relato do Problema (Documento de Visao)
    private boolean possuiMedidaProtetivaAtiva;
    private String observacaoAgente;

    @ManyToOne
    @JoinColumn(name = "vitima_id")
    private Usuario vitima;

    @ManyToOne
    @JoinColumn(name = "agente_id")
    private Usuario agenteResponsavel;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CoordenadasGeo {
        private Double latitude;
        private Double longitude;
    }
}
