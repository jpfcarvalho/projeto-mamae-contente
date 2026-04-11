package com.projeto.mamaecontente.repository;

import com.projeto.mamaecontente.TestcontainersConfiguration;
import com.projeto.mamaecontente.model.ItemDoacao;
import com.projeto.mamaecontente.model.enums.Genero;
import com.projeto.mamaecontente.model.enums.Tamanho;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
public class ItemDoacaoRepositoryTest extends TestcontainersConfiguration {

    @Autowired
    private ItemDoacaoRepository repository;

    @Test
    void shouldSaveItemDoacao() {
        ItemDoacao novoItem = ItemDoacao.builder()
                .nome("Fralda Descartável P")
                .categoria("Fraldas")
                .genero(Genero.U)
                .quantidadeEstoque(50)
                .build();

        ItemDoacao salvo = repository.save(novoItem);

        assertThat(salvo).isNotNull();
        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getNome()).isEqualTo("Fralda Descartável P");
    }

    @Test
    void shouldFindByIdItemDoacao() {
        ItemDoacao novoItem = ItemDoacao.builder()
                .nome("Body Manga Longa")
                .categoria("Roupas")
                .tamanho(Tamanho.RN)
                .genero(Genero.M)
                .quantidadeEstoque(10)
                .build();
        repository.save(novoItem);

        Optional<ItemDoacao> encontrado = repository.findById(novoItem.getId());

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getNome()).isEqualTo("Body Manga Longa");
    }

    @Test
    void shouldFindByCategoria() {
        ItemDoacao item1 = ItemDoacao.builder().nome("Brinquedo 1").categoria("Brinquedos").genero(Genero.U).build();
        ItemDoacao item2 = ItemDoacao.builder().nome("Brinquedo 2").categoria("Brinquedos").genero(Genero.U).build();
        repository.saveAll(List.of(item1, item2));

        List<ItemDoacao> encontrados = repository.findByCategoria("Brinquedos");

        assertThat(encontrados).hasSize(2);
    }

    @Test
    void shouldFindByTamanho() {
        ItemDoacao item1 = ItemDoacao.builder().nome("Roupa P").categoria("Roupas").tamanho(Tamanho.P).genero(Genero.U).build();
        ItemDoacao item2 = ItemDoacao.builder().nome("Roupa P").categoria("Roupas").tamanho(Tamanho.P).genero(Genero.M).build();
        repository.saveAll(List.of(item1, item2));

        List<ItemDoacao> encontrados = repository.findByTamanho(Tamanho.P);

        assertThat(encontrados).hasSize(2);
    }

    @Test
    void shouldFindByCategoriaAndTamanho() {
        ItemDoacao item1 = ItemDoacao.builder().nome("Body M").categoria("Roupas").tamanho(Tamanho.M).genero(Genero.U).build();
        ItemDoacao item2 = ItemDoacao.builder().nome("Calça M").categoria("Roupas").tamanho(Tamanho.M).genero(Genero.F).build();
        repository.saveAll(List.of(item1, item2));

        List<ItemDoacao> encontrados = repository.findByCategoriaAndTamanho("Roupas", Tamanho.M);

        assertThat(encontrados).hasSize(2);
    }
}
