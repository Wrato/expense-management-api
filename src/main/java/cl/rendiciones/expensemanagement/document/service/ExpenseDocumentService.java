
package cl.rendiciones.expensemanagement.document.service;

import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.document.entity.DocumentAttachment;
import cl.rendiciones.expensemanagement.document.dto.CreateExpenseDocumentRequest;
import cl.rendiciones.expensemanagement.document.dto.UpdateExpenseDocumentRequest;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;
import cl.rendiciones.expensemanagement.document.repository.DocumentAttachmentRepository;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.costcenter.service.CostCenterService;
import cl.rendiciones.expensemanagement.currency.service.CurrencyService;
import cl.rendiciones.expensemanagement.expensecategory.service.ExpenseCategoryService;
import cl.rendiciones.expensemanagement.integration.whatsapp.dto.WhatsAppDocumentRequest;
import cl.rendiciones.expensemanagement.provider.service.ProviderService;
import cl.rendiciones.expensemanagement.tenant.service.TenantService;
import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.entity.UserRole;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.Locale;

@Service
public class ExpenseDocumentService {

    private final ExpenseDocumentRepository documentRepository;
    private final DocumentAttachmentRepository attachmentRepository;
    private final TenantService tenantService;
    private final UserRepository userRepository;
    private final ProviderService providerService;
    private final ExpenseCategoryService categoryService;
    private final CostCenterService costCenterService;
    private final CurrencyService currencyService;

    public ExpenseDocumentService(
            ExpenseDocumentRepository documentRepository,
            DocumentAttachmentRepository attachmentRepository,
            TenantService tenantService,
            UserRepository userRepository,
            ProviderService providerService,
            ExpenseCategoryService categoryService,
            CostCenterService costCenterService,
            CurrencyService currencyService
    ) {
        this.documentRepository = documentRepository;
        this.attachmentRepository = attachmentRepository;
        this.tenantService = tenantService;
        this.userRepository = userRepository;
        this.providerService = providerService;
        this.categoryService = categoryService;
        this.costCenterService = costCenterService;
        this.currencyService = currencyService;
    }

    @Transactional(readOnly = true)
    public ExpenseDocument findById(Long id) {
        return documentRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Documento no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public Page<ExpenseDocument> findAll(Long tenantId, Long employeeId,
            Long renditionId, String status, String source, Long categoryId,
            Long costCenterId, LocalDate issueDateFrom, LocalDate issueDateTo,
            Pageable pageable) {
        tenantService.findById(tenantId);
        Specification<ExpenseDocument> specification = (root, query, cb) ->
                cb.equal(root.get("tenantId"), tenantId);
        if (employeeId != null) specification = specification.and((root, query, cb) -> cb.equal(root.get("employeeId"), employeeId));
        if (renditionId != null) specification = specification.and((root, query, cb) -> cb.equal(root.get("renditionId"), renditionId));
        if (status != null && !status.isBlank()) specification = specification.and((root, query, cb) -> cb.equal(root.get("status"), status.trim().toUpperCase(Locale.ROOT)));
        if (source != null && !source.isBlank()) specification = specification.and((root, query, cb) -> cb.equal(root.get("source"), source.trim().toUpperCase(Locale.ROOT)));
        if (categoryId != null) specification = specification.and((root, query, cb) -> cb.equal(root.get("categoryId"), categoryId));
        if (costCenterId != null) specification = specification.and((root, query, cb) -> cb.equal(root.get("costCenterId"), costCenterId));
        if (issueDateFrom != null) specification = specification.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("issueDate"), issueDateFrom));
        if (issueDateTo != null) specification = specification.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("issueDate"), issueDateTo));
        return documentRepository.findAll(specification, pageable);
    }

    @Transactional
    public ExpenseDocument create(CreateExpenseDocumentRequest request) {
        validateEmployee(request.tenantId(), request.employeeId());
        DocumentValues values = validateAndNormalize(request.providerId(), request.categoryId(),
                request.costCenterId(), request.folio(), request.issueDate(), request.totalAmount(),
                request.vatAmount(), request.currencyCode(), request.description(), request.documentType(), true);
        validateCostCenterTenant(request.tenantId(), request.costCenterId());
        return documentRepository.save(ExpenseDocument.createFromWeb(request.tenantId(), request.employeeId(),
                request.providerId(), request.categoryId(), request.costCenterId(), values.folio(),
                values.issueDate(), values.totalAmount(), values.vatAmount(), values.currencyCode(),
                values.description(), values.documentType()));
    }

    @Transactional
    public ExpenseDocument update(Long id, UpdateExpenseDocumentRequest request) {
        ExpenseDocument document = findById(id);
        requireEditable(document);
        DocumentValues values = validateAndNormalize(request.providerId(), request.categoryId(),
                request.costCenterId(), request.folio(), request.issueDate(), request.totalAmount(),
                request.vatAmount(), request.currencyCode(), request.description(), request.documentType(), true);
        validateCostCenterTenant(document.getTenantId(), request.costCenterId());
        document.update(request.providerId(), request.categoryId(), request.costCenterId(), values.folio(),
                values.issueDate(), values.totalAmount(), values.vatAmount(), values.currencyCode(),
                values.description(), values.documentType());
        documentRepository.flush();
        return document;
    }

    @Transactional
    public ExpenseDocument changeStatusToPending(Long id) {
        ExpenseDocument document = findById(id);
        requireEditable(document);
        if (document.getTotalAmount() == null || document.getCategoryId() == null ||
                document.getDescription() == null || document.getDescription().isBlank() ||
                document.getCurrencyCode() == null || !attachmentRepository
                .findByTenantIdAndDocumentId(document.getTenantId(), id).isPresent()) {
            throw new IllegalArgumentException("Para enviar el documento se requieren monto, categoría, descripción, moneda y URL de adjunto");
        }
        document.changeStatus("PENDING");
        documentRepository.flush();
        return document;
    }

    @Transactional(readOnly = true)
    public DocumentAttachment findAttachment(Long documentId) {
        ExpenseDocument document = findById(documentId);
        return attachmentRepository.findByTenantIdAndDocumentId(document.getTenantId(), documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Adjunto no encontrado para documento: " + documentId));
    }

    @Transactional
    public DocumentAttachment registerAttachmentUrl(Long documentId, String url) {
        ExpenseDocument document = findById(documentId);
        requireEditable(document);
        String normalizedUrl = normalizePublicUrl(url);
        DocumentAttachment attachment = attachmentRepository
                .findByTenantIdAndDocumentId(document.getTenantId(), documentId)
                .orElseGet(() -> new DocumentAttachment(document.getTenantId(), documentId, normalizedUrl));
        attachment.replaceUrl(normalizedUrl);
        return attachmentRepository.save(attachment);
    }

    @Transactional
    public ExpenseDocument createFromWhatsApp(
            User user,
            WhatsAppDocumentRequest request
    ) {
        if (user.getRole() != UserRole.EMPLOYEE) {
            throw new IllegalArgumentException(
                    "El usuario no tiene el rol EMPLOYEE"
            );
        }

        if (user.getTenantId() == null) {
            throw new IllegalArgumentException(
                    "El usuario no está asociado a una empresa"
            );
        }

        validateEmployee(user.getTenantId(), user.getId());

        String externalReference = normalizeExternalReference(request.externalReference());

        documentRepository.lockWhatsAppReference(user.getTenantId(), externalReference);

        var existingDocument = documentRepository
                .findByTenantIdAndSourceAndExternalReference(
                        user.getTenantId(),
                        "WHATSAPP",
                        externalReference
                );

        if (existingDocument.isPresent()) {
            ExpenseDocument existing = existingDocument.get();

            if (!existing.getEmployeeId().equals(user.getId())) {
                throw new DuplicateExternalReferenceException(
                        "La referencia externa ya está asociada a otro usuario"
                );
            }

            return existing;
        }

        DocumentValues values = validateAndNormalize(request.providerId(), request.categoryId(), request.costCenterId(),
                request.folio(), request.issueDate(), request.totalAmount(), request.vatAmount(),
                request.currencyCode(), request.description(), request.documentType(), true);
        validateCostCenterTenant(user.getTenantId(), request.costCenterId());
        ExpenseDocument document =
                ExpenseDocument.createFromWhatsApp(
                        user.getTenantId(),
                        user.getId(),
                        request.providerId(),
                        request.categoryId(),
                        request.costCenterId(),
                        values.folio(),
                        values.issueDate(),
                        values.totalAmount(),
                        values.vatAmount(),
                        values.currencyCode(),
                        values.description(),
                        values.documentType(),
                        externalReference
                );
        return documentRepository.saveAndFlush(document);
    }

    private void validateEmployee(Long tenantId, Long employeeId) {
        var tenant = tenantService.findById(tenantId);
        if (!tenant.isActive()) throw new IllegalArgumentException("La empresa está inactiva: " + tenantId);
        User employee = userRepository.findById(employeeId).orElseThrow(() ->
                new ResourceNotFoundException("Usuario no encontrado: " + employeeId));
        if (!tenantId.equals(employee.getTenantId()) || employee.getRole() != UserRole.EMPLOYEE || !employee.isActive()) {
            throw new IllegalArgumentException("El empleado debe estar activo y pertenecer a la empresa indicada");
        }
    }

    private DocumentValues validateAndNormalize(Long providerId, Long categoryId, Long costCenterId,
            String folio, LocalDate issueDate, BigDecimal totalAmount, BigDecimal vatAmount,
            String currencyCode, String description, String documentType, boolean requireActive) {
        if (providerId != null) {
            var provider = providerService.findById(providerId);
            if (requireActive && !provider.isActive()) throw new IllegalArgumentException("El proveedor está inactivo: " + providerId);
        }
        if (categoryId != null) {
            var category = categoryService.findById(categoryId);
            if (requireActive && !category.isActive()) throw new IllegalArgumentException("La categoría de gasto está inactiva: " + categoryId);
        }
        if (costCenterId != null) {
            var costCenter = costCenterService.findById(costCenterId);
            if (requireActive && !costCenter.isActive()) throw new IllegalArgumentException("El centro de costo está inactivo: " + costCenterId);
        }
        String normalizedCurrency = currencyCode == null ? "CLP" : currencyCode.trim().toUpperCase(Locale.ROOT);
        var currency = currencyService.findByCode(normalizedCurrency);
        if (requireActive && !currency.isActive()) throw new IllegalArgumentException("La moneda está inactiva: " + normalizedCurrency);
        return new DocumentValues(normalizeOptional(folio, 50), issueDate, totalAmount, vatAmount,
                normalizedCurrency, normalizeOptional(description, null), normalizeOptional(documentType, 30));
    }

    private void validateCostCenterTenant(Long tenantId, Long costCenterId) {
        if (costCenterId != null && !tenantId.equals(costCenterService.findById(costCenterId).getTenantId())) {
            throw new IllegalArgumentException("El centro de costo pertenece a otra empresa");
        }
    }

    private void requireEditable(ExpenseDocument document) {
        if (!"DRAFT".equals(document.getStatus()) && !"CORRECTION".equals(document.getStatus())) {
            throw new IllegalArgumentException("Solo se pueden modificar documentos en DRAFT o CORRECTION");
        }
    }

    private String normalizeExternalReference(String value) {
        String normalized = normalizeOptional(value, 150);
        if (normalized == null) throw new IllegalArgumentException("La referencia externa es obligatoria");
        return normalized;
    }

    private String normalizePublicUrl(String value) {
        String normalized = normalizeOptional(value, 500);
        if (normalized == null) throw new IllegalArgumentException("La URL del adjunto es obligatoria");
        try {
            URI uri = URI.create(normalized);
            if (!uri.isAbsolute() || uri.getHost() == null || uri.getUserInfo() != null ||
                    !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
                throw new IllegalArgumentException("La URL del adjunto debe usar HTTP o HTTPS");
            }
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage() != null && ex.getMessage().startsWith("La URL")) throw ex;
            throw new IllegalArgumentException("La URL del adjunto no es válida");
        }
        return normalized;
    }

    private String normalizeOptional(String value, Integer maxLength) {
        if (value == null || value.isBlank()) return null;
        String normalized = value.trim();
        if (maxLength != null && normalized.length() > maxLength) throw new IllegalArgumentException("El texto supera el largo permitido");
        return normalized;
    }

    private record DocumentValues(String folio, LocalDate issueDate, BigDecimal totalAmount,
            BigDecimal vatAmount, String currencyCode, String description, String documentType) { }
}
