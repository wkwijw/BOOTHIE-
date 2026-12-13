package com.boothie.memories.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "memories")
public class MemoryItem {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String fileUri;
    public String mediaType;
    public long createdAt;

    public MemoryItem(
            String title,
            String fileUri,
            String mediaType,
            long createdAt
    ) {
        this.title = title;
        this.fileUri = fileUri;
        this.mediaType = mediaType;
        this.createdAt = createdAt;
    }
}