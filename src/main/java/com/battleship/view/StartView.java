package com.battleship.view;

import com.battleship.controller.GameController;
import com.battleship.model.GameStatus;
import com.battleship.persistence.SaveSummary;
import java.io.IOException;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Welcome screen where the player enters a nickname and starts a new game.
 *
 * <p>The layout is declared in {@code start-view.fxml}, so it can be edited
 * with Scene Builder; this class injects the dynamic nodes, loads the saved
 * match panel (HU-6) and handles the form validation.</p>
 *
 * @author Batalla Naval team
 */
public final class StartView extends StackPane {

    private final GameController controller;
    private final MainView mainView;

    @FXML
    private HBox content;
    @FXML
    private VBox dynamicMessages;
    @FXML
    private TextField nicknameField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button startButton;

    /**
     * Creates the welcome screen.
     *
     * @param controller game controller
     * @param mainView   navigation coordinator
     * @param savedGame  summary of the saved match to continue, or {@code null}
     * @param notice     optional message shown above the form
     */
    public StartView(GameController controller, MainView mainView,
                     SaveSummary savedGame, String notice) {
        this.controller = controller;
        this.mainView = mainView;
        getStyleClass().add("start-screen");
        loadFxml();
        StackPane.setMargin(content, new Insets(30, 40, 30, 40));

        nicknameField.setOnAction(event -> startGame());
        startButton.setOnAction(event -> startGame());

        if (notice != null && !notice.isBlank()) {
            dynamicMessages.getChildren().add(noticeLabel(notice));
        }
        if (savedGame != null) {
            dynamicMessages.getChildren().add(savedGameBox(savedGame));
        }

        FadeTransition fade = new FadeTransition(Duration.millis(420), content);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        if (savedGame != null) {
            nicknameField.setText(savedGame.nickname());
        }
        nicknameField.requestFocus();
    }

    private void loadFxml() {
        FXMLLoader loader = new FXMLLoader(StartView.class.getResource("start-view.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo cargar start-view.fxml", exception);
        }
    }

    /**
     * Builds the HU-6 panel that offers to continue the saved match.
     *
     * @param savedGame saved match summary
     * @return panel with nickname, progress and continue action
     */
    private VBox savedGameBox(SaveSummary savedGame) {
        Label eyebrow = new Label("PARTIDA GUARDADA");
        eyebrow.getStyleClass().add("section-label");
        Label title = new Label("Continuar como " + savedGame.nickname());
        title.getStyleClass().add("save-title");
        Label detail = new Label(describe(savedGame));
        detail.getStyleClass().add("save-detail");
        detail.setWrapText(true);

        Button continueButton = new Button("Continuar partida");
        continueButton.getStyleClass().addAll("button", "button-secondary", "button-wide");
        continueButton.setMaxWidth(Double.MAX_VALUE);
        continueButton.setOnAction(event -> mainView.continueSavedGame());

        VBox box = new VBox(7, eyebrow, title, detail, continueButton);
        box.getStyleClass().add("save-card");
        box.setPadding(new Insets(14));
        return box;
    }

    private static String describe(SaveSummary savedGame) {
        String status = savedGame.status() == GameStatus.SETUP
                ? "Flota en preparación"
                : "Partida en curso";
        String shots = savedGame.shots() == 1
                ? "1 disparo"
                : savedGame.shots() + " disparos";
        String sunk = savedGame.totalSunkShips() == 1
                ? "1 barco hundido"
                : savedGame.totalSunkShips() + " barcos hundidos";
        return status + " · " + shots + " · " + sunk;
    }

    private Label noticeLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("notice-label");
        label.setWrapText(true);
        return label;
    }

    private void startGame() {
        String nickname = nicknameField.getText() == null ? "" : nicknameField.getText().trim();
        if (nickname.isEmpty()) {
            showError("Escribe un nickname para identificar tu partida.");
            nicknameField.requestFocus();
            return;
        }
        if (nickname.length() > 20) {
            showError("El nickname puede tener máximo 20 caracteres.");
            return;
        }
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        mainView.startNewGame(nickname);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
