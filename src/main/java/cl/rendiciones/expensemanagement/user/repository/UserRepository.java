package cl.rendiciones.expensemanagement.user.repository;

import cl.rendiciones.expensemanagement.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> ,
        JpaSpecificationExecutor<User> {

    Optional<User> findByPhoneE164AndActiveTrue(String phoneE164);

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByUsernameIgnoreCase(String username);

    Optional<User> findByPhoneE164(String phoneE164);

    List<User> findByTenantIdOrderByLastNameAscFirstNameAsc(
            Long tenantId
    );

}
