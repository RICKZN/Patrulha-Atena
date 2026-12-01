package com.ifba.tide.repository;

import com.ifba.tide.model.Ocorrencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {
    List<Ocorrencia> findByOrderByDataHoraDesc();
    List<Ocorrencia> findByVitimaIdOrderByDataHoraDesc(Long vitimaId);
}
