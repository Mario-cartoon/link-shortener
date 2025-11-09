package org.linkshorter.exception;
/**
 * Класс для обработки ошибки если ссылка не анйдена
 */
public class LinkNotFoundException  extends RuntimeException {
    public LinkNotFoundException(String message) {
        super(message);
    }
}
