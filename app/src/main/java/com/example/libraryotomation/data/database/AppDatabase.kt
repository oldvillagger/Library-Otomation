package com.example.libraryotomation.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.libraryotomation.data.model.Book
import com.example.libraryotomation.data.model.Rental
import com.example.libraryotomation.data.model.User
import com.example.libraryotomation.utils.HashUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Book::class, User::class, Rental::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun userDao(): UserDao
    abstract fun rentalDao(): RentalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "library_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    // Admin hesabı oluştur
                    database.userDao().insertUser(
                        User(
                            name = "Admin",
                            email = "admin",
                            phone = "0000000000",
                            nationalId = "00000000000",
                            passwordHash = HashUtils.hash("admin123"),
                            role = "admin"
                        )
                    )

                    // Örnek kitaplar ekle
                    val sampleBooks = listOf(
                        Book(0, "Suç ve Ceza", "Fyodor Dostoyevski", "978-975-10-0001-1", "Roman", 3, 3, 1866, "Rus edebiyatının başyapıtlarından biri."),
                        Book(0, "Sefiller", "Victor Hugo", "978-975-10-0002-2", "Roman", 2, 2, 1862, "Jean Valjean'ın hikayesi."),
                        Book(0, "Dune", "Frank Herbert", "978-975-10-0003-3", "Bilim Kurgu", 4, 4, 1965, "Efsanevi bilim kurgu romanı."),
                        Book(0, "Sapiens", "Yuval Noah Harari", "978-975-10-0004-4", "Tarih", 3, 3, 2011, "İnsanlığın kısa tarihi."),
                        Book(0, "Küçük Prens", "Antoine de Saint-Exupéry", "978-975-10-0005-5", "Çocuk", 5, 5, 1943, "Her yaştan okura hitap eden klasik."),
                        Book(0, "1984", "George Orwell", "978-975-10-0006-6", "Roman", 3, 3, 1949, "Distopik edebiyatın zirve eseri."),
                        Book(0, "Hayvan Çiftliği", "George Orwell", "978-975-10-0007-7", "Roman", 2, 2, 1945, "Güçlü bir siyasi alegori."),
                        Book(0, "Simyacı", "Paulo Coelho", "978-975-10-0008-8", "Roman", 4, 4, 1988, "Kişisel efsane üzerine yolculuk."),
                        Book(0, "Beyaz Gemi", "Cengiz Aytmatov", "978-975-10-0009-9", "Roman", 2, 2, 1970, "Kırgız edebiyatından önemli bir eser."),
                        Book(0, "Şeker Portakalı", "José Mauro de Vasconcelos", "978-975-10-0010-0", "Roman", 3, 3, 1968, "Zeki ve duyarlı bir çocuğun hikayesi.")
                    )
                    sampleBooks.forEach { database.bookDao().insertBook(it) }
                }
            }
        }
    }
}
