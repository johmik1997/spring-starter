package com.edis.edis.Repository;

import com.edis.edis.Entity.provider.ProviderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProviderRepository extends JpaRepository<ProviderEntity, Long> {
    Optional<ProviderEntity> findByEmail(String email);
    Boolean existsByEmail(String email);
    Boolean existsByName(String name);
    boolean existsByPhoneNumber(String phoneNumber);
    Optional<ProviderEntity> findByProviderUuid(String providerUuid);
//ProviderEntity findByProviderId(Long id);
    Page<ProviderEntity> findAllByNameContaining(String search, Pageable pageable);
    Optional<ProviderEntity> findById(Long id);
}
