package cz.qplay.api.voucher;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GiftVoucherJpaRepository extends JpaRepository<GiftVoucher, String> {

    List<GiftVoucher> findByCreatedByOrderByCreatedAtDesc(String createdBy);
}
