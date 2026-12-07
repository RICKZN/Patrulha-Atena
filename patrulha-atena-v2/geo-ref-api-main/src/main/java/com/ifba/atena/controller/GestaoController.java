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
    private final AgressorRepository agressorRepo;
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

    @PatchMapping("/usuarios/{id}/localizacao")
    public ResponseEntity<?> atualizarLocalizacaoAssistida(@PathVariable Long id,
            @RequestBody Map<String, Object> body, Authentication auth) {
        Usuario solicitante = usuarioRepo.findByEmail(auth.getName()).orElse(null);
        if (solicitante == null || (!solicitante.getId().equals(id)
                && solicitante.getPerfil() != Usuario.Perfil.AGENTE)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Double latitude = numero(body.get("latitude"));
        Double longitude = numero(body.get("longitude"));
        if (latitude == null || longitude == null || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Coordenadas inválidas."));
        }
        return usuarioRepo.findById(id).map(vitima -> {
            if (vitima.getPerfil() != Usuario.Perfil.VITIMA) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Assistida não encontrada."));
            }
            vitima.setUltimaLatitude(latitude);
            vitima.setUltimaLongitude(longitude);
            usuarioRepo.save(vitima);
            return ResponseEntity.noContent().build();
        }).orElse(ResponseEntity.notFound().build());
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

    // --- AGRESSORES E LOCALIZAÇÃO CADASTRADA ---
    @GetMapping("/agressores/mapa")
    public List<Map<String, Object>> listarAgressoresParaMapa() {
        return agressorRepo.findAll().stream().map(this::resumoAgressor).toList();
    }

    @GetMapping("/agressores/vitima/{vitimaId}")
    public ResponseEntity<?> listarAgressoresDaVitima(@PathVariable Long vitimaId, Authentication auth) {
        Usuario solicitante = usuarioRepo.findByEmail(auth.getName()).orElse(null);
        boolean agente = auth.getAuthorities().stream().anyMatch(a -> "ROLE_AGENTE".equals(a.getAuthority()));
        if (solicitante == null || (!agente && !solicitante.getId().equals(vitimaId))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(agressorRepo.findByVitimaId(vitimaId).stream().map(this::resumoAgressor).toList());
    }

    @PostMapping("/agressores")
    public ResponseEntity<?> cadastrarAgressor(@RequestBody Map<String, Object> body, Authentication auth) {
        String nome = body.get("nome") != null ? body.get("nome").toString().trim() : "";
        String endereco = body.get("endereco") != null ? body.get("endereco").toString().trim() : "";
        Double latitude = numero(body.get("latitude"));
        Double longitude = numero(body.get("longitude"));
        Long vitimaId = numeroLong(body.get("vitimaId"));
        if (nome.isBlank() || endereco.isBlank() || latitude == null || longitude == null
                || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180 || vitimaId == null) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Informe nome, endereço, coordenadas e assistida vinculada."));
        }
        Usuario vitima = usuarioRepo.findById(vitimaId).orElse(null);
        if (vitima == null || vitima.getPerfil() != Usuario.Perfil.VITIMA) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Assistida não encontrada."));
        }

        Agressor agressor = new Agressor();
        agressor.setNome(nome);
        agressor.setCpf(body.get("cpf") != null ? body.get("cpf").toString() : null);
        agressor.setEndereco(endereco);
        agressor.setLatitude(latitude);
        agressor.setLongitude(longitude);
        agressor.setVitima(vitima);
        Agressor salvo = agressorRepo.save(agressor);
        auditoriaService.registrar(auth.getName(), "CADASTRO_AGRESSOR", "Cadastrado agressor vinculado à assistida ID: " + vitimaId);
        return ResponseEntity.ok(resumoAgressor(salvo));
    }

    @DeleteMapping("/agressores/{id}")
    public ResponseEntity<Void> deletarAgressor(@PathVariable Long id, Authentication auth) {
        return agressorRepo.findById(id).map(agressor -> {
            agressorRepo.delete(agressor);
            auditoriaService.registrar(auth.getName(), "EXCLUSAO_AGRESSOR", "Excluído agressor ID: " + id);
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }

    private Map<String, Object> resumoAgressor(Agressor agressor) {
        Map<String, Object> resumo = new HashMap<>();
        resumo.put("id", agressor.getId());
        resumo.put("nome", agressor.getNome());
        resumo.put("endereco", agressor.getEndereco());
        resumo.put("latitude", agressor.getLatitude());
        resumo.put("longitude", agressor.getLongitude());
        resumo.put("vitimaId", agressor.getVitima() != null ? agressor.getVitima().getId() : null);
        resumo.put("vitimaNome", agressor.getVitima() != null ? agressor.getVitima().getNome() : null);
        return resumo;
    }

    private Double numero(Object valor) {
        if (valor instanceof Number n) return n.doubleValue();
        try { return valor != null ? Double.valueOf(valor.toString()) : null; }
        catch (NumberFormatException e) { return null; }
    }

    private Long numeroLong(Object valor) {
        if (valor instanceof Number n) return n.longValue();
        try { return valor != null ? Long.valueOf(valor.toString()) : null; }
        catch (NumberFormatException e) { return null; }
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
    public ResponseEntity<?> listarMensagensVitima(@PathVariable Long vitimaId, Authentication auth) {
        Usuario solicitante = usuarioRepo.findByEmail(auth.getName()).orElse(null);
        boolean agente = auth.getAuthorities().stream().anyMatch(a -> "ROLE_AGENTE".equals(a.getAuthority()));
        if (solicitante == null || (!agente && !solicitante.getId().equals(vitimaId))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!usuarioRepo.existsById(vitimaId)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(mensagemRepo.findByVitimaIdOrderByDataHoraAsc(vitimaId));
    }

    @GetMapping("/mensagens")
    public ResponseEntity<?> listarTodasMensagens(Authentication auth) {
        boolean agente = auth.getAuthorities().stream().anyMatch(a -> "ROLE_AGENTE".equals(a.getAuthority()));
        return agente ? ResponseEntity.ok(mensagemRepo.findAllByOrderByDataHoraDesc())
                : ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @PostMapping("/mensagens")
    public ResponseEntity<?> enviarMensagem(@RequestBody Map<String, Object> body, Authentication auth) {
        Usuario remetente = usuarioRepo.findByEmail(auth.getName()).orElse(null);
        Long vitimaId = numeroLong(body.get("vitimaId"));
        if (remetente == null || vitimaId == null || body.get("conteudo") == null
                || body.get("conteudo").toString().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Informe a mensagem e a assistida."));
        }
        boolean agente = auth.getAuthorities().stream().anyMatch(a -> "ROLE_AGENTE".equals(a.getAuthority()));
        if (!agente && !remetente.getId().equals(vitimaId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Usuario vitima = usuarioRepo.findById(vitimaId).orElse(null);
        if (vitima == null || vitima.getPerfil() != Usuario.Perfil.VITIMA) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Assistida não encontrada."));
        }

        MensagemComunicacao msg = new MensagemComunicacao();
        msg.setRemetente(remetente);
        msg.setVitima(vitima);
        msg.setConteudo(body.get("conteudo").toString());
        return ResponseEntity.ok(mensagemRepo.save(msg));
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
