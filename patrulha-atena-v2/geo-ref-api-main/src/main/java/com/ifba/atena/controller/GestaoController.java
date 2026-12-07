package com.ifba.atena.controller;

import com.ifba.atena.model.*;
import com.ifba.atena.repository.*;
import com.ifba.atena.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GestaoController {

    private final UsuarioRepository usuarioRepo;
    private final MedidaProtetivaRepository medidaRepo;
    private final ViaturaRepository viaturaRepo;
    private final MensagemComunicacaoRepository mensagemRepo;
    private final NotificacaoInternaRepository notificacaoRepo;
    private final OcorrenciaRepository ocorrenciaRepo;
    private final LogAtividadeRepository logRepo;
    private final AuditoriaService auditoriaService;
    private final PasswordEncoder passwordEncoder;

    // --- USUARIOS / ASSISTIDAS ---
    @GetMapping("/usuarios/vitimas")
    public List<Usuario> listarVitimas() {
        return usuarioRepo.findByPerfil(Usuario.Perfil.VITIMA);
    }

    @PostMapping("/usuarios")
    public Usuario cadastrarCliente(@RequestBody Usuario u, Authentication auth) {
        u.setSenha(passwordEncoder.encode(u.getSenha() != null ? u.getSenha() : "123456"));
        if (u.getPerfil() == null) u.setPerfil(Usuario.Perfil.VITIMA);
        Usuario salvo = usuarioRepo.save(u);
        auditoriaService.registrar(auth.getName(), "CADASTRO_ASSISTIDA", "Cadastrada: " + salvo.getNome());
        return salvo;
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<?> deletarAssistida(@PathVariable Long id, Authentication auth) {
        return usuarioRepo.findById(id).map(u -> {
            try {
                usuarioRepo.delete(u);
                auditoriaService.registrar(auth.getName(), "EXCLUSAO_ASSISTIDA", "Excluída: " + u.getNome());
                return ResponseEntity.noContent().build();
            } catch (DataIntegrityViolationException e) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("erro", "Não é possível excluir esta assistida pois ela possui ocorrências, medidas ou mensagens vinculadas."));
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    // --- MEDIDAS PROTETIVAS ---
    @GetMapping("/medidas")
    public List<MedidaProtetiva> listarMedidas() {
        return medidaRepo.findAll();
    }

    @GetMapping("/medidas/vitima/{vitimaId}")
    public List<MedidaProtetiva> listarMedidasPorVitima(@PathVariable Long vitimaId) {
        return medidaRepo.findByVitimaIdAndAtivaTrue(vitimaId);
    }

@PostMapping("/medidas")
public MedidaProtetiva cadastrarMedida(@RequestBody MedidaProtetiva medida, Authentication auth) {
    medida.setAtiva(true);
    if (medida.getDataEmissao() == null) medida.setDataEmissao(LocalDate.now());
    if (medida.getDataValidade() == null) medida.setDataValidade(LocalDate.now().plusMonths(6));
    MedidaProtetiva salva = medidaRepo.save(medida);
    auditoriaService.registrar(auth.getName(), "CADASTRO_MEDIDA", "Processo: " + salva.getNumeroProcesso());
    return salva;
}

    @DeleteMapping("/medidas/{id}")
    public ResponseEntity<Void> deletarMedida(@PathVariable Long id, Authentication auth) {
        return medidaRepo.findById(id).map(m -> {
            medidaRepo.delete(m);
            auditoriaService.registrar(auth.getName(), "EXCLUSAO_MEDIDA", "Processo excluído: " + m.getNumeroProcesso());
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }

    // --- VIATURAS E PATRULHAMENTO ---
    @GetMapping("/viaturas")
    public List<Viatura> listarViaturas(@RequestParam(required = false) String area) {
        if (area != null && !area.isBlank()) {
            return viaturaRepo.findByAreaCoberturaContainingIgnoreCase(area);
        }
        return viaturaRepo.findAll();
    }

    @GetMapping("/viaturas/posicoes")
    public List<Map<String, Object>> listarPosicoesViaturas() {
        return viaturaRepo.findByEmRondaTrue().stream().map(viatura -> {
            Map<String, Object> posicao = new HashMap<>();
            posicao.put("id", viatura.getId());
            posicao.put("prefixo", viatura.getPrefixo());
            posicao.put("areaCobertura", viatura.getAreaCobertura());
            posicao.put("emRonda", viatura.getEmRonda());
            posicao.put("latitudeAtual", viatura.getLatitudeAtual());
            posicao.put("longitudeAtual", viatura.getLongitudeAtual());
            posicao.put("ultimaAtualizacao", viatura.getUltimaAtualizacao());
            return posicao;
        }).toList();
    }

    @PatchMapping("/viaturas/{id}/localizacao")
    public ResponseEntity<?> atualizarLocalizacaoViatura(
            @PathVariable Long id,
            @RequestBody Map<String, Double> coordenadas) {
        Double latitude = coordenadas.get("latitude");
        Double longitude = coordenadas.get("longitude");
        if (latitude == null || longitude == null
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            return ResponseEntity.badRequest().body("Coordenadas inválidas.");
        }

        Viatura viatura = viaturaRepo.findById(id).orElse(null);
        if (viatura == null) return ResponseEntity.notFound().build();

        viatura.setLatitudeAtual(latitude);
        viatura.setLongitudeAtual(longitude);
        viatura.setUltimaAtualizacao(LocalDateTime.now());
        viaturaRepo.save(viatura);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/viaturas")
    public Viatura cadastrarViatura(@RequestBody Viatura viatura, Authentication auth) {
        viatura.setUltimaAtualizacao(LocalDateTime.now());
        Viatura salva = viaturaRepo.save(viatura);
        auditoriaService.registrar(auth.getName(), "CADASTRO_VIATURA", "Prefixo: " + salva.getPrefixo());
        return salva;
    }

    @DeleteMapping("/viaturas/{id}")
    public ResponseEntity<Void> deletarViatura(@PathVariable Long id, Authentication auth) {
        return viaturaRepo.findById(id).map(v -> {
            viaturaRepo.delete(v);
            auditoriaService.registrar(auth.getName(), "EXCLUSAO_VIATURA", "Prefixo excluído: " + v.getPrefixo());
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }

    // --- COMUNICACAO VITIMA <-> AGENTES ---
    @GetMapping("/mensagens/vitima/{vitimaId}")
    public List<MensagemComunicacao> listarMensagensVitima(@PathVariable Long vitimaId) {
        return mensagemRepo.findByVitimaIdOrderByDataHoraAsc(vitimaId);
    }

    @GetMapping("/mensagens")
    public List<MensagemComunicacao> listarTodasMensagens() {
        return mensagemRepo.findAllByOrderByDataHoraDesc();
    }

    @PostMapping("/mensagens")
    public MensagemComunicacao enviarMensagem(@RequestBody Map<String, Object> body, Authentication auth) {
        Usuario remetente = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        Long vitimaId = Long.valueOf(body.get("vitimaId").toString());
        Usuario vitima = usuarioRepo.findById(vitimaId).orElseThrow();

        MensagemComunicacao msg = new MensagemComunicacao();
        msg.setRemetente(remetente);
        msg.setVitima(vitima);
        msg.setConteudo(body.get("conteudo").toString());
        return mensagemRepo.save(msg);
    }

    // --- NOTIFICACOES INTERNAS ---
    @GetMapping("/notificacoes")
    public List<NotificacaoInterna> listarNotificacoes() {
        return notificacaoRepo.findTop20ByOrderByDataHoraDesc();
    }

    @PatchMapping("/notificacoes/{id}/lida")
    public ResponseEntity<Void> marcarNotificacaoLida(@PathVariable Long id) {
        notificacaoRepo.findById(id).ifPresent(n -> {
            n.setLida(true);
            notificacaoRepo.save(n);
        });
        return ResponseEntity.ok().build();
    }

    // --- RELATORIOS AUTOMATIZADOS (JSON + CSV) ---
    @GetMapping("/relatorios/resumo")
    public Map<String, Object> relatorioResumo() {
        List<Ocorrencia> todas = ocorrenciaRepo.findAll();
        long criticas = todas.stream().filter(Ocorrencia::isPossuiMedidaProtetivaAtiva).count();
        long abertas = todas.stream().filter(o -> "ABERTA".equals(o.getStatus())).count();
        long concluidas = todas.stream().filter(o -> "CONCLUIDA".equals(o.getStatus())).count();

        return Map.of(
                "totalOcorrencias", todas.size(),
                "ocorrenciasComMedidaAtiva", criticas,
                "ocorrenciasAbertas", abertas,
                "ocorrenciasConcluidas", concluidas,
                "viaturasEmRonda", viaturaRepo.findByEmRondaTrue().size(),
                "medidasProtetivasAtivas", medidaRepo.countByAtivaTrue(),
                "vitimasCadastradas", usuarioRepo.findByPerfil(Usuario.Perfil.VITIMA).size()
        );
    }

    @GetMapping(value = "/relatorios/exportar-csv", produces = "text/csv")
    public ResponseEntity<String> exportarRelatorioCsv(Authentication auth) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID;DataHora;Vitima;Bairro;NivelRisco;MedidaProtetivaAtiva;Status;Descricao\n");
        for (Ocorrencia o : ocorrenciaRepo.findByOrderByDataHoraDesc()) {
            sb.append(o.getId()).append(";")
              .append(o.getDataHora()).append(";")
              .append(o.getVitima() != null ? o.getVitima().getNome() : "N/A").append(";")
              .append(o.getBairro()).append(";")
              .append(o.getNivelRisco()).append(";")
              .append(o.isPossuiMedidaProtetivaAtiva() ? "SIM" : "NAO").append(";")
              .append(o.getStatus()).append(";")
              .append(o.getDescricao() != null ? o.getDescricao().replace(";", ",") : "")
              .append("\n");
        }
        auditoriaService.registrar(auth.getName(), "EXPORTACAO_RELATORIO_CSV", "Relatorio de ocorrencias exportado");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio-patrulha-atena.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(sb.toString());
    }

    // --- LOGS DE AUDITORIA (LGPD) ---
    @GetMapping("/auditoria")
    public List<LogAtividade> listarLogs() {
        return logRepo.findTop50ByOrderByDataHoraDesc();
    }
}
