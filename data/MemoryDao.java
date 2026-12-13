package com.boothie.memories.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MemoryDao {

    @Insert
    long insert(MemoryItem memory);

    @Query("SELECT * FROM memories ORDER BY createdAt DESC")
    List<MemoryItem> getAll();

    @Query("SELECT * FROM memories WHERE id = :id LIMIT 1")
    MemoryItem getById(int id);

    @Delete
    void delete(MemoryItem memory);

    @Query("DELETE FROM memories")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM memories")
    int getCount();
}