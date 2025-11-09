package org.linkshorter.exception;
 /**
 * Класс для обработки ошибки если колличество переходов превышен
 */
public class LinkLimitExceededException extends RuntimeException {
    public LinkLimitExceededException(String message) {
        super(message);
    }
}