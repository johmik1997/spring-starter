package starterProject.starter.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import starterProject.starter.Entity.provider.ProviderEntity;

import java.util.Optional;

public interface ProviderRepository extends JpaRepository<ProviderEntity, Long> {
    Boolean existsByEmail(String email);
    Optional<ProviderEntity> findByEmail(String email);
    Boolean existsByName(String name);
    boolean existsByPhoneNumber(String phoneNumber);
    Optional<ProviderEntity> findByProviderUuid(String providerUuid);
//ProviderEntity findByProviderId(Long id);
    Page<ProviderEntity> findAllByNameContaining(String search, Pageable pageable);
    Optional<ProviderEntity> findById(Long id);
}
