package com.duoc.biblio_db;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/com/duoc/biblio_db/view/MainView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1050, 650);
        stage.setTitle("Biblio_DB - Gestión de Biblioteca");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}