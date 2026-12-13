package com.boothie.memories.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MemoryRepository {

    public interface ResultCallback<T> {
        void onResult(T result);
    }

    private final MemoryDao dao;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public MemoryRepository(Context context) {
        dao = MemoryDatabase
                .getInstance(context)
                .memoryDao();
    }

    public void save(
            MemoryItem memory,
            ResultCallback<Long> callback
    ) {

        executor.execute(() -> {

            long id = dao.insert(memory);

            if (callback != null) {
                mainHandler.post(() -> callback.onResult(id));
            }
        });
    }

    public void loadAll(
            ResultCallback<List<MemoryItem>> callback
    ) {

        executor.execute(() -> {

            List<MemoryItem> memories = dao.getAll();

            mainHandler.post(() -> callback.onResult(memories));
        });
    }

    public void delete(
            MemoryItem memory,
            Runnable callback
    ) {

        executor.execute(() -> {

            dao.delete(memory);

            if (callback != null) {
                mainHandler.post(callback);
            }
        });
    }

    public void getCount(
            ResultCallback<Integer> callback
    ) {

        executor.execute(() -> {

            int count = dao.getCount();

            mainHandler.post(() -> callback.onResult(count));
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}