package cl.rendiciones.expensemanagement.rendition.repository;

import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RenditionRepository extends JpaRepository<Rendition, Long>, JpaSpecificationExecutor<Rendition> { }
