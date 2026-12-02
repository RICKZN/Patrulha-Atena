package com.ifba.atena.service;

import com.ifba.atena.model.LogAtividade;
import com.ifba.atena.repository.LogAtividadeRepository;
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
