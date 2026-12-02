package com.ifba.atena.repository;

import com.ifba.atena.model.MensagemComunicacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MQJbLVRzvx6BzXgQx4EoGKyLa3Yz7CdmfF extends JpaRepository<MensagemComunicacao, Long> {
    List<MensagemComunicacao> findByVitimaIdOrderByDataHoraAsc(Long vitimaId);
    List<MensagemComunicacao> findAllByOrderByDataHoraDesc();
}
