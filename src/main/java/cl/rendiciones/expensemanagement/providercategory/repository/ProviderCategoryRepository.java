package cl.rendiciones.expensemanagement.providercategory.repository;

import cl.rendiciones.expensemanagement.providercategory.entity.ProviderCategory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProviderCategoryRepository extends
        JpaRepository<ProviderCategory, Long>,
        JpaSpecificationExecutor<ProviderCategory> {

    Optional<ProviderCategory> findByCode(String code);

    boolean existsByCode(String code);
}
