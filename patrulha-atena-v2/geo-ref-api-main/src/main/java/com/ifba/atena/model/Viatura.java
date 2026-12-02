package com.ifba.atena.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Viatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String prefixo;              // Ex: RMP-01
    private String placa;
    private String policiaisResponsaveis; // Ex: Cb. Helena / Sd. Andrade
    private String areaCobertura;        // Ex: Centro / Sao Felix - Brumado
    private Double latitudeAtual;
    private Double longitudeAtual;
    private boolean emRonda = true;
    private LocalDateTime ultimaAtualizacao = LocalDateTime.now();
}
