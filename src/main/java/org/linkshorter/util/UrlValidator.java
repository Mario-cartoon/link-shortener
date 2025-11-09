package org.linkshorter.util;

public class UrlValidator {
    public static boolean isValidUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        
        return url.matches("^(https?|ftp)://[^\\s/$.?#].[^\\s]*$");
    }
    
}
