package com.battleship.view;

import com.battleship.controller.GameController;
import com.battleship.model.GameState;
import com.battleship.model.GameStatus;
import com.battleship.persistence.PersistenceException;
import com.battleship.persistence.SaveSummary;
import java.util.Optional;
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
     *
     * <p>HU-6: when a saved match exists and is still in progress, the screen
     * offers to continue it. A saved match that has already finished is deleted
     * so the player is forced to start a new game.</p>
     */
    public void showStart() {
        Optional<SaveSummary> savedGame = Optional.empty();
        String notice = null;
        if (controller.hasSavedGame()) {
            try {
                savedGame = controller.getSavedGameSummary();
            } catch (PersistenceException exception) {
                controller.discardSavedGame();
                notice = "No se pudo leer la partida guardada. Comienza una nueva.";
            }
            if (savedGame.isPresent() && savedGame.get().isFinished()) {
                controller.discardSavedGame();
                savedGame = Optional.empty();
                notice = "La partida guardada ya había terminado. Comienza una nueva.";
            }
        }
        setView(new StartView(controller, this, savedGame.orElse(null), notice));
    }

    /**
     * Restores the last automatic save and opens the correct screen.
     *
     * <p>A match that was still placing the fleet returns to the placement
     * screen; a match in progress returns to the battle screen.</p>
     */
    public void continueSavedGame() {
        try {
            if (!controller.loadLastGame()) {
                showStart();
                return;
            }
            GameState state = controller.getState();
            if (state.getStatus() == GameStatus.SETUP) {
                showPlacement();
            } else if (state.getStatus().isInProgress()) {
                showGame();
            } else {
                controller.discardSavedGame();
                showStart();
            }
        } catch (PersistenceException exception) {
            controller.discardSavedGame();
            Alerts.error("No se pudo cargar la partida", exception.getMessage());
            showStart();
        }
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
