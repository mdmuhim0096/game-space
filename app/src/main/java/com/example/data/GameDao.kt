package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM game_profiles ORDER BY lastPlayedAt DESC, appName ASC")
    fun observeAllGames(): Flow<List<GameProfile>>

    @Query("SELECT * FROM game_profiles")
    suspend fun getAllGamesOnce(): List<GameProfile>

    @Query("SELECT packageName FROM game_profiles")
    suspend fun getAllPackageNamesOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(games: List<GameProfile>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGame(game: GameProfile)

    @Query("DELETE FROM game_profiles WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)

    @Query("UPDATE game_profiles SET lastPlayedAt = :timestamp, totalSessions = totalSessions + 1 WHERE packageName = :packageName")
    suspend fun recordSession(packageName: String, timestamp: Long)
}
