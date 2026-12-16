package com.example.nabd_news.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Petit utilitaire de multithreading (cahier des charges : traitement asynchrone).
 * Room interdit les requêtes sur le thread UI : chaque accès à la base passe par
 * diskIO(...) (thread d'arrière-plan), puis le résultat revient sur l'UI via
 * mainThread(...).
 */
public final class AppExecutors {

    private static final ExecutorService DISK_IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private AppExecutors() {}

    /** Exécute la tâche sur un thread d'arrière-plan (accès Room / SQLite). */
    public static void diskIO(Runnable task) {
        DISK_IO.execute(task);
    }

    /** Exécute la tâche sur le thread principal (mise à jour de l'interface). */
    public static void mainThread(Runnable task) {
        MAIN_HANDLER.post(task);
    }
}
