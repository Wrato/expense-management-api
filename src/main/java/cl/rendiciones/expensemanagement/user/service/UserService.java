
package cl.rendiciones.expensemanagement.user.service;

import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public User getActiveUserByPhone(String phone) {
        String normalizedPhone = normalizePhone(phone);

        return userRepository
                .findByPhoneE164AndActiveTrue(normalizedPhone)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "No existe un usuario activo asociado al teléfono"
                        )
                );
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException(
                    "El teléfono es obligatorio"
            );
        }

        String normalized = phone.replaceAll("[\\s()-]", "");

        if (!normalized.matches("^\\+[1-9]\\d{7,14}$")) {
            throw new IllegalArgumentException(
                    "El teléfono debe estar en formato internacional E.164"
            );
        }

        return normalized;
    }
}
