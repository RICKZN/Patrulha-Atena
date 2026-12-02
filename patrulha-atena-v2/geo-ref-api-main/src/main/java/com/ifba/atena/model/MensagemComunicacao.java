package com.ifba.atena.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class MensagemComunicacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "remetente_id")
    private Usuario remetente;

    @ManyToOne
    @JoinColumn(name = "vitima_id")
    private Usuario vitima;

    private String conteudo;
    private LocalDateTime dataHora = LocalDateTime.now();
    private boolean lida = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getRemetente() { return remetente; }
    public void setRemetente(Usuario remetente) { this.remetente = remetente; }

    public Usuario getVitima() { return vitima; }
    public void setVitima(Usuario vitima) { this.vitima = vitima; }

    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public boolean isLida() { return lida; }
    public boolean getLida() { return lida; }
    public void setLida(boolean lida) { this.lida = lida; }
}
