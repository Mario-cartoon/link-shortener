package org.linkshorter.service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.linkshorter.exception.LinkExpiredException;
import org.linkshorter.exception.LinkLimitExceededException;
import org.linkshorter.exception.LinkNotFoundException;
import org.linkshorter.models.LinkClick;
import org.linkshorter.models.LinkStatistics;
import org.linkshorter.models.ShortLink;
import org.linkshorter.util.CodeGenerator;

import java.util.concurrent.ConcurrentHashMap;
/**
 * Основной сервис логики приложения 
 */
public class LinkShortenerService {
    private final Map<String, ShortLink> shortLinks = new ConcurrentHashMap<>();
    private final Map<UUID, Set<String>> userLinks = new ConcurrentHashMap<>();
    private final Map<String, List<LinkClick>> LinkStatistics = new ConcurrentHashMap<>();
    private final Set<String> usedCodes = ConcurrentHashMap.newKeySet();
    
    private static final String BASE_URL = "clck.ru/";
    private static final int CODE_LENGTH = 6;
    private static final int DEFAULT_CLICK_LIMIT = 10;
    private static final int DEFAULT_TTL_HOURS = 24;
    
    // Создание короткой ссылки
    public String createShortLink(String originalUrl, UUID userId) {
        return createShortLink(originalUrl, userId, DEFAULT_CLICK_LIMIT);
    }
    
    public String createShortLink(String originalUrl, UUID userId, int clickLimit) {
        // Валидация урла
        if (!isValidUrl(originalUrl)) {
            throw new IllegalArgumentException("Invalid URL");
        }
        
        // Генерация уникального кода
        String shortCode;
        do {
            shortCode = generateShortCode();
        } while (usedCodes.contains(shortCode));
        
        usedCodes.add(shortCode);
        
        // Создание объекта ShortLink
        ShortLink shortLink = new ShortLink();
        shortLink.setShortCode(shortCode);
        shortLink.setOriginalUrl(originalUrl);
        shortLink.setUserId(userId);
        shortLink.setClickLimit(clickLimit);
        shortLink.setCurrentClicks(0);
        shortLink.setCreatedAt(LocalDateTime.now());
        shortLink.setExpiresAt(LocalDateTime.now().plusHours(DEFAULT_TTL_HOURS));
        shortLink.setActive(true);
        
        // Сохранение
        shortLinks.put(shortCode, shortLink);
        userLinks.computeIfAbsent(userId, k -> new HashSet<>()).add(shortCode);
        
        return BASE_URL + shortCode;
    }
    
    private String generateShortCode() {
        CodeGenerator codeGenerator = new CodeGenerator();
        String code = codeGenerator.generateShortCode().toString();  
        return code;
    }
    
    // Метод для валидация URL
    private boolean isValidUrl(String url) {
        return url != null && 
               (url.startsWith("http://") || url.startsWith("https://")) &&
               url.length() > 10;
    }
    
    // Метод редиректа
    public String getOriginalUrl(String shortCode) {
        ShortLink shortLink = shortLinks.get(shortCode);
        
        if (shortLink == null) {
            throw new LinkNotFoundException("Ссылка не найдена");
        }
        
        if (!shortLink.isActive()) {
            throw new LinkExpiredException("Ссылка не активкна");
        }
        
        if (LocalDateTime.now().isAfter(shortLink.getExpiresAt())) {
            shortLink.setActive(false);
            throw new LinkExpiredException("Истек срок действия ссылки");
        }
        
        if (shortLink.getCurrentClicks() >= shortLink.getClickLimit()) {
            shortLink.setActive(false);
            throw new LinkLimitExceededException("Лимит переходов превышен");
        }
        
        // Обновление счетчика
        shortLink.setCurrentClicks(shortLink.getCurrentClicks() + 1);
        
        // Логирование статистики
        LinkClick click = new LinkClick(shortCode, LocalDateTime.now());
        LinkStatistics.computeIfAbsent(shortCode, k -> new ArrayList<>()).add(click);
        
        return shortLink.getOriginalUrl();
    }
    
    // Получение ссылок пользователя
    public List<ShortLink> getUserLinks(UUID userId) {
        Set<String> userLinkCodes = userLinks.get(userId);
        if (userLinkCodes == null) {
            return new ArrayList<>();
        }
        
        return userLinkCodes.stream()
                .map(shortLinks::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    
  
    // Получение статистики по ссылке
    public LinkStatistics getLinkStatistics(String shortCode, UUID userId) {
        ShortLink link = shortLinks.get(shortCode);
        if (link == null || !link.getUserId().equals(userId)) {
            throw new SecurityException("Ошибка");
        }
        
        List<LinkClick> clicks = LinkStatistics.getOrDefault(shortCode, new ArrayList<>());
        return new LinkStatistics(link, clicks);
    }
}