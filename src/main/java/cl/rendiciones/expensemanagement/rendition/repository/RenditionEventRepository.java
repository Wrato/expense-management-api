package cl.rendiciones.expensemanagement.rendition.repository;

import cl.rendiciones.expensemanagement.rendition.entity.RenditionEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RenditionEventRepository extends JpaRepository<RenditionEvent, Long> { }
