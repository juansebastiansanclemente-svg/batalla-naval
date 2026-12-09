package com.battleship;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;


/**
 * JavaFX Entry point of the Battleship game.
 */
public class App extends Application {
    /**
     * Builds and shows the main window.
     *
     * @param stage the primary stage provided by JavaFx
     */
    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane(new Label("Batalla Naval"));
        stage.setTitle("Batalla Naval");
        stage.setScene(new Scene(root, 640, 480));
        stage.show();
    }
}
