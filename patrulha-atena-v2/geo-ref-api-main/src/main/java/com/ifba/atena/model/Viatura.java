package com.ifba.atena.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "viaturas")
public class Viatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String prefixo;
    private String placa;
    private String policiaisResponsaveis;
    private String areaCobertura;
    private Double latitudeAtual;
    private Double longitudeAtual;
    private boolean emRonda;
    private LocalDateTime ultimaAtualizacao = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPrefixo() { return prefixo; }
    public void setPrefixo(String prefixo) { this.prefixo = prefixo; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getPoliciaisResponsaveis() { return policiaisResponsaveis; }
    public void setPoliciaisResponsaveis(String policiaisResponsaveis) { this.policiaisResponsaveis = policiaisResponsaveis; }

    public String getAreaCobertura() { return areaCobertura; }
    public void setAreaCobertura(String areaCobertura) { this.areaCobertura = areaCobertura; }

    public Double getLatitudeAtual() { return latitudeAtual; }
    public void setLatitudeAtual(Double latitudeAtual) { this.latitudeAtual = latitudeAtual; }

    public Double getLongitudeAtual() { return longitudeAtual; }
    public void setLongitudeAtual(Double longitudeAtual) { this.longitudeAtual = longitudeAtual; }

    public boolean isEmRonda() { return emRonda; }
    public boolean getEmRonda() { return emRonda; }
    public void setEmRonda(boolean emRonda) { this.emRonda = emRonda; }

    public LocalDateTime getUltimaAtualizacao() { return ultimaAtualizacao; }
    public void setUltimaAtualizacao(LocalDateTime ultimaAtualizacao) { this.ultimaAtualizacao = ultimaAtualizacao; }
}
