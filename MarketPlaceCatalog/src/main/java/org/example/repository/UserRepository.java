package org.example.repository;

import org.example.model.User;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class UserRepository implements Serializable{
    private static final String FILE_NAME = "users.dat";

    private final Map<String, User> usersByLogin = new HashMap<>();

    public void register(String login, String password) {
        if (usersByLogin.containsKey(login)) {
            throw new IllegalArgumentException("Логин занят!");
        }
        usersByLogin.put(login, new User(login, password));
    }

    public User findByLogin(String login) {
        return usersByLogin.get(login);
    }

    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(this);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения пользователей: " + e.getMessage());
        }
    }

    public static UserRepository loadFromFile() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                return (UserRepository) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ошибка загрузки: " + e.getMessage());
            }
        }
        UserRepository repo = new UserRepository();
        repo.register("admin", "admin");
        return repo;
    }
}