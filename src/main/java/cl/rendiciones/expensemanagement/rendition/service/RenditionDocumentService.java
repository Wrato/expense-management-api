package cl.rendiciones.expensemanagement.rendition.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;
import cl.rendiciones.expensemanagement.rendition.dto.RenditionCurrencyTotalResponse;
import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import cl.rendiciones.expensemanagement.rendition.entity.RenditionDocumentEvent;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionDocumentEventRepository;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class RenditionDocumentService {
    private final RenditionRepository renditions;
    private final ExpenseDocumentRepository documents;
    private final RenditionDocumentEventRepository events;
    public RenditionDocumentService(RenditionRepository renditions, ExpenseDocumentRepository documents,
            RenditionDocumentEventRepository events) {
        this.renditions = renditions; this.documents = documents; this.events = events;
    }

    @Transactional(readOnly = true)
    public List<ExpenseDocument> list(Long id) {
        Rendition rendition = renditions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rendición no encontrada: " + id));
        return documents.findByTenantIdAndRenditionIdOrderByIdAsc(rendition.getTenantId(), id);
    }

    @Transactional(readOnly = true)
    public List<RenditionCurrencyTotalResponse> totals(Long id) {
        Map<String, List<ExpenseDocument>> groups = new TreeMap<>();
        for (ExpenseDocument document : list(id)) {
            groups.computeIfAbsent(document.getCurrencyCode(), key -> new java.util.ArrayList<>()).add(document);
        }
        return groups.entrySet().stream().map(entry -> new RenditionCurrencyTotalResponse(entry.getKey(), entry.getValue().size(),
                entry.getValue().stream().map(ExpenseDocument::getTotalAmount).filter(java.util.Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))).toList();
    }

    @Transactional
    public ExpenseDocument attach(Long renditionId, Long documentId) {
        Rendition rendition = lockEditableRendition(renditionId);
        ExpenseDocument document = lockDocument(documentId);
        if (!rendition.getTenantId().equals(document.getTenantId()) || !rendition.getEmployeeId().equals(document.getEmployeeId()))
            throw new IllegalArgumentException("El documento debe pertenecer al mismo empleado y empresa");
        if (document.getRenditionId() != null) throw new ResourceConflictException("El documento ya está asociado a una rendición");
        if (!"PENDING".equals(document.getStatus())) throw new ResourceConflictException("Solo se pueden asociar documentos PENDING");
        document.assignRendition(renditionId);
        events.save(new RenditionDocumentEvent(rendition.getTenantId(), renditionId, documentId, "LINKED"));
        documents.flush();
        return document;
    }

    @Transactional
    public ExpenseDocument detach(Long renditionId, Long documentId) {
        Rendition rendition = lockEditableRendition(renditionId);
        ExpenseDocument document = lockDocument(documentId);
        if (!rendition.getTenantId().equals(document.getTenantId()) || !renditionId.equals(document.getRenditionId()))
            throw new ResourceNotFoundException("El documento no pertenece a la rendición");
        document.assignRendition(null);
        events.save(new RenditionDocumentEvent(rendition.getTenantId(), renditionId, documentId, "DETACHED"));
        documents.flush();
        return document;
    }

    private Rendition lockEditableRendition(Long id) {
        Rendition rendition = renditions.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Rendición no encontrada: " + id));
        if (!"DRAFT".equals(rendition.getStatus()) && !"CORRECTION".equals(rendition.getStatus()))
            throw new ResourceConflictException("Solo se pueden modificar documentos de rendiciones en DRAFT o CORRECTION");
        return rendition;
    }
    private ExpenseDocument lockDocument(Long id) {
        return documents.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Documento no encontrado: " + id));
    }
}
