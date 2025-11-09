package org.linkshorter.service;

import java.util.Map; 
import java.util.concurrent.ConcurrentHashMap;

import org.linkshorter.models.User;

import java.util.UUID;
/**
 * Класс для сознания новго юзера
 */
public class UserSessionService {
    private final Map<String, UUID> sessionToUser = new ConcurrentHashMap<>();
    private final Map<UUID, User> users = new ConcurrentHashMap<>();
    
    public UUID getOrCreateUser(String sessionId) {
        return sessionToUser.computeIfAbsent(sessionId, k -> {
            UUID newUserId = UUID.randomUUID();
            users.put(newUserId, new User(newUserId));
            return newUserId;
        });
    }
    
    public User getUser(UUID userId) {
        return users.get(userId);
    }
    
    public void switchUser(String sessionId) {
        sessionToUser.remove(sessionId);
        getOrCreateUser(sessionId);  
    }
}