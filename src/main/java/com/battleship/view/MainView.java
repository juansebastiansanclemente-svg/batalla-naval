package com.battleship.view;

import com.battleship.controller.GameController;
import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Root view that switches between the start, placement and game screens.
 *
 * <p>Keeping the navigation here allows the individual screens to stay focused
 * on one responsibility, which follows the MVC separation used by the project.</p>
 *
 * @author Batalla Naval team
 */
public final class MainView extends StackPane {

    private final GameController controller;
    private Node currentView;

    /**
     * Creates the root view.
     *
     * @param controller game controller shared by every screen
     */
    public MainView(GameController controller) {
        this.controller = controller;
        getStyleClass().add("app-root");
        showStart();
    }

    /**
     * Shows the welcome screen.
     */
    public void showStart() {
        setView(new StartView(controller, this));
    }

    /**
     * Creates a new match and shows the fleet placement screen.
     *
     * @param nickname player nickname
     */
    public void startNewGame(String nickname) {
        try {
            controller.createGame(nickname);
            showPlacement();
        } catch (IllegalArgumentException exception) {
            Alerts.error("Nickname inválido", exception.getMessage());
        }
    }

    /**
     * Shows the fleet placement screen for the current match.
     */
    public void showPlacement() {
        setView(new PlacementView(controller, this));
    }

    /**
     * Shows the battle screen for the current match.
     */
    public void showGame() {
        setView(new GameView(controller, this));
    }

    /**
     * Starts a new match with the same nickname.
     *
     * @param nickname player nickname
     */
    public void replay(String nickname) {
        startNewGame(nickname);
    }

    private void setView(Node view) {
        if (currentView instanceof GameView) {
            ((GameView) currentView).dispose();
        }
        currentView = view;
        getChildren().setAll(view);
        FadeTransition fade = new FadeTransition(Duration.millis(220), view);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
}
