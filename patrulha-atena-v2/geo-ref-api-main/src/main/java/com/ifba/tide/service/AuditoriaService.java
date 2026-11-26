package com.ifba.tide.service;

import com.ifba.tide.model.LogAtividade;
import com.ifba.tide.repository.LogAtividadeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final LogAtividadeRepository logRepo;

    public void registrar(String usuarioEmail, String acao, String detalhes) {
        LogAtividade log = new LogAtividade();
        log.setUsuarioEmail(usuarioEmail != null ? usuarioEmail : "sistema");
        log.setAcao(acao);
        log.setDetalhes(detalhes);
        logRepo.save(log);
    }
}
