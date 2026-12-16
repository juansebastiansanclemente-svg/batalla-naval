package com.battleship.view;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Modal dialog that summarizes the rules of the game.
 *
 * <p>It is opened from the <strong>Ayuda</strong> button and the {@code F1}
 * shortcut available in {@link GameView}. The dialog only displays reference
 * information and never changes the state of the match.</p>
 *
 * @author Batalla Naval team
 */
public final class HelpDialog extends Dialog<Void> {

    private static final String STYLESHEET = "/com/battleship/view/game.css";

    /**
     * Creates the rules dialog.
     *
     * @param owner owner window, may be {@code null}
     */
    public HelpDialog(Window owner) {
        if (owner != null) {
            initOwner(owner);
        }
        setTitle("Ayuda · Reglas de la batalla");
        setResizable(false);

        DialogPane pane = getDialogPane();
        pane.getStyleClass().addAll("app-dialog", "help-dialog");
        if (HelpDialog.class.getResource(STYLESHEET) != null) {
            pane.getStylesheets().add(
                    HelpDialog.class.getResource(STYLESHEET).toExternalForm());
        }
        ButtonType close = new ButtonType("Cerrar", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().add(close);

        Label eyebrow = new Label("AYUDA RÁPIDA");
        eyebrow.getStyleClass().addAll("pill", "pill-accent");
        Label title = new Label("Reglas de la batalla");
        title.getStyleClass().add("form-title");
        Label subtitle = new Label(
                "Hunde los diez barcos enemigos antes de que la máquina hunda los tuyos.");
        subtitle.getStyleClass().add("form-description");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(420);

        VBox content = new VBox(10,
                eyebrow,
                title,
                subtitle,
                fleetSection(),
                rulesSection(),
                controlsSection());
        content.setAlignment(Pos.TOP_LEFT);
        content.setPadding(new Insets(2, 4, 2, 4));
        content.setPrefWidth(440);
        pane.setContent(content);
    }

    private VBox fleetSection() {
        Label heading = sectionHeading("FLOTA DE CADA JUGADOR");

        GridPane table = new GridPane();
        table.setHgap(24);
        table.setVgap(4);
        ColumnConstraints shipColumn = new ColumnConstraints();
        shipColumn.setMinWidth(140);
        ColumnConstraints countColumn = new ColumnConstraints();
        countColumn.setHalignment(HPos.CENTER);
        countColumn.setMinWidth(70);
        ColumnConstraints cellsColumn = new ColumnConstraints();
        cellsColumn.setHalignment(HPos.CENTER);
        cellsColumn.setMinWidth(80);
        table.getColumnConstraints().addAll(shipColumn, countColumn, cellsColumn);

        addFleetRow(table, 0, true, "Barco", "Cantidad", "Casillas");
        addFleetRow(table, 1, false, "Portaaviones", "1", "4");
        addFleetRow(table, 2, false, "Submarino", "2", "3");
        addFleetRow(table, 3, false, "Destructor", "3", "2");
        addFleetRow(table, 4, false, "Fragata", "4", "1");

        return new VBox(5, heading, table);
    }

    private VBox rulesSection() {
        return new VBox(4,
                sectionHeading("RESULTADO DE CADA DISPARO"),
                rule("Agua", "la casilla estaba vacía; el turno pasa a la máquina."),
                rule("Tocado", "diste a un barco; vuelves a disparar."),
                rule("Hundido", "completaste todas las casillas del barco; vuelves a disparar."),
                rule("Tablero enemigo",
                        "un barco tocado solo muestra la explosión; su casco se revela al hundirse."));
    }

    private VBox controlsSection() {
        return new VBox(4,
                sectionHeading("CONTROLES Y COLOCACIÓN"),
                rule("Disparo", "haz clic en una casilla del tablero enemigo."),
                rule("Ayuda", "pulsa F1 o el botón Ayuda para abrir esta ventana."),
                rule("Flota",
                        "los barcos no pueden superponerse ni salir del tablero y no se mueven "
                                + "cuando empieza la batalla."));
    }

    private Label sectionHeading(String text) {
        Label heading = new Label(text);
        heading.getStyleClass().add("section-label");
        return heading;
    }

    private Label rule(String name, String description) {
        Label label = new Label("•  " + name + ": " + description);
        label.getStyleClass().add("help-rule");
        label.setWrapText(true);
        return label;
    }

    private void addFleetRow(GridPane table, int row, boolean header,
                             String ship, String count, String cells) {
        String[] values = {ship, count, cells};
        for (int column = 0; column < values.length; column++) {
            Label label = new Label(values[column]);
            label.getStyleClass().add(header ? "section-label" : "help-rule");
            table.add(label, column, row);
        }
    }
}
