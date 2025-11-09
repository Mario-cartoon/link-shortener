package org.linkshorter.exception;
/**
 * Класс для обработки ошибки если срок действия сссылки истек
 */
public class LinkExpiredException extends RuntimeException {
    public LinkExpiredException(String message) {
        super(message);
    }
    
    public LinkExpiredException(String message, Throwable cause) {
        super(message, cause);
    }
}