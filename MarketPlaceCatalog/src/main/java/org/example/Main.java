package org.example;


import org.example.model.Product;
import org.example.model.User;
import org.example.repository.ProductRepository;
import org.example.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ProductRepository productRepo = ProductRepository.loadFromFile();
        UserRepository userRepo = UserRepository.loadFromFile();
        User currentUser = null;

        while (true) {
            String userStatus = currentUser == null ? "Гость (только просмотр)" : "ADMIN: " + currentUser.getLogin();
            System.out.println("== МЕНЮ == (" + userStatus + ")");
            System.out.println("== МЕНЮ ==");
            System.out.println("1. Все товары");
            System.out.println("2. Добавить");
            System.out.println("3. Удалить по ID");
            System.out.println("4. Найти по ID");
            System.out.println("5. Фильтр");
            System.out.println("6. Логин");
            System.out.println("7. Регистрация (создаёт ADMIN)");
            System.out.println("8. Логаут");
            System.out.println("0. Выход");
            System.out.print("Опция: ");

            String input = scanner.nextLine().trim();

            // Защита: админ если currentUser != null
            if (input.matches("2|3") && currentUser == null) { // Добавлять и удалять может только администратор
                System.out.println("Доступ запрещён! Только для ADMIN. Сначала логин/регистрация.");
                // пауза
                continue;
            }

            switch (input) {
                case "1": // Показать все товары
                    System.out.println("== Все товары (" + productRepo.findAll().size() + ") ==");
                    if (productRepo.findAll().isEmpty()) {
                        System.out.println("Каталог пуст!");
                    } else {
                        productRepo.findAll().forEach(System.out::println);
                    }
                    break;

                case "2": // Добавить товар
                    try {
                        System.out.print("Введите бренд: ");
                        String brand = scanner.nextLine().trim();

                        System.out.print("Введите название: ");
                        String name = scanner.nextLine().trim();

                        System.out.print("Введите категорию: ");
                        String category = scanner.nextLine().trim();

                        System.out.print("Введите цену: ");
                        double price = Double.parseDouble(scanner.nextLine().trim());

                        if (brand.isEmpty() || name.isEmpty() || category.isEmpty()) { // ВОПРОС: Валидация — нужно? Что если пусто?
                            System.out.println("Ошибка: поля не могут быть пустыми!");
                        } else {
                            Product newProduct = new Product(brand, name, category, price);
                            productRepo.add(newProduct);
                            System.out.println("Товар добавлен! ID: " + newProduct.getId());
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Ошибка: цена должна быть числом!");
                    }
                    break;

                case "3": // Удалить по ID
                    System.out.print("Введите ID для удаления: ");
                    try {
                        long id = Long.parseLong(scanner.nextLine().trim());
                        Product removed = productRepo.getProductById(id);
                        if (removed != null) {
                            productRepo.remove(id);
                            System.out.println("Удалён: " + removed);
                        } else {
                            System.out.println("Товар с ID " + id + " не найден!");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("ID должен быть числом!");
                    }
                    break;

                case "4": // Найти по ID
                    System.out.print("Введите ID для поиска: ");
                    try {
                        long id = Long.parseLong(scanner.nextLine().trim());
                        Product found = productRepo.getProductById(id);
                        if (found != null) {
                            System.out.println("Найден: " + found);
                        } else {
                            System.out.println("Товар с ID " + id + " не найден!");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("ID должен быть числом!");
                    }
                    break;

                case "5":
                    while (true) {
                        System.out.println("\n=== ФИЛЬТРАЦИЯ ===");
                        System.out.println("1. По названию (частичное совпадение)");
                        System.out.println("2. По категории");
                        System.out.println("3. По бренду");
                        System.out.println("4. По цене (от и до)");
                        System.out.println("0. Назад в главное меню");
                        System.out.print("Выберите тип: ");
                        String filterChoice = scanner.nextLine().trim();

                        List<Product> results = new ArrayList<>();

                        switch (filterChoice) {
                            case "1":
                                System.out.print("Введите часть названия: ");
                                String namePart = scanner.nextLine().trim();
                                results = productRepo.filterByName(namePart);
                                break;

                            case "2":
                                System.out.print("Введите категорию: ");
                                String cat = scanner.nextLine().trim();
                                results = productRepo.filterByCategory(cat);
                                break;

                            case "3":
                                System.out.print("Введите бренд: ");
                                String brand = scanner.nextLine().trim();
                                results = productRepo.filterByBrand(brand);
                                break;

                            case "4":
                                try {
                                    System.out.print("Минимальная цена: ");
                                    double min = Double.parseDouble(scanner.nextLine().trim());
                                    System.out.print("Максимальная цена: ");
                                    double max = Double.parseDouble(scanner.nextLine().trim());
                                    results = productRepo.filterByPriceRange(min, max);
                                } catch (NumberFormatException e) {
                                    System.out.println("Ошибка: введите числа!");
                                    continue;
                                }
                                break;

                            case "0":
                                System.out.println("Возврат в главное меню...");
                                break; // ← ВЫХОД ИЗ while

                            default:
                                System.out.println("Неверный выбор!");
                                continue;
                        }


                        System.out.println("\n== Найдено: " + results.size() + " товар(ов) ==");
                        if (results.isEmpty()) {
                            System.out.println("Ничего не найдено.");
                        } else {
                            results.forEach(System.out::println);
                        }

                        System.out.println("\nНажмите Enter, чтобы продолжить ...");
                        scanner.nextLine();
                        break;
                    }
                    break;
                case "6": // Логин
                    System.out.print("Логин: ");
                    String login = scanner.nextLine().trim();
                    System.out.print("Пароль: ");
                    String password = scanner.nextLine();
                    User user = userRepo.findByLogin(login);
                    if (user != null && user.checkPassword(password)) {
                        currentUser = user;
                        System.out.println("Вход как ADMIN!");
                    } else {
                        System.out.println("Неверно!");
                    }
                    break;

                case "7": // Регистрация = новый ADMIN
                    System.out.print("Новый логин: ");
                    String newLogin = scanner.nextLine().trim();
                    System.out.print("Пароль: ");
                    String newPassword = scanner.nextLine();
                    try {
                        userRepo.register(newLogin, newPassword);
                        System.out.println("Зарегистрирован новый ADMIN!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case "8":
                    if (currentUser != null) {
                        System.out.println("Логаут");
                        currentUser = null;
                    }
                    break;

                case "0":
                    productRepo.saveToFile();
                    userRepo.saveToFile();
                    return;


            }


        }
    }
}