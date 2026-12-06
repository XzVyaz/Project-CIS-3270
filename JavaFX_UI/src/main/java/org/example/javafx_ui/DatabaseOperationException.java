package org.example.javafx_ui;

// Reports a database operation failure to the UI layer.
public class DatabaseOperationException extends RuntimeException {

    public DatabaseOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
