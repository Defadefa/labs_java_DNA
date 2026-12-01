package org.chessclub.exception;

/**
 * Лаб 3: собственное исключение "ресурс не найден".
 * Наследуется от NoSuchElementException, чтобы не ломать старые проверки,
 * но при этом является отдельным типом для точечной обработки в handler.
 */
public class ResourceNotFoundException extends java.util.NoSuchElementException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
