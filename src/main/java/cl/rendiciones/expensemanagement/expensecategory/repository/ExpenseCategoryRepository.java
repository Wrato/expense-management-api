package cl.rendiciones.expensemanagement.expensecategory.repository;

import cl.rendiciones.expensemanagement.expensecategory.entity.ExpenseCategory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ExpenseCategoryRepository extends
        JpaRepository<ExpenseCategory, Long>,
        JpaSpecificationExecutor<ExpenseCategory> {

    Optional<ExpenseCategory> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(
            String name,
            Long id
    );
}
