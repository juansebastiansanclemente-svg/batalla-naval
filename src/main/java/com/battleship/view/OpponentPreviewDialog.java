package com.battleship.view;

import com.battleship.model.Board;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Modal used by HU-3 to verify the machine fleet before the battle starts.
 *
 * <p>The dialog shows a read-only board with every enemy ship visible. It is
 * only opened from the placement screen and the controller additionally rejects
 * the request once the match is running.</p>
 *
 * @author Batalla Naval team
 */
public final class OpponentPreviewDialog extends Dialog<Void> {

    private static final String STYLESHEET = "/com/battleship/view/game.css";

    /**
     * Creates the verification dialog.
     *
     * @param owner        owner window, may be {@code null}
     * @param machineBoard machine board to show
     */
    public OpponentPreviewDialog(Window owner, Board machineBoard) {
        if (owner != null) {
            initOwner(owner);
        }
        setTitle("Verificación · Flota enemiga");
        setResizable(false);

        DialogPane pane = getDialogPane();
        pane.getStyleClass().add("app-dialog");
        if (OpponentPreviewDialog.class.getResource(STYLESHEET) != null) {
            pane.getStylesheets().add(
                    OpponentPreviewDialog.class.getResource(STYLESHEET).toExternalForm());
        }
        ButtonType close = new ButtonType("Cerrar", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().add(close);

        Label eyebrow = new Label("MODO VERIFICACIÓN");
        eyebrow.getStyleClass().addAll("pill", "pill-accent");
        Label title = new Label("Flota enemiga");
        title.getStyleClass().add("form-title");
        Label subtitle = new Label(
                "Comprueba que la máquina colocó sus diez barcos correctamente.");
        subtitle.getStyleClass().add("form-description");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(430);

        BoardView boardView = new BoardView(true, false, 26);
        boardView.setBoard(machineBoard);
        BoardPanel boardPanel = new BoardPanel(
                "Tablero de posición de la máquina",
                "Solo visible antes de comenzar la partida.",
                boardView, true);
        boardPanel.setBadge("10 barcos");

        Label note = new Label(
                "Durante la partida el tablero enemigo permanece oculto.");
        note.getStyleClass().add("preview-note");
        note.setWrapText(true);
        note.setMaxWidth(430);

        VBox content = new VBox(8, eyebrow, title, subtitle, boardPanel, note);
        content.setAlignment(Pos.TOP_LEFT);
        content.setPadding(new Insets(2, 4, 2, 4));
        content.setPrefWidth(450);
        pane.setContent(content);
    }
}
