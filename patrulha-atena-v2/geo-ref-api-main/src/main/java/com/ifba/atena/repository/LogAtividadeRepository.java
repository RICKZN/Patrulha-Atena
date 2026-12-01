package com.ifba.tide.repository;

import com.ifba.tide.model.LogAtividade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LogAtividadeRepository extends JpaRepository<LogAtividade, Long> {
    List<LogAtividade> findTop50ByOrderByDataHoraDesc();
}
