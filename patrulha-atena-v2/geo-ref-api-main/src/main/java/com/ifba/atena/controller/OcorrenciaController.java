package com.ifba.atena.controller;

import com.ifba.atena.dto.OcorrenciaDTO;
import com.ifba.atena.model.Ocorrencia;
import com.ifba.atena.service.OcorrenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ocorrencias")
@RequiredArgsConstructor
public class OcorrenciaController {

    private final OcorrenciaService ocorrenciaService;

    @PostMapping
    public ResponseEntity<Ocorrencia> criar(@RequestBody OcorrenciaDTO dto, Authentication auth) {
        String email = auth != null ? auth.getName() : "anonimo";
        return ResponseEntity.ok(ocorrenciaService.registrar(dto, email));
    }

    @GetMapping
    public List<Ocorrencia> listar() {
        return ocorrenciaService.listarTodas();
    }

    @GetMapping("/vitima/{vitimaId}")
    public List<Ocorrencia> listarPorVitima(@PathVariable Long vitimaId) {
        return ocorrenciaService.listarPorVitima(vitimaId);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Ocorrencia> atualizarStatus(@PathVariable Long id,
                                                      @RequestBody Map<String, String> body,
                                                      Authentication auth) {
        String status = body.getOrDefault("status", "EM_ATENDIMENTO");
        String obs = body.get("observacaoAgente");
        return ResponseEntity.ok(ocorrenciaService.atualizarStatus(id, status, obs, auth.getName()));
    }
}
