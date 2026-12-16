package cl.rendiciones.expensemanagement.rendition.repository;

import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface RenditionRepository extends JpaRepository<Rendition, Long>, JpaSpecificationExecutor<Rendition> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Rendition r where r.id = :id")
    Optional<Rendition> findByIdForUpdate(@Param("id") Long id);
}
