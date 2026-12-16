package com.battleship.view;

import com.battleship.model.Board;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Modal used by HU-3 to verify the machine fleet before the battle starts.
 *
 * <p>The dialog shows a read-only board with every enemy ship visible. It is
 * only opened from the placement screen and the controller additionally rejects
 * the request once the match is running. Its static content is declared in
 * {@code opponent-preview-dialog.fxml}; the read-only board is inserted into
 * the FXML container.</p>
 *
 * @author Batalla Naval team
 */
public final class OpponentPreviewDialog extends Dialog<Void> {

    private static final String STYLESHEET = "/com/battleship/view/game.css";

    @FXML
    private VBox boardContainer;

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

        VBox content = loadContent();
        BoardView boardView = new BoardView(true, false, 26);
        boardView.setBoard(machineBoard);
        BoardPanel boardPanel = new BoardPanel(
                "Tablero de posición de la máquina",
                "Solo visible antes de comenzar la partida.",
                boardView, true);
        boardPanel.setBadge("10 barcos");
        boardContainer.getChildren().add(boardPanel);
        pane.setContent(content);
    }

    private VBox loadContent() {
        FXMLLoader loader = new FXMLLoader(
                OpponentPreviewDialog.class.getResource("opponent-preview-dialog.fxml"));
        loader.setController(this);
        try {
            return loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "No se pudo cargar opponent-preview-dialog.fxml", exception);
        }
    }
}
