package org.linkshorter.models; 

import java.time.LocalDateTime;
import java.util.List;
/**
 * Класс статистики по ссылке 
 */
public class LinkStatistics {
    private String shortCode;
    private String originalUrl; 
    private int totalClicks;
    private int clickLimit;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private boolean isActive;
    private List<LinkClick> clickHistory;
    
 
    public LinkStatistics() {}
    
    public LinkStatistics(String shortCode, String originalUrl, int totalClicks, 
                         int clickLimit, LocalDateTime createdAt, LocalDateTime expiresAt, 
                         boolean isActive, List<LinkClick> clickHistory) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl; 
        this.totalClicks = totalClicks;
        this.clickLimit = clickLimit;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.isActive = isActive;
        this.clickHistory = clickHistory;
    }
     public LinkStatistics(ShortLink link, List<LinkClick> clickHistory) {
        this.shortCode = link.getShortCode();
        this.originalUrl = link.getOriginalUrl();
        this.totalClicks = link.getCurrentClicks();
        this.clickLimit = link.getClickLimit();
        this.createdAt = link.getCreatedAt();
        this.expiresAt = link.getExpiresAt();
        this.isActive = link.isActive();
        this.clickHistory = clickHistory;
    } 
    public String getOriginalUrl() {
        return originalUrl;
    }
    
    public String getShortCode() {
        return shortCode;
    }
    
    public int getTotalClicks() {
        return totalClicks;
    }
    
    public int getClickLimit() {
        return clickLimit;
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
    
    public List<LinkClick> getClickHistory() {
        return clickHistory;
    }
     
    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }
    
    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }
    
    public void setTotalClicks(int totalClicks) {
        this.totalClicks = totalClicks;
    }
    
    public void setClickLimit(int clickLimit) {
        this.clickLimit = clickLimit;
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
    
    public void setClickHistory(List<LinkClick> clickHistory) {
        this.clickHistory = clickHistory;
    }
    
 
}