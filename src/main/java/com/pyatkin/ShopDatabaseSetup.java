package com.pyatkin;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class ShopDatabaseSetup {

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "shop_db";

    public static void main(String[] args) {
        try (MongoClient mongoClient = MongoClients.create(CONNECTION_STRING)) {
            MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);

            createUsers(database);
            createProducts(database);

            System.out.println("Database setup completed successfully");
        }
    }

    private static void createUsers(MongoDatabase database) {
        MongoCollection<Document> users = database.getCollection("users");
        users.drop();

        List<Document> usersList = Arrays.asList(
                createUser("Alexander", "alex@mail.ru", "2023-10-15T12:34:56",
                        "Москва", "Краснопрудная ул.", "16", "22", 3),
                createUser("Maria", "maria@yandex.ru", "2023-09-20T10:20:30",
                        "Москва", "Тверская ул.", "10", "5", 5),
                createUser("Ivan", "ivan@gmail.com", "2023-11-05T14:15:00",
                        "Санкт-Петербург", "Невский пр.", "25", "10", 2),
                createUser("Olga", "olga@mail.ru", "2023-08-12T09:00:00",
                        "Москва", "Арбат ул.", "30", "15", 7),
                createUser("Dmitry", "dmitry@inbox.ru", "2023-12-01T16:45:00",
                        "Казань", "Баумана ул.", "5", "8", 1),
                createUser("Elena", "elena@mail.ru", "2023-07-25T11:30:00",
                        "Москва", "Ленинский пр.", "45", "12", 4)
        );

        users.insertMany(usersList);
        System.out.println("Users created: " + usersList.size());
    }

    private static Document createUser(String username, String email, String registrationDate,
                                       String city, String street, String houseNumber,
                                       String apartment, int ordersCount) {
        return new Document("username", username)
                .append("email", email)
                .append("registration_date", parseDate(registrationDate))
                .append("address", new Document("city", city)
                        .append("street", street)
                        .append("house_number", houseNumber)
                        .append("apartment", apartment))
                .append("orders_count", ordersCount);
    }

    private static void createProducts(MongoDatabase database) {
        MongoCollection<Document> products = database.getCollection("products");
        products.drop();

        List<Document> productsList = Arrays.asList(
                createProduct("iPhone XR", 50000, "телефоны", 10, 4.5),
                createProduct("Samsung Galaxy A52", 25000, "телефоны", 15, 4.3),
                createProduct("Xiaomi Redmi Note 11", 18000, "телефоны", 20, 4.2),
                createProduct("iPhone 14 Pro", 95000, "телефоны", 5, 4.8),
                createProduct("MacBook Air M2", 120000, "ноутбуки", 8, 4.7),
                createProduct("Lenovo IdeaPad 3", 45000, "ноутбуки", 12, 4.1),
                createProduct("ASUS VivoBook", 55000, "ноутбуки", 10, 4.4),
                createProduct("iPad Air", 65000, "планшеты", 7, 4.6),
                createProduct("Samsung Galaxy Tab S8", 48000, "планшеты", 9, 4.3),
                createProduct("Xiaomi Pad 5", 30000, "планшеты", 14, 4.0)
        );

        products.insertMany(productsList);
        System.out.println("Products created: " + productsList.size());
    }

    private static Document createProduct(String name, int price, String category,
                                          int stockQuantity, double rating) {
        return new Document("name", name)
                .append("price", price)
                .append("category", category)
                .append("stock_quantity", stockQuantity)
                .append("rating", rating);
    }

    private static Date parseDate(String dateString) {
        return Date.from(LocalDateTime.parse(dateString).toInstant(ZoneOffset.UTC));
    }
}