package com.projeto.mamaecontente.repository;

import com.projeto.mamaecontente.model.EventoBazar;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoBazarRepository extends JpaRepository<EventoBazar, Long> {
    List<EventoBazar> findByStatus(StatusEventoBazar status);
}
