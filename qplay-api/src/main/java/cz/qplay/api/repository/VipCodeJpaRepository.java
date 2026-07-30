package cz.qplay.api.repository;

import cz.qplay.api.domain.VipCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VipCodeJpaRepository extends JpaRepository<VipCode, String> {
    Optional<VipCode> findByCode(String code);

    List<VipCode> findAllByOrderByCreatedAtDesc();

    List<VipCode> findAllByUsedByIsNullOrderByCreatedAtDesc();

    List<VipCode> findAllByUsedByIsNotNullOrderByCreatedAtDesc();
}
