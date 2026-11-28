package cl.rendiciones.expensemanagement.provider.repository;

import cl.rendiciones.expensemanagement.provider.entity.Provider;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProviderRepository extends
        JpaRepository<Provider, Long>,
        JpaSpecificationExecutor<Provider> {

    Optional<Provider> findByTaxId(String taxId);

    boolean existsByTaxId(String taxId);

    boolean existsByTaxIdAndIdNot(
            String taxId,
            Long id
    );
}
