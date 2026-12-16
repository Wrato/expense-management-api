package cl.rendiciones.expensemanagement.rendition;

import cl.rendiciones.expensemanagement.rendition.dto.CreateRenditionRequest;
import cl.rendiciones.expensemanagement.rendition.dto.UpdateRenditionRequest;
import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionRepository;
import cl.rendiciones.expensemanagement.rendition.service.RenditionService;
import cl.rendiciones.expensemanagement.tenant.entity.Tenant;
import cl.rendiciones.expensemanagement.tenant.service.TenantService;
import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.entity.UserRole;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RenditionServiceTest {
    private final RenditionRepository repository = mock(RenditionRepository.class);
    private final TenantService tenants = mock(TenantService.class);
    private final UserRepository users = mock(UserRepository.class);
    private final RenditionService service = new RenditionService(repository, tenants, users);

    @Test void rejectsEmployeeFromOtherTenant() {
        Tenant tenant = mock(Tenant.class);
        User user = mock(User.class);
        when(tenant.isActive()).thenReturn(true);
        when(tenants.findById(1L)).thenReturn(tenant);
        when(users.findById(2L)).thenReturn(Optional.of(user));
        when(user.getTenantId()).thenReturn(3L);
        assertThrows(IllegalArgumentException.class, () -> service.create(new CreateRenditionRequest(1L, 2L, "Viaje", null)));
        verify(repository, never()).save(any());
    }

    @Test void createsDraftForActiveEmployee() {
        Tenant tenant = mock(Tenant.class);
        User user = mock(User.class);
        when(tenant.isActive()).thenReturn(true);
        when(tenants.findById(1L)).thenReturn(tenant);
        when(users.findById(2L)).thenReturn(Optional.of(user));
        when(user.getTenantId()).thenReturn(1L);
        when(user.getRole()).thenReturn(UserRole.EMPLOYEE);
        when(user.isActive()).thenReturn(true);
        when(repository.save(any(Rendition.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Rendition result = service.create(new CreateRenditionRequest(1L, 2L, "  Viaje  ", null));
        assertEquals("DRAFT", result.getStatus());
        assertEquals("Viaje", result.getTitle());
    }

    @Test void rejectsUpdatingUnknownRendition() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException.class,
                () -> service.update(9L, new UpdateRenditionRequest("Viaje", null)));
    }
}
