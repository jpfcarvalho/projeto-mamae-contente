package com.projeto.mamaecontente.repository;

import com.projeto.mamaecontente.model.ItemDoacao;
import com.projeto.mamaecontente.model.enums.Tamanho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemDoacaoRepository extends JpaRepository<ItemDoacao, Long>, JpaSpecificationExecutor<ItemDoacao> {

    List<ItemDoacao> findByCategoria(String categoria);

    List<ItemDoacao> findByTamanho(Tamanho tamanho);

    List<ItemDoacao> findByCategoriaAndTamanho(String categoria, Tamanho tamanho);
}
