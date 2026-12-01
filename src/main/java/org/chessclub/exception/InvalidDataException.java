package org.chessclub.exception;

/**
 * Лаб 3: собственное исключение "некорректные данные".
 * Используется для бизнес-валидации в сервисах
 * (пустое имя, плохой email, отрицательный рейтинг, игрок сам с собой и т.п.).
 * Наследуется от IllegalArgumentException для совместимости со старыми тестами.
 */
public class InvalidDataException extends IllegalArgumentException {

    public InvalidDataException(String message) {
        super(message);
    }

    public InvalidDataException(String message, String hint) {
        super(message + " Подсказка: " + hint);
    }
}
