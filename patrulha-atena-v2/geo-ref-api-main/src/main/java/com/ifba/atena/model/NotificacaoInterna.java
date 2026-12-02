package com.ifba.atena.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class NotificacaoInterna {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String mensagem;
    private String tipo; // ALERTA_MEDIDA, OCORRENCIA, SISTEMA
    private boolean lida = false;
    private LocalDateTime dataHora = LocalDateTime.now();
}
