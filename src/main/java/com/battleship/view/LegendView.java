package com.battleship.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

/**
 * Small legend that explains the marks used on the boards.
 *
 * @author Batalla Naval team
 */
public final class LegendView {

    private LegendView() {
        // Utility class.
    }

    /**
     * Creates the legend.
     *
     * @return horizontal legend node
     */
    public static HBox create() {
        HBox legend = new HBox(12,
                item(createdMissMarker(), "Agua"),
                item(createdHitMarker(), "Tocado"),
                item(createdSunkMarker(), "Hundido"),
                item(createdShipMarker(), "Barco"));
        legend.getStyleClass().add("board-legend");
        legend.setAlignment(Pos.CENTER);
        return legend;
    }

    private static HBox item(Region marker, String text) {
        Label label = new Label(text);
        label.getStyleClass().add("legend-text");
        HBox item = new HBox(5, marker, label);
        item.setAlignment(Pos.CENTER);
        return item;
    }

    private static Region createdMissMarker() {
        StackPane marker = markerBox();
        Line first = new Line(3, 3, 13, 13);
        Line second = new Line(13, 3, 3, 13);
        for (Line line : new Line[]{first, second}) {
            line.setStroke(ViewPalette.MISS);
            line.setStrokeWidth(2);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
        }
        marker.getChildren().addAll(first, second);
        marker.getStyleClass().add("legend-marker-miss");
        return marker;
    }

    private static Region createdHitMarker() {
        StackPane marker = markerBox();
        Circle circle = new Circle(8, ViewPalette.HIT);
        Circle core = new Circle(3, javafx.scene.paint.Color.WHITE);
        marker.getChildren().addAll(circle, core);
        marker.getStyleClass().add("legend-marker-hit");
        return marker;
    }

    private static Region createdSunkMarker() {
        StackPane marker = markerBox();
        Rectangle rectangle = new Rectangle(13, 9, ViewPalette.SUNK);
        rectangle.setArcWidth(3);
        rectangle.setArcHeight(3);
        marker.getChildren().add(rectangle);
        marker.getStyleClass().add("legend-marker-sunk");
        return marker;
    }

    private static Region createdShipMarker() {
        StackPane marker = markerBox();
        Rectangle rectangle = new Rectangle(14, 8, ViewPalette.ACCENT);
        rectangle.setArcWidth(4);
        rectangle.setArcHeight(4);
        marker.getChildren().add(rectangle);
        marker.getStyleClass().add("legend-marker-ship");
        return marker;
    }

    private static StackPane markerBox() {
        StackPane marker = new StackPane();
        marker.setPrefSize(16, 16);
        marker.setMinSize(16, 16);
        marker.setMaxSize(16, 16);
        marker.getStyleClass().add("legend-marker");
        return marker;
    }
}
