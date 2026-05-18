package com.atb.products.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.atb.products.data.local.dao.ProductDao
import com.atb.products.data.local.entity.ProductEntity

@Database(entities = [ProductEntity::class], version = 1)
abstract class ProductsDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
}