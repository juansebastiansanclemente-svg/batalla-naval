package com.battleship.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Card that wraps a board with a title, a subtitle and an optional legend.
 *
 * @author Batalla Naval team
 */
public final class BoardPanel extends VBox {

    private final Label badge = new Label();
    private final Label subtitle = new Label();
    private final BoardView boardView;

    /**
     * Creates a board panel.
     *
     * @param title      panel title
     * @param subtitle   short description
     * @param boardView  board component
     * @param showLegend whether the legend should be displayed below the board
     */
    public BoardPanel(String title, String subtitle, BoardView boardView, boolean showLegend) {
        this.boardView = boardView;
        getStyleClass().add("board-panel");
        setSpacing(8);
        setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("panel-title");
        badge.getStyleClass().addAll("pill", "pill-soft");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, titleLabel, spacer, badge);
        header.setAlignment(Pos.CENTER_LEFT);

        this.subtitle.setText(subtitle);
        this.subtitle.getStyleClass().add("panel-subtitle");
        this.subtitle.setWrapText(true);

        getChildren().addAll(header, this.subtitle);
        getChildren().add(boardView);
        if (showLegend) {
            getChildren().add(LegendView.create());
        }
        setPadding(new Insets(16));
    }

    /**
     * Updates the badge on the top right corner.
     *
     * @param text badge text
     */
    public void setBadge(String text) {
        badge.setText(text);
    }

    /**
     * Updates the subtitle.
     *
     * @param text new subtitle
     */
    public void setSubtitle(String text) {
        subtitle.setText(text);
    }

    /**
     * @return wrapped board
     */
    public BoardView getBoardView() {
        return boardView;
    }

    /**
     * Redraws the board.
     */
    public void refresh() {
        boardView.refresh();
    }

    /**
     * Adds a node below the board.
     *
     * @param node node to append
     */
    public void addFooter(Node node) {
        getChildren().add(node);
    }
}
