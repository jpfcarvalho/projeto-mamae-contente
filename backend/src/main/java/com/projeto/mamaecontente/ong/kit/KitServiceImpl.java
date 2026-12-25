package com.projeto.mamaecontente.ong.kit;

import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.ItemDoacao;
import com.projeto.mamaecontente.model.enums.StatusKit;
import com.projeto.mamaecontente.ong.gestante.Gestante;
import com.projeto.mamaecontente.ong.gestante.GestanteRepository;
import com.projeto.mamaecontente.repository.ItemDoacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KitServiceImpl implements KitService {

    private final KitRepository kitRepository;
    private final KitItemRepository kitItemRepository;
    private final GestanteRepository gestanteRepository;
    private final ItemDoacaoRepository itemDoacaoRepository;

    @Override
    @Transactional
    public KitDTO criar(Long gestanteId) {
        Gestante gestante = gestanteRepository.findById(gestanteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Gestante não encontrada com ID: " + gestanteId));
        Kit kit = Kit.builder()
                .gestante(gestante)
                .status(StatusKit.MONTAGEM)
                .dataCriacao(LocalDateTime.now())
                .build();
        return toDTO(kitRepository.save(kit));
    }

    @Override
    @Transactional
    public KitDTO adicionarItem(Long kitId, KitItemDTO dto) {
        Kit kit = kitRepository.findById(kitId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Kit não encontrado com ID: " + kitId));
        if (kit.getStatus() != StatusKit.MONTAGEM) {
            throw new RegraNegocioException("Não é possível adicionar itens a um kit já entregue");
        }
        ItemDoacao itemDoacao = itemDoacaoRepository.findById(dto.itemDoacaoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item de doação não encontrado com ID: " + dto.itemDoacaoId()));
        if (itemDoacao.getQuantidadeEstoque() < dto.quantidade()) {
            throw new RegraNegocioException("Estoque insuficiente para o item: " + itemDoacao.getNome());
        }
        itemDoacao.baixarEstoque(dto.quantidade());
        itemDoacaoRepository.save(itemDoacao);
        KitItem kitItem = KitItem.builder()
                .kit(kit)
                .itemDoacao(itemDoacao)
                .quantidade(dto.quantidade())
                .build();
        kitItemRepository.save(kitItem);
        return toDTO(kit);
    }

    @Override
    @Transactional
    public KitDTO removerItem(Long kitId, Long kitItemId) {
        Kit kit = kitRepository.findById(kitId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Kit não encontrado com ID: " + kitId));
        if (kit.getStatus() != StatusKit.MONTAGEM) {
            throw new RegraNegocioException("Não é possível remover itens de um kit já entregue");
        }
        KitItem kitItem = kitItemRepository.findById(kitItemId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item do kit não encontrado com ID: " + kitItemId));
        if (!kitItem.getKit().getId().equals(kitId)) {
            throw new RegraNegocioException("Item não pertence a este kit");
        }
        ItemDoacao itemDoacao = kitItem.getItemDoacao();
        itemDoacao.reporEstoque(kitItem.getQuantidade());
        itemDoacaoRepository.save(itemDoacao);
        kitItemRepository.delete(kitItem);
        return toDTO(kit);
    }

    @Override
    @Transactional
    public KitDTO entregar(Long kitId) {
        Kit kit = kitRepository.findById(kitId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Kit não encontrado com ID: " + kitId));
        if (kit.getStatus() == StatusKit.ENTREGUE) {
            throw new RegraNegocioException("Kit já foi entregue");
        }
        if (kitItemRepository.findByKitId(kitId).isEmpty()) {
            throw new RegraNegocioException("Não é possível entregar um kit vazio");
        }
        kit.setStatus(StatusKit.ENTREGUE);
        kit.setDataEntrega(LocalDateTime.now());
        return toDTO(kitRepository.save(kit));
    }

    @Override
    @Transactional(readOnly = true)
    public KitDTO buscarPorId(Long id) {
        Kit kit = kitRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Kit não encontrado com ID: " + id));
        return toDTO(kit);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KitDTO> listarTodos(Pageable pageable) {
        Page<Kit> kitsPage = kitRepository.findAll(pageable);
        Map<Long, List<KitItem>> itensPorKit = kitItemRepository.findAllByKitIdIn(
                kitsPage.getContent().stream().map(Kit::getId).toList()
        ).stream().collect(Collectors.groupingBy(item -> item.getKit().getId()));
        return kitsPage.map(kit -> toDTO(kit, itensPorKit.getOrDefault(kit.getId(), List.of())));
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        Kit kit = kitRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Kit não encontrado com ID: " + id));
        if (kit.getStatus() != StatusKit.ENTREGUE) {
            for (KitItem kitItem : kitItemRepository.findByKitId(id)) {
                kitItem.getItemDoacao().reporEstoque(kitItem.getQuantidade());
                itemDoacaoRepository.save(kitItem.getItemDoacao());
            }
        }
        kitItemRepository.deleteByKitId(id);
        kitRepository.deleteById(id);
    }

    private KitDTO toDTO(Kit kit) {
        List<KitItem> itens = kitItemRepository.findByKitId(kit.getId());
        return toDTO(kit, itens);
    }

    private KitDTO toDTO(Kit kit, List<KitItem> itens) {
        return new KitDTO(
                kit.getId(),
                kit.getGestante().getId(),
                kit.getGestante().getNome(),
                kit.getNomeBebe(),
                kit.getDataNascimento(),
                kit.getStatus(),
                kit.getDataCriacao(),
                kit.getDataEntrega(),
                itens.stream().map(this::toItemDTO).toList()
        );
    }

    private KitItemDTO toItemDTO(KitItem item) {
        return new KitItemDTO(
                item.getId(),
                item.getKit().getId(),
                item.getItemDoacao().getId(),
                item.getItemDoacao().getNome(),
                item.getQuantidade()
        );
    }
}
