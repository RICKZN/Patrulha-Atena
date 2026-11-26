package com.ifba.tide.repository;

import com.ifba.tide.model.MensagemComunicacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MensagemComunicacaoRepository extends JpaRepository<MensagemComunicacao, Long> {
    List<MensagemComunicacao> findByVitimaIdOrderByDataHoraAsc(Long vitimaId);
    List<MensagemComunicacao> findAllByOrderByDataHoraDesc();
}
