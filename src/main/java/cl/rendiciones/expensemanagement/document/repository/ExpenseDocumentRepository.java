
package cl.rendiciones.expensemanagement.document.repository;

import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.List;

import java.util.Optional;

public interface ExpenseDocumentRepository
        extends JpaRepository<ExpenseDocument, Long>,
        JpaSpecificationExecutor<ExpenseDocument> {

    @Query(value = "SELECT pg_advisory_xact_lock(hashtextextended(CAST(:tenantId AS text) || ':' || :reference, 0))", nativeQuery = true)
    void lockWhatsAppReference(@Param("tenantId") Long tenantId, @Param("reference") String reference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from ExpenseDocument d where d.id = :id")
    Optional<ExpenseDocument> findByIdForUpdate(@Param("id") Long id);

    List<ExpenseDocument> findByTenantIdAndRenditionIdOrderByIdAsc(Long tenantId, Long renditionId);

    Optional<ExpenseDocument>
    findByTenantIdAndSourceAndExternalReference(
            Long tenantId,
            String source,
            String externalReference
    );
}
