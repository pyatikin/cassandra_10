package com.pyatkin;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

import java.util.Arrays;

import static com.mongodb.client.model.Accumulators.avg;
import static com.mongodb.client.model.Accumulators.sum;
import static com.mongodb.client.model.Aggregates.*;
import static com.mongodb.client.model.Filters.*;

public class ShopDatabaseQueries {

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "shop_db";

    public static void main(String[] args) {
        try (MongoClient mongoClient = MongoClients.create(CONNECTION_STRING)) {
            MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);

            System.out.println("=== Задача №1: Поиск данных ===\n");
            task1SearchQueries(database);

            System.out.println("\n=== Задача №2: Агрегация данных ===\n");
            task2AggregationQueries(database);

            System.out.println("\n=== Задача №3: Индексация и оптимизация ===\n");
            task3IndexingAndOptimization(database);
        }
    }

    private static void task1SearchQueries(MongoDatabase database) {
        MongoCollection<Document> users = database.getCollection("users");
        MongoCollection<Document> products = database.getCollection("products");

        System.out.println("1. Пользователи из Москвы:");
        users.find(eq("address.city", "Москва"))
                .forEach(doc -> System.out.println(doc.toJson()));

        System.out.println("\n2. Телефоны дешевле 30000:");
        products.find(and(eq("category", "телефоны"), lt("price", 30000)))
                .forEach(doc -> System.out.println(doc.toJson()));

        System.out.println("\n3. Топ-3 товара по рейтингу:");
        products.find()
                .sort(Sorts.descending("rating"))
                .limit(3)
                .forEach(doc -> System.out.println(doc.toJson()));
    }

    private static void task2AggregationQueries(MongoDatabase database) {
        MongoCollection<Document> users = database.getCollection("users");
        MongoCollection<Document> products = database.getCollection("products");

        System.out.println("1. Средняя цена по категориям:");
        products.aggregate(Arrays.asList(
                group("$category", avg("avgPrice", "$price"))
        )).forEach(doc -> System.out.println(doc.toJson()));

        System.out.println("\n2. Количество товаров по категориям:");
        products.aggregate(Arrays.asList(
                group("$category", sum("count", 1))
        )).forEach(doc -> System.out.println(doc.toJson()));

        System.out.println("\n3. Пользователи с более чем 3 заказами:");
        users.aggregate(Arrays.asList(
                match(gt("orders_count", 3)),
                sort(Sorts.descending("orders_count"))
        )).forEach(doc -> System.out.println(doc.toJson()));
    }

    private static void task3IndexingAndOptimization(MongoDatabase database) {
        MongoCollection<Document> products = database.getCollection("products");

        System.out.println("1. Создание индексов:");
        products.createIndex(Indexes.ascending("category"));
        products.createIndex(Indexes.ascending("price"));
        System.out.println("Индексы созданы для полей: category, price");

        System.out.println("\n2. Анализ производительности запроса:");
        Document explainResult = products.find(eq("category", "телефоны"))
                .explain();
        System.out.println(explainResult.toJson());
    }
}
