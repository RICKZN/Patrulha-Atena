package com.ifba.atena.controller;

import com.ifba.atena.dto.OcorrenciaDTO;
import com.ifba.atena.model.Ocorrencia;
import com.ifba.atena.repository.OcorrenciaRepository;
import com.ifba.atena.service.AuditoriaService;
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
    private final OcorrenciaRepository ocorrenciaRepo;
    private final AuditoriaService auditoriaService;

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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id, Authentication auth) {
        return ocorrenciaRepo.findById(id).map(o -> {
            ocorrenciaRepo.delete(o);
            String usuario = auth != null ? auth.getName() : "sistema";
            auditoriaService.registrar(usuario, "EXCLUSAO_OCORRENCIA", "Ocorrência excluída ID: " + id);
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
