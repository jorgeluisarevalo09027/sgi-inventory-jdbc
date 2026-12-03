package com.sgi.inventory.exception;

/**
 * Raised when a unique value (for example a SKU or a tax id) already exists.
 */
public class DuplicateEntryException extends DataAccessException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of the duplicated value
     * @param cause   the original error
     */
    public DuplicateEntryException(String message, Throwable cause) {
        super(message, cause);
    }
}
