package com.battleship.view;

import com.battleship.model.CellState;
import com.battleship.model.Coordinate;
import com.battleship.model.Orientation;
import com.battleship.model.Ship;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

/**
 * Draws a ship with JavaFX 2D figures.
 *
 * <p>The figure is composed of rectangles, circles, polygons and lines. It is
 * rendered cell by cell so a multi-cell ship looks continuous on the board.</p>
 *
 * <p>The public {@link #create(Ship, Coordinate, CellState, double)} method acts
 * as a factory method: the view asks for a node and this class decides how to
 * build the hull, bow, sail and damage marks for each ship type (creational
 * pattern).</p>
 *
 * @author Batalla Naval team
 */
public final class ShipFigure {

    private ShipFigure() {
        // Utility class.
    }

    /**
     * Creates the 2D figure for one cell of a ship.
     *
     * @param ship     ship that owns the cell
     * @param cell     cell being drawn
     * @param state    current cell state
     * @param cellSize size of the board cell in pixels
     * @return a node ready to be added to the cell
     */
    public static Node create(Ship ship, Coordinate cell, CellState state, double cellSize) {
        Group group = new Group();
        boolean horizontal = ship.getOrientation() == Orientation.HORIZONTAL;
        Color base = ViewPalette.shipColor(ship.getType());
        if (state == CellState.SUNK) {
            base = base.darker().darker();
        }

        double body = cellSize - 8;
        double thickness = cellSize - 16;
        double width = horizontal ? body : thickness;
        double height = horizontal ? thickness : body;
        double x = (cellSize - width) / 2;
        double y = (cellSize - height) / 2;

        Rectangle hull = new Rectangle(x, y, width, height);
        hull.setArcWidth(horizontal ? 9 : 7);
        hull.setArcHeight(horizontal ? 7 : 9);
        hull.setFill(base);
        hull.setStroke(base.darker());
        hull.setStrokeWidth(1.1);
        group.getChildren().add(hull);

        Rectangle shine = new Rectangle(
                horizontal ? x + 3 : x + 3,
                horizontal ? y + 2.5 : y + 3,
                horizontal ? width - 6 : Math.max(2, width / 4),
                horizontal ? Math.max(2, height / 4) : height - 6);
        shine.setArcWidth(3);
        shine.setArcHeight(3);
        shine.setFill(Color.WHITE.deriveColor(0, 1, 1, state == CellState.SUNK ? 0.12 : 0.24));
        group.getChildren().add(shine);

        addPortholes(group, horizontal, x, y, width, height, state);
        addBow(group, ship, cell, horizontal, x, y, width, height, base);
        if (ship.getType() == com.battleship.model.ShipType.FRIGATE) {
            addSail(group, x, y, width, height, state);
        }
        if (state == CellState.HIT) {
            addExplosion(group, cellSize);
        } else if (state == CellState.SUNK) {
            addDestroyedCross(group, x, y, width, height);
        }
        group.setMouseTransparent(true);
        return group;
    }

    private static void addPortholes(Group group, boolean horizontal, double x, double y,
                                     double width, double height, CellState state) {
        double radius = Math.max(1.1, Math.min(width, height) / 10);
        Color porthole = state == CellState.SUNK ? Color.web("#fca5a5") : Color.web("#dff7ff");
        for (int i = -1; i <= 1; i += 2) {
            Circle circle = new Circle(
                    horizontal ? x + width / 2 : x + width / 2 + i * width / 5,
                    horizontal ? y + height / 2 + i * height / 5 : y + height / 2,
                    radius);
            circle.setFill(porthole);
            circle.setOpacity(state == CellState.SUNK ? 0.45 : 0.85);
            group.getChildren().add(circle);
        }
    }

    private static void addBow(Group group, Ship ship, Coordinate cell, boolean horizontal,
                               double x, double y, double width, double height, Color base) {
        int index = ship.getCells().indexOf(cell);
        if (index != 0 || ship.getCells().size() == 1) {
            return;
        }
        Polygon bow = new Polygon();
        if (horizontal) {
            bow.getPoints().addAll(
                    x, y + height / 2,
                    x + 5, y + 2,
                    x + 5, y + height - 2);
        } else {
            bow.getPoints().addAll(
                    x + width / 2, y,
                    x + 2, y + 5,
                    x + width - 2, y + 5);
        }
        bow.setFill(base.brighter().deriveColor(0, 1, 1, 0.55));
        group.getChildren().add(bow);
    }

    private static void addSail(Group group, double x, double y, double width, double height,
                                CellState state) {
        Polygon sail = new Polygon(
                x + width / 2, y + 3,
                x + width - 4, y + height - 3,
                x + 4, y + height - 3);
        sail.setFill(state == CellState.SUNK
                ? Color.web("#7f1d1d")
                : Color.web("#f8fafc").deriveColor(0, 1, 1, 0.9));
        sail.setOpacity(0.75);
        group.getChildren().add(sail);
    }

    /**
     * Creates a standalone explosion marker for a hit cell.
     *
     * <p>The enemy board uses this marker while the damaged ship is still
     * afloat: drawing the hull would reveal its orientation. The complete ship
     * is only rendered when it is sunk.</p>
     *
     * @param cellSize size of the board cell in pixels
     * @return a node ready to be added to the cell
     */
    public static Node createHitMarker(double cellSize) {
        Group group = new Group();
        addExplosion(group, cellSize);
        group.setMouseTransparent(true);
        return group;
    }

    private static void addExplosion(Group group, double cellSize) {
        double center = cellSize / 2;
        Polygon burst = new Polygon();
        int points = 8;
        for (int i = 0; i < points * 2; i++) {
            double angle = Math.PI * i / points;
            double radius = i % 2 == 0 ? 7 : 3;
            burst.getPoints().add(center + Math.cos(angle) * radius);
            burst.getPoints().add(center + Math.sin(angle) * radius);
        }
        burst.setFill(ViewPalette.HIT);
        burst.setStroke(Color.web("#ffedd5"));
        burst.setStrokeWidth(0.8);
        group.getChildren().add(burst);
        Circle core = new Circle(center, center, 2.2, Color.web("#fff7ed"));
        group.getChildren().add(core);
    }

    private static void addDestroyedCross(Group group, double x, double y, double width, double height) {
        Line first = new Line(x + 4, y + 4, x + width - 4, y + height - 4);
        Line second = new Line(x + width - 4, y + 4, x + 4, y + height - 4);
        for (Line line : new Line[]{first, second}) {
            line.setStroke(Color.web("#fee2e2"));
            line.setStrokeWidth(2.1);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
            line.setOpacity(0.9);
            group.getChildren().add(line);
        }
    }
}
