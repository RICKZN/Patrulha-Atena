package com.ifba.tide.repository;

import com.ifba.tide.model.Viatura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ViaturaRepository extends JpaRepository<Viatura, Long> {
    List<Viatura> findByEmRondaTrue();
    List<Viatura> findByAreaCoberturaContainingIgnoreCase(String area);
}
