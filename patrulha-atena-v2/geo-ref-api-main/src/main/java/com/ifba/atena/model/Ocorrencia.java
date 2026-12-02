package com.ifba.atena.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }

    public String getNivelRisco() { return nivelRisco; }
    public void setNivelRisco(String nivelRisco) { this.nivelRisco = nivelRisco; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public CoordenadasGeo getCoordenadas() { return coordenadas; }
    public void setCoordenadas(CoordenadasGeo coordenadas) { this.coordenadas = coordenadas; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public boolean isPossuiMedidaProtetivaAtiva() { return possuiMedidaProtetivaAtiva; }
    public boolean getPossuiMedidaProtetivaAtiva() { return possuiMedidaProtetivaAtiva; }
    public void setPossuiMedidaProtetivaAtiva(boolean possuiMedidaProtetivaAtiva) { this.possuiMedidaProtetivaAtiva = possuiMedidaProtetivaAtiva; }

    public String getObservacaoAgente() { return observacaoAgente; }
    public void setObservacaoAgente(String observacaoAgente) { this.observacaoAgente = observacaoAgente; }

    public Usuario getVitima() { return vitima; }
    public void setVitima(Usuario vitima) { this.vitima = vitima; }

    public Usuario getAgenteResponsavel() { return agenteResponsavel; }
    public void setAgenteResponsavel(Usuario agenteResponsavel) { this.agenteResponsavel = agenteResponsavel; }

    @Embeddable
    public static class CoordenadasGeo {
        private Double latitude;
        private Double longitude;

        public CoordenadasGeo() {}

        public CoordenadasGeo(Double latitude, Double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }

        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
    }
}
