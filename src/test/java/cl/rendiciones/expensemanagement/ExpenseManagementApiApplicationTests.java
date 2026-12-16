package cl.rendiciones.expensemanagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;

@SpringBootTest
class ExpenseManagementApiApplicationTests {

	@Autowired
	ExpenseDocumentRepository documents;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void canAcquireWhatsAppIdempotencyLock() {
		documents.lockWhatsAppReference(1L, "test-reference");
	}

}
