package cl.rendiciones.expensemanagement.document.service;

public class DuplicateExternalReferenceException
        extends RuntimeException {

    public DuplicateExternalReferenceException(String message) {
        super(message);
    }
}