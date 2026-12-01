package org.chessclub.exception;

/**
 * Лаб 3: собственное исключение "email уже занят".
 * Наследуется от IllegalArgumentException для совместимости,
 * обрабатывается отдельно и возвращает 409 Conflict.
 */
public class EmailAlreadyExistsException extends IllegalArgumentException {

    public EmailAlreadyExistsException(String email) {
        super("Email уже занят: " + email);
    }
}
