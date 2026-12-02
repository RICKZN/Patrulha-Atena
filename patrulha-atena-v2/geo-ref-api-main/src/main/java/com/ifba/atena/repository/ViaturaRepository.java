package com.ifba.atena.repository;

import com.ifba.atena.model.Viatura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ViaturaRepository extends JpaRepository<Viatura, Long> {
    List<Viatura> findByEmRondaTrue();
    List<Viatura> findByAreaCoberturaContainingIgnoreCase(String area);
}
