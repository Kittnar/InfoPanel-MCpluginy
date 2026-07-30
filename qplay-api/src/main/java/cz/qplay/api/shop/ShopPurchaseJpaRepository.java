package cz.qplay.api.shop;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShopPurchaseJpaRepository extends JpaRepository<ShopPurchase, Long> {

    List<ShopPurchase> findByPlayerUuidOrderByCreatedAtDesc(String playerUuid);
}
