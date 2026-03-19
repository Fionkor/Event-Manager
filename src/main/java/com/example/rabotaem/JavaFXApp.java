package com.example.rabotaem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class JavaFXApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("main.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1000, 700);
            primaryStage.setTitle("Event Manager - Система керування подіями");
            primaryStage.setScene(scene);
            primaryStage.show();

            System.out.println("✅ JavaFX додаток успішно запущено!");

        } catch (Exception e) {
            System.err.println("❌ Помилка запуску JavaFX додатку:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        System.out.println("🚀 Запуск JavaFX додатку...");
        launch(args);
    }
}