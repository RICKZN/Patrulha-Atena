package com.ifba.tide.repository;

import com.ifba.tide.model.MedidaProtetiva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedidaProtetivaRepository extends JpaRepository<MedidaProtetiva, Long> {
    List<MedidaProtetiva> findByVitimaIdAndAtivaTrue(Long vitimaId);
    long countByAtivaTrue();
}
