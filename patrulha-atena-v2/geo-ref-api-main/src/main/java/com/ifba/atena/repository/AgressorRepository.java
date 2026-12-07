package com.ifba.atena.repository;

import com.ifba.atena.model.Agressor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AgressorRepository extends JpaRepository<Agressor, Long> {
    List<Agressor> findByVitimaId(Long vitimaId);
}
