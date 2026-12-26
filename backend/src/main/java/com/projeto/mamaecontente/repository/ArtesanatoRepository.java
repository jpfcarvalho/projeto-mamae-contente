package com.projeto.mamaecontente.repository;

import com.projeto.mamaecontente.model.Artesanato;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArtesanatoRepository extends JpaRepository<Artesanato, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Artesanato a WHERE a.id = :id")
    Optional<Artesanato> findByIdForUpdate(@Param("id") Long id);
}
