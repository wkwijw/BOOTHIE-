package com.boothie.memories.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {MemoryItem.class},
        version = 1,
        exportSchema = false
)
public abstract class MemoryDatabase extends RoomDatabase {

    private static volatile MemoryDatabase INSTANCE;

    public abstract MemoryDao memoryDao();

    public static MemoryDatabase getInstance(Context context) {

        if (INSTANCE == null) {

            synchronized (MemoryDatabase.class) {

                if (INSTANCE == null) {

                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MemoryDatabase.class,
                            "boothie_memories.db"
                    ).build();
                }
            }
        }

        return INSTANCE;
    }
}