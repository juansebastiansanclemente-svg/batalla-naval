package com.battleship.view;

import com.battleship.controller.GameController;
import com.battleship.model.GameStatus;
import com.battleship.model.ShipType;
import com.battleship.persistence.SaveSummary;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Welcome screen where the player enters a nickname and starts a new game.
 *
 * @author Batalla Naval team
 */
public final class StartView extends StackPane {

    private final GameController controller;
    private final MainView mainView;
    private final TextField nicknameField = new TextField();
    private final Label errorLabel = new Label();
    private final Button startButton = new Button("Desplegar mi flota");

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

        VBox hero = buildHero();
        VBox form = buildForm(savedGame, notice);
        HBox content = new HBox(56, hero, form);
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(1120);
        getChildren().add(content);
        StackPane.setMargin(content, new Insets(30, 40, 30, 40));

        FadeTransition fade = new FadeTransition(Duration.millis(420), content);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        if (savedGame != null) {
            nicknameField.setText(savedGame.nickname());
        }
        nicknameField.requestFocus();
    }

    private VBox buildHero() {
        Label eyebrow = new Label("FPOE · MINIPROYECTO 4");
        eyebrow.getStyleClass().add("eyebrow");

        Label title = new Label("BATALLA\nNAVAL");
        title.getStyleClass().add("hero-title");

        Label subtitle = new Label(
                "Comanda tu flota, lee el océano y hunde los diez barcos enemigos "
                        + "antes de que la máquina encuentre los tuyos.");
        subtitle.getStyleClass().add("hero-subtitle");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(500);

        HBox stats = new HBox(10,
                stat("10 × 10", "Tablero"),
                stat("10", "Barcos"),
                stat("2", "Tableros"),
                stat("1", "Rival"));
        stats.getStyleClass().add("hero-stats");

        VBox fleet = new VBox(8,
                sectionLabel("TU FLOTA"),
                fleetRow(ShipType.CARRIER, "1 portaaviones"),
                fleetRow(ShipType.SUBMARINE, "2 submarinos"),
                fleetRow(ShipType.DESTROYER, "3 destructores"),
                fleetRow(ShipType.FRIGATE, "4 fragatas"));
        fleet.getStyleClass().add("fleet-summary");

        VBox hero = new VBox(22, eyebrow, title, subtitle, stats, fleet);
        hero.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(hero, Priority.ALWAYS);
        return hero;
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-label");
        return label;
    }

    private HBox fleetRow(ShipType type, String text) {
        Rectangle swatch = new Rectangle(34, 9, ViewPalette.shipColor(type));
        swatch.setArcWidth(4);
        swatch.setArcHeight(4);
        Label label = new Label(text);
        label.getStyleClass().add("fleet-summary-text");
        HBox row = new HBox(10, swatch, label);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private VBox stat(String value, String caption) {
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("stat-caption");
        VBox stat = new VBox(2, valueLabel, captionLabel);
        stat.getStyleClass().add("stat-card");
        stat.setAlignment(Pos.CENTER);
        stat.setPadding(new Insets(8, 14, 8, 14));
        return stat;
    }

    private VBox buildForm(SaveSummary savedGame, String notice) {
        Label cardEyebrow = new Label("NUEVA PARTIDA");
        cardEyebrow.getStyleClass().add("eyebrow");

        Label title = new Label("¿Listo para zarpar?");
        title.getStyleClass().add("form-title");

        Label description = new Label(
                "Escribe tu nickname. Lo usaremos en el registro de la partida y en el archivo de guardado.");
        description.getStyleClass().add("form-description");
        description.setWrapText(true);

        Label nicknameLabel = new Label("NICKNAME");
        nicknameLabel.getStyleClass().add("field-label");
        nicknameField.setPromptText("Ej. Capitán Silva");
        nicknameField.getStyleClass().add("nickname-field");
        nicknameField.setMaxWidth(Double.MAX_VALUE);
        nicknameField.setOnAction(event -> startGame());

        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        startButton.getStyleClass().addAll("button", "button-primary", "button-wide");
        startButton.setMaxWidth(Double.MAX_VALUE);
        startButton.setOnAction(event -> startGame());

        VBox help = new VBox(6,
                helpLine("1", "Coloca tus 10 barcos en el tablero de posición."),
                helpLine("2", "Dispara al territorio enemigo: agua, tocado o hundido."),
                helpLine("3", "Repite turno si aciertas. Gana quien hunda toda la flota."));
        help.getStyleClass().add("help-box");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox card = new VBox(14);
        if (notice != null && !notice.isBlank()) {
            card.getChildren().add(noticeLabel(notice));
        }
        if (savedGame != null) {
            card.getChildren().add(savedGameBox(savedGame));
        }
        card.getChildren().addAll(cardEyebrow, title, description, nicknameLabel, nicknameField,
                errorLabel, startButton, spacer, help);
        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(30));
        card.setPrefWidth(420);
        card.setMaxWidth(420);
        return card;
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

    private HBox helpLine(String number, String text) {
        Label index = new Label(number);
        index.getStyleClass().add("help-index");
        Label label = new Label(text);
        label.getStyleClass().add("help-text");
        label.setWrapText(true);
        HBox line = new HBox(10, index, label);
        line.setAlignment(Pos.TOP_LEFT);
        return line;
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
