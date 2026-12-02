package com.ifba.atena.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Column(unique = true, nullable = false)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;

    private String cpf;
    private String telefone;
    private String endereco;
    private Double ultimaLatitude;
    private Double ultimaLongitude;
    private LocalDateTime ultimoAcesso;

    @Enumerated(EnumType.STRING)
    private Perfil perfil; // AGENTE (gerente/policial) ou VITIMA (civil/assistida)

    public enum Perfil {
        AGENTE, VITIMA
    }
}
