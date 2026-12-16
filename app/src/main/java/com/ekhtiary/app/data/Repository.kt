package com.ekhtiary.app.data

import kotlinx.coroutines.flow.Flow

class Repository(private val db: AppDatabase) {
    private val dao = db.dao()

    val laptops: Flow<List<Laptop>> = dao.observeLaptops()

    fun reviews(laptopId: Long): Flow<List<Review>> = dao.observeReviews(laptopId)

    suspend fun addReview(review: Review) = dao.insertReview(review)

    val feedback: Flow<List<AppFeedback>> = dao.observeFeedback()

    suspend fun addFeedback(item: AppFeedback) = dao.insertFeedback(item)

    /** Adds demo data on first launch only. Prices/specs are sample data. */
    suspend fun seedIfEmpty() {
        if (dao.count() > 0) return
        dao.insertLaptops(
            listOf(
                Laptop(brand = "Lenovo", model = "IdeaPad Slim 3", price = 22500.0, cpu = "Intel Core i5-1235U", ram = "8 GB", storage = "512 GB SSD", gpu = "Intel Iris Xe", display = "15.6\" FHD"),
                Laptop(brand = "Lenovo", model = "LOQ 15", price = 38900.0, cpu = "Intel Core i5-12450H", ram = "16 GB", storage = "512 GB SSD", gpu = "NVIDIA RTX 3050 6GB", display = "15.6\" FHD 144Hz"),
                Laptop(brand = "Lenovo", model = "ThinkPad E14", price = 31500.0, cpu = "Intel Core i7-1355U", ram = "16 GB", storage = "512 GB SSD", gpu = "Intel Iris Xe", display = "14\" WUXGA"),
                Laptop(brand = "HP", model = "15-fd0000", price = 24900.0, cpu = "Intel Core i5-1335U", ram = "8 GB", storage = "512 GB SSD", gpu = "Intel Iris Xe", display = "15.6\" FHD"),
                Laptop(brand = "HP", model = "Pavilion 14", price = 29800.0, cpu = "AMD Ryzen 5 7530U", ram = "16 GB", storage = "512 GB SSD", gpu = "AMD Radeon Graphics", display = "14\" FHD IPS"),
                Laptop(brand = "HP", model = "Victus 16", price = 45500.0, cpu = "AMD Ryzen 7 7840HS", ram = "16 GB", storage = "1 TB SSD", gpu = "NVIDIA RTX 4060 8GB", display = "16.1\" FHD 144Hz"),
                Laptop(brand = "Dell", model = "Inspiron 15 3520", price = 21900.0, cpu = "Intel Core i3-1215U", ram = "8 GB", storage = "256 GB SSD", gpu = "Intel UHD Graphics", display = "15.6\" FHD"),
                Laptop(brand = "Dell", model = "XPS 13 9340", price = 78000.0, cpu = "Intel Core Ultra 7 155H", ram = "16 GB", storage = "512 GB SSD", gpu = "Intel Arc Graphics", display = "13.4\" FHD+"),
                Laptop(brand = "ASUS", model = "Vivobook 15", price = 23800.0, cpu = "Intel Core i5-1235U", ram = "8 GB", storage = "512 GB SSD", gpu = "Intel Iris Xe", display = "15.6\" FHD OLED"),
                Laptop(brand = "ASUS", model = "TUF Gaming F15", price = 42000.0, cpu = "Intel Core i7-12700H", ram = "16 GB", storage = "512 GB SSD", gpu = "NVIDIA RTX 4050 6GB", display = "15.6\" FHD 144Hz"),
                Laptop(brand = "Acer", model = "Aspire 5", price = 26500.0, cpu = "Intel Core i5-1335U", ram = "16 GB", storage = "512 GB SSD", gpu = "Intel Iris Xe", display = "15.6\" FHD IPS"),
                Laptop(brand = "Apple", model = "MacBook Air M2", price = 62000.0, cpu = "Apple M2 (8-core)", ram = "8 GB", storage = "256 GB SSD", gpu = "Apple 8-core GPU", display = "13.6\" Liquid Retina")
            )
        )
        dao.insertReviews(
            listOf(
                Review(laptopId = 1, author = "Ahmed", rating = 4, comment = "Good value for study and office work."),
                Review(laptopId = 2, author = "Mona", rating = 5, comment = "Great screen and runs games smoothly.")
            )
        )
    }
}
