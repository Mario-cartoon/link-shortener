package org.linkshorter.models; 

import java.time.LocalDateTime;
import java.util.UUID;
/**
 * Основной класс который хранит сущность ссылки
 */
public class ShortLink {
    private String shortCode;
    private String originalUrl;
    private UUID userId;
    private int clickLimit;
    private int currentClicks;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private boolean isActive;
    
    public ShortLink() {
        this.createdAt = LocalDateTime.now();
        this.isActive = true;
    }
     
    public String getShortCode() {
        return shortCode;
    }
    
    public String getOriginalUrl() {
        return originalUrl;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public int getClickLimit() {
        return clickLimit;
    }
    
    public int getCurrentClicks() {
        return currentClicks;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    public boolean isActive() {
        return isActive;
    }
     
    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }
    
    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public void setClickLimit(int clickLimit) {
        this.clickLimit = clickLimit;
    }
    
    public void setCurrentClicks(int currentClicks) {
        this.currentClicks = currentClicks;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
     
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean canAcceptClick() {
        return isActive && !isExpired() && currentClicks < clickLimit;
    }
    
    public void incrementClicks() {
        if (!canAcceptClick()) {
            throw new IllegalStateException("ошибка");
        }
        currentClicks++;
    }
}