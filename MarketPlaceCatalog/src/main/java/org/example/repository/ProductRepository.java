package org.example.repository;

import org.example.model.Product;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class ProductRepository implements Serializable{
    private static final long serialVersionUID = 1L;
    private static final String FILE_NAME = "catalog.dat";

    private final Map<Long, Product> productsById = new HashMap<>();
    private final Map<String, List<Product>> byCategory = new HashMap<>();
    private final Map<String, List<Product>> byBrand = new HashMap<>();

    // === ФИЛЬТРАЦИЯ ПО НАЗВАНИЮ (частичное совпадение, нечувствительно к регистру) ===
    public List<Product> filterByName(String namePart) {
        if (namePart == null || namePart.trim().isEmpty()) {
            return new ArrayList<>(productsById.values());
        }
        String lower = namePart.toLowerCase();
        return productsById.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    // === ФИЛЬТРАЦИЯ ПО КАТЕГОРИИ (уже есть — переименуем для единообразия) ===
    public List<Product> filterByCategory(String category) {
        return byCategory.getOrDefault(category, Collections.emptyList());
    }

    // === ФИЛЬТРАЦИЯ ПО БРЕНДУ (уже есть) ===
    public List<Product> filterByBrand(String brand) {
        return byBrand.getOrDefault(brand, Collections.emptyList());
    }

    // === ФИЛЬТРАЦИЯ ПО ЦЕНЕ (от min до max) ===
    public List<Product> filterByPriceRange(double minPrice, double maxPrice) {
        return productsById.values().stream()
                .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                .collect(Collectors.toList());
    }

    // Добавление
    public void add(Product product) {
        productsById.put(product.getId(), product);
        addToIndex(byCategory, product.getCategory(), product);
        addToIndex(byBrand, product.getBrand(), product);
    }

    // Удаление
    public void remove(long id) {
        Product product = productsById.remove(id);
        if (product != null) {
            removeFromIndex(byCategory, product.getCategory(), product);
            removeFromIndex(byBrand, product.getBrand(), product);
        }
    }

    // По ID
    public Product getProductById(long id) {
        return productsById.get(id);
    }

    // Все
    public Collection<Product> findAll() {
        return productsById.values();
    }

    // Фильтрация (кэш!)
    public List<Product> findByCategory(String category) {
        return new ArrayList<>(byCategory.getOrDefault(category, Collections.emptyList()));
    }



    // Вспомогательные для индексов
    private void addToIndex(Map<String, List<Product>> index, String key, Product product) {
        index.computeIfAbsent(key, k -> new ArrayList<>()).add(product);
    }

    private void removeFromIndex(Map<String, List<Product>> index, String key, Product product) {
        List<Product> list = index.get(key);
        if (list != null) {
            list.remove(product);
            if (list.isEmpty()) index.remove(key);
        }
    }

    // Сохранение в файл
    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(this);
            System.out.println("Данные сохранены в " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // Загрузка из файла
    public static ProductRepository loadFromFile() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                ProductRepository repo = (ProductRepository) ois.readObject();
                System.out.println("Данные загружены из " + FILE_NAME);
                return repo;
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ошибка загрузки: " + e.getMessage() + ". Новый каталог.");
            }
        }
        return new ProductRepository(); // Если файла нет — новый
    }
}