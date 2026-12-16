package cl.rendiciones.expensemanagement.document.repository;

import cl.rendiciones.expensemanagement.document.entity.DocumentAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DocumentAttachmentRepository
        extends JpaRepository<DocumentAttachment, Long> {

    Optional<DocumentAttachment> findByTenantIdAndDocumentId(
            Long tenantId,
            Long documentId
    );
}
