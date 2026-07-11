package com.lms;

import com.lms.views.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main application entry point
 */
public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            LoginView loginView = new LoginView(primaryStage);
            Scene scene = new Scene(loginView.getRoot(), 500, 400);
            
            // Apply light theme by default
            scene.getStylesheets().add(getClass().getResource("/styles/light-theme.css").toExternalForm());
            
            primaryStage.setTitle("Library Management System - Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

