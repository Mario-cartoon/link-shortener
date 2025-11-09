package org.linkshorter.models;  

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;
import java.time.LocalDateTime;

@Getter
@Setter
public class User {
    private UUID id;
    private LocalDateTime createdAt;
    
    public User(UUID uuid) {
        this.id = uuid;
        this.createdAt = LocalDateTime.now();
    }
}

 