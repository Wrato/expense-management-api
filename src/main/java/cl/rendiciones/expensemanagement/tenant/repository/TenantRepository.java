
package cl.rendiciones.expensemanagement.tenant.repository;

import cl.rendiciones.expensemanagement.tenant.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TenantRepository
        extends JpaRepository<Tenant, Long> {

    Optional<Tenant> findByTaxId(String taxId);

    boolean existsByTaxId(String taxId);

    List<Tenant> findByActiveTrueOrderByLegalNameAsc();
}
