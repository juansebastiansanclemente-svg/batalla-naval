package com.battleship;

import com.battleship.controller.GameController;
import com.battleship.persistence.FileGameRepository;
import com.battleship.view.MainView;
import java.util.Objects;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX entry point of the Battleship game.
 *
 * <p>Builds the controller and the root view, loads the stylesheet and shows the
 * main window.</p>
 *
 * @author Batalla Naval team
 */
public class App extends Application {

    private static final String STYLESHEET = "/com/battleship/view/game.css";

    /**
     * Builds and shows the main window.
     *
     * @param stage the primary stage provided by JavaFX
     */
    @Override
    public void start(Stage stage) {
        GameController controller = new GameController(new FileGameRepository());
        MainView root = new MainView(controller);
        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource(STYLESHEET),
                "Missing stylesheet " + STYLESHEET).toExternalForm());
        stage.setTitle("Batalla Naval");
        stage.setMinWidth(1220);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }
}
