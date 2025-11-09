package org.linkshorter;  

import java.net.URI;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

import org.linkshorter.exception.*;
import org.linkshorter.models.LinkStatistics;
import org.linkshorter.models.ShortLink;
import org.linkshorter.service.LinkShortenerService;
import org.linkshorter.service.UserSessionService;

import java.awt.Desktop;

public class Main {
    private static final LinkShortenerService linkService = new LinkShortenerService();
    private static final UserSessionService userService = new UserSessionService();
    private static final String SESSION_ID = "console_session";
    private static final Scanner scanner = new Scanner(System.in);
    private static UUID currentUserId;
    
    public static void main(String[] args) { 
        printHeader("Добро пожаловать в < СЕРВИС СОКРАЩЕНИЯ ССЫЛОК >");
        initializeUser();
        
        boolean running = true;
        while (running) {
            try {
                showMainMenu();
                int choice = getMenuChoice();
                
                switch (choice) {
                            case 1:
                                createShortLink();
                                break;
                            case 2:
                                redirectToLink();
                                break;
                            case 3:
                                showUserLinks();
                                break;
                            case 4:
                                showLinkStatistics();
                                break;
                            case 5:
                                changeUser();
                                break;
                            case 0:
                                running = false;
                                System.out.println("До свидания!");
                            break;
                            default:
                                System.out.println("Неверный выбор. Попробуйте снова.");
                                break;
                }
                
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
                scanner.nextLine();  
            }
        }
        
        scanner.close();
    }
    
    private static void initializeUser() {
        // currentUserId = UUID.randomUUID(); 
         currentUserId = userService.getOrCreateUser(SESSION_ID);
         System.out.println( "\n- Создан новый пользователь: " + currentUserId);
         
    }

     // Метод меню основного
    private static void showMainMenu() { 
       String menu = """ 
            >>> Главное меню <<<
              1. Создать короткую ссылку
              2. Перейти по короткой ссылке
              3. Мои ссылки
              4. Статистика ссылки
              5. Сменить пользователя
              0. Выход
              """;
        printHeader(menu); 
        System.out.print("Выберите действие: ");
    }
    
    private static int getMenuChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    // Метод создания новой ссылки  
    private static void createShortLink() { 
        printHeader("> Форма создания новой ссылки <");
        
        System.out.print(">>> Введите длинный URL: ");
        String originalUrl = scanner.nextLine();
        
        System.out.print(">>> Введите лимит переходов (по умолчанию 10): ");
        String limitInput = scanner.nextLine();
        int clickLimit = limitInput.isEmpty() ? 10 : Integer.parseInt(limitInput);
        
        try {
            String shortUrl = linkService.createShortLink(originalUrl, currentUserId, clickLimit);
            System.out.println("Короткая ссылка создана: " + shortUrl);
            System.out.println("Ссылка действительна 24 часа");
            System.out.println("Лимит переходов: " + clickLimit);
            
        } catch (Exception e) {
            System.out.println("\n Ошибка при создании ссылки: " + e.getMessage());
        }
    }
    // Метод перенаправляет в браузер по ссылке
    private static void redirectToLink() { 
        printHeader(">>> Перейти по ссылке" );
        System.out.print(">>> Введите короткий код (после clck.ru/): ");
        String shortCode = scanner.nextLine();
        
        try {
            String originalUrl = linkService.getOriginalUrl(shortCode);
            System.out.println("Перенаправление на: " + originalUrl);
            Desktop.getDesktop().browse(new URI(originalUrl)); 
            
        } catch (LinkNotFoundException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } catch (LinkExpiredException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } catch (LinkLimitExceededException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
    // Метод просмотра ссылок созданным юзером
    private static void showUserLinks() { 
         List<ShortLink> userLinks = linkService.getUserLinks(currentUserId);
        
        if (userLinks.isEmpty()) {
            System.out.println("У вас нет созданных ссылок");
            return;
        }
        printHeader("> Мои ссылки <\n\n" +" >>> Найдено ссылок: " + userLinks.size()); 
        System.out.println();
        
        for (int i = 0; i < userLinks.size(); i++) {
            ShortLink link = userLinks.get(i); 
            
            System.out.println(" >>> "+(i + 1) + ". " + "clck.ru/" + link.getShortCode());
            System.out.println("    Оригинальный URL: " + link.getOriginalUrl());
            System.out.println("    Всего переходов: " + link.getCurrentClicks() + "/" + link.getClickLimit());
            System.out.println("    Создана: " + link.getCreatedAt());
            System.out.println("    Истекает: " + link.getExpiresAt());
            System.out.println("    Активна: "  + (link.isActive() ? "Да" : "Нет"));
            System.out.println();
        } 
    }
    // Метод промотра статистики
    private static void showLinkStatistics() {
        printHeader(">>> Статистика" ); 
        System.out.print(">>> Введите короткий код ссылки: ");
        String shortCode = scanner.nextLine();
        
        try {
            LinkStatistics stats = linkService.getLinkStatistics(shortCode, currentUserId);
            printHeader(">>> Статистика для: clck.ru/" + shortCode
                +"\n        Оригинальный URL: " + stats.getOriginalUrl()
                +"\n        Всего переходов: " + stats.getTotalClicks() + "/" + stats.getClickLimit()
                +"\n        Создана: " + stats.getCreatedAt()
                +"\n        Истекает: " + stats.getExpiresAt()
                +"\n        Активна: " + (stats.isActive() ? "Да" : "Нет")
            );   
            
            if (stats.getClickHistory() != null && !stats.getClickHistory().isEmpty()) {
                System.out.println(">ВНИМАНИЕ<");
                System.out.println("Переход по ссылке был: " + stats.getClickHistory().size() + " раз");
                int differnce = stats.getClickLimit()-stats.getClickHistory().size();
                System.out.println("Осталось переходов: " + differnce + " раз");
            }
            
        } catch (Exception e) {
            System.out.println("Ошибка при получении статистики: " + e.getMessage());
        }
    }
    // Метод создание новго uuid для юзера
    private static void changeUser() { 
        userService.switchUser(SESSION_ID);
        currentUserId = userService.getOrCreateUser(SESSION_ID);
        printHeader("\n >>> Смена пользователя \n - Создан новый пользователь: "+ UUID.randomUUID()+"\n - Все созданные ссылки будут привязаны к новому пользователю");
    
    }
    // Метод заголовков
    private static void printHeader(String title) {
        System.out.println("\n" + "-".repeat(100));
        System.out.println("   " + title);
    }

}