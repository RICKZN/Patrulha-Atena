package com.ifba.atena.service;

import com.ifba.atena.dto.OcorrenciaDTO;
import com.ifba.atena.model.*;
import com.ifba.atena.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OcorrenciaService {

    private final OcorrenciaRepository ocorrenciaRepo;
    private final UsuarioRepository usuarioRepo;
    private final MedidaProtetivaRepository medidaRepo;
    private final NotificacaoInternaRepository notificacaoRepo;
    private final AuditoriaService auditoriaService;

    public Ocorrencia registrar(OcorrenciaDTO dto, String emailSolicitante) {
        Ocorrencia oc = new Ocorrencia();
        oc.setTitulo(dto.getTitulo() != null ? dto.getTitulo() : "Acionamento de Emergencia");
        oc.setDescricao(dto.getDescricao());
        oc.setBairro(dto.getBairro() != null ? dto.getBairro() : "Brumado - BA");
        oc.setStatus("ABERTA");
        oc.setCoordenadas(new Ocorrencia.CoordenadasGeo(dto.getLatitude(), dto.getLongitude()));

        boolean temMedida = false;
        if (dto.getVitimaId() != null) {
            Usuario vitima = usuarioRepo.findById(dto.getVitimaId()).orElse(null);
            if (vitima != null) {
                oc.setVitima(vitima);
                vitima.setUltimaLatitude(dto.getLatitude());
                vitima.setUltimaLongitude(dto.getLongitude());
                vitima.setUltimoAcesso(LocalDateTime.now());
                usuarioRepo.save(vitima);

                List<MedidaProtetiva> medidas = medidaRepo.findByVitimaIdAndAtivaTrue(vitima.getId());
                temMedida = !medidas.isEmpty();
            }
        }

        oc.setPossuiMedidaProtetivaAtiva(temMedida);
        oc.setNivelRisco(temMedida ? "CRITICO" : (dto.getNivelRisco() != null ? dto.getNivelRisco() : "ALTO"));

        Ocorrencia salva = ocorrenciaRepo.save(oc);

        // Gera notificacao interna para os agentes da Ronda Maria da Penha
        NotificacaoInterna notif = new NotificacaoInterna();
        notif.setTipo(temMedida ? "ALERTA_MEDIDA" : "OCORRENCIA");
        notif.setTitulo(temMedida
                ? "ALERTA CRITICO: Vitima com Medida Protetiva Ativa!"
                : "Nova ocorrencia registrada (#" + salva.getId() + ")");
        notif.setMensagem("Bairro: " + salva.getBairro() + " | " + salva.getDescricao());
        notificacaoRepo.save(notif);

        auditoriaService.registrar(emailSolicitante, "REGISTRO_OCORRENCIA",
                "Ocorrencia #" + salva.getId() + " | Medida Ativa: " + temMedida);

        return salva;
    }

    public List<Ocorrencia> listarTodas() {
        return ocorrenciaRepo.findByOrderByDataHoraDesc();
    }

    public List<Ocorrencia> listarPorVitima(Long vitimaId) {
        return ocorrenciaRepo.findByVitimaIdOrderByDataHoraDesc(vitimaId);
    }

    public Ocorrencia atualizarStatus(Long id, String status, String observacao, String emailAgente) {
        Ocorrencia oc = ocorrenciaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Ocorrencia nao encontrada"));
        oc.setStatus(status);
        if (observacao != null && !observacao.isBlank()) {
            oc.setObservacaoAgente(observacao);
        }
        usuarioRepo.findByEmail(emailAgente).ifPresent(oc::setAgenteResponsavel);
        Ocorrencia atualizada = ocorrenciaRepo.save(oc);

        auditoriaService.registrar(emailAgente, "ATUALIZACAO_OCORRENCIA",
                "Ocorrencia #" + id + " alterada para " + status);
        return atualizada;
    }
}
