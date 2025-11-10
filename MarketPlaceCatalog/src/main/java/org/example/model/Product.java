package org.example.model;

import java.io.Serializable;
import java.util.Objects;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;
    private final String brand;
    private String name;
    private String category;
    private double price;

    private static long nextId = 1;

    public Product(String brand, String name, String category, double price) {
        this.id = nextId++;
        this.brand = brand;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    // Геттеры
    public long getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public void setName(String name) {
        this.name = name;
    } // ВОПРОС: Для редактирования товара

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Бренд: " + brand + " | Название: " + name +
                " | Категория: " + category + " | Цена: " + price;
    }
}
