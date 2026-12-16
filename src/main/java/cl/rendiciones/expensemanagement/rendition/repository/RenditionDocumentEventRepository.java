package cl.rendiciones.expensemanagement.rendition.repository;

import cl.rendiciones.expensemanagement.rendition.entity.RenditionDocumentEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RenditionDocumentEventRepository extends JpaRepository<RenditionDocumentEvent, Long> { }
