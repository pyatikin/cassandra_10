// =========================
// Задача №1: Поиск данных
// =========================

// 1. Пользователи из Москвы
db.users.find({ "address.city": "Москва" })

// 2. Телефоны дешевле 30000
db.products.find({
    "category": "телефоны",
    "price": { $lt: 30000 }
})

// 3. Топ-3 товара по рейтингу
db.products.find().sort({ "rating": -1 }).limit(3)


// ============================
// Задача №2: Агрегация данных
// ============================

// 1. Средняя цена по категориям
db.products.aggregate([
    {
        $group: {
            _id: "$category",
            avgPrice: { $avg: "$price" }
        }
    }
])

// 2. Количество товаров по категориям
db.products.aggregate([
    {
        $group: {
            _id: "$category",
            count: { $sum: 1 }
        }
    }
])

// 3. Пользователи с более чем 3 заказами
db.users.aggregate([
    {
        $match: { "orders_count": { $gt: 3 } }
    },
    {
        $sort: { "orders_count": -1 }
    }
])


// =========================================
// Задача №3: Индексация и оптимизация
// =========================================

// 1. Создание индексов
db.products.createIndex({ "category": 1 })
db.products.createIndex({ "price": 1 })

// 2. Анализ производительности запроса
db.products.find({ "category": "телефоны" }).explain("executionStats")