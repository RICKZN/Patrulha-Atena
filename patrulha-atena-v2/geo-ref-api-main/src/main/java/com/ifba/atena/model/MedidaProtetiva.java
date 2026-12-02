package com.ifba.atena.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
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
}
