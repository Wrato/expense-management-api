
package cl.rendiciones.expensemanagement.document.repository;

import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExpenseDocumentRepository
        extends JpaRepository<ExpenseDocument, Long> {

    Optional<ExpenseDocument>
    findByTenantIdAndSourceAndExternalReference(
            Long tenantId,
            String source,
            String externalReference
    );
}
