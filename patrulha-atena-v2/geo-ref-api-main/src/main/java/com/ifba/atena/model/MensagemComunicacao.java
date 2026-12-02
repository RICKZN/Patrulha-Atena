package com.ifba.atena.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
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
}
