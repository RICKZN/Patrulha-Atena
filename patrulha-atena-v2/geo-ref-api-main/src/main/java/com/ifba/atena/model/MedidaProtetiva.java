package com.ifba.atena.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class MedidaProtetiva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroProcesso;
    private String nomeAgressor;
    private String cpfAgressor;
    private Double raioRestricaoMetros;
    private LocalDate dataEmissao;
    private LocalDate dataValidade;
    private String observacoes;
    private boolean ativa = true;

    @ManyToOne
    @JoinColumn(name = "vitima_id")
    private Usuario vitima;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroProcesso() { return numeroProcesso; }
    public void setNumeroProcesso(String numeroProcesso) { this.numeroProcesso = numeroProcesso; }

    public String getNomeAgressor() { return nomeAgressor; }
    public void setNomeAgressor(String nomeAgressor) { this.nomeAgressor = nomeAgressor; }

    public String getCpfAgressor() { return cpfAgressor; }
    public void setCpfAgressor(String cpfAgressor) { this.cpfAgressor = cpfAgressor; }

    public Double getRaioRestricaoMetros() { return raioRestricaoMetros; }
    public void setRaioRestricaoMetros(Double raioRestricaoMetros) { this.raioRestricaoMetros = raioRestricaoMetros; }

    public LocalDate getDataEmissao() { return dataEmissao; }
    public void setDataEmissao(LocalDate dataEmissao) { this.dataEmissao = dataEmissao; }

    public LocalDate getDataValidade() { return dataValidade; }
    public void setDataValidade(LocalDate dataValidade) { this.dataValidade = dataValidade; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public boolean isAtiva() { return ativa; }
    public boolean getAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }

    public Usuario getVitima() { return vitima; }
    public void setVitima(Usuario vitima) { this.vitima = vitima; }
}
