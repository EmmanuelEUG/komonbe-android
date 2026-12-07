package com.emma.proyects.komonbe.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.emma.proyects.komonbe.core.database.entity.CachedRouteEntity

@Dao
interface RouteDao {
    @Query("SELECT * FROM cached_routes WHERE routeId = :routeId LIMIT 1")
    suspend fun findById(routeId: Int): CachedRouteEntity?

    @Query("SELECT * FROM cached_routes ORDER BY routeId DESC")
    suspend fun getAll(): List<CachedRouteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(routes: List<CachedRouteEntity>)

    @Query("DELETE FROM cached_routes")
    suspend fun clearAll()
}
