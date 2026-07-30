package cz.qplay.api.shop;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShopItemJpaRepository extends JpaRepository<ShopItem, Long> {

    List<ShopItem> findByActiveTrueOrderBySortOrderAsc();
}
