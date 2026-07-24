package com.projeto.mamaecontente.ong.kit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KitItemRepository extends JpaRepository<KitItem, Long> {
    List<KitItem> findByKitId(Long kitId);
    List<KitItem> findAllByKitIdIn(java.util.Collection<Long> kitIds);
    void deleteByKitId(Long kitId);
}
