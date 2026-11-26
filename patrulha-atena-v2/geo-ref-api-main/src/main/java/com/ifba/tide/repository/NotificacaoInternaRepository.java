package com.ifba.tide.repository;

import com.ifba.tide.model.NotificacaoInterna;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacaoInternaRepository extends JpaRepository<NotificacaoInterna, Long> {
    List<NotificacaoInterna> findTop20ByOrderByDataHoraDesc();
}
