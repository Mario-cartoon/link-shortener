package org.linkshorter.models;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime; 

@Getter
@Setter
/**
 *  Класс нужен для хранения перехоод кликов по ссылке
 * @clickedAt когда перешли
 * @shortCode по какой сслыке
 */
public class LinkClick {
    private String shortCode;
    private LocalDateTime clickedAt; 
 
    public LinkClick(String shortCode, LocalDateTime clickedAt) {
        this.shortCode = shortCode;
        this.clickedAt = clickedAt; 
    }
 
}