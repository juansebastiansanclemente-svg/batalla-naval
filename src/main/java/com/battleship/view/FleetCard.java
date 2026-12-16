package com.battleship.view;

import com.battleship.model.ShipType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.DataFormat;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/**
 * Selectable and draggable card that represents a ship type in the placement screen.
 *
 * <p>The card exposes the {@link #SHIP_TYPE_FORMAT} data format so the board
 * can identify the dragged ship during drag and drop.</p>
 *
 * @author Batalla Naval team
 */
public final class FleetCard extends HBox {

    /** Clipboard format used to carry the dragged {@link ShipType}. */
    public static final DataFormat SHIP_TYPE_FORMAT = new DataFormat("com.battleship.ship-type");

    private final ShipType type;
    private final Label countLabel = new Label();

    /**
     * Creates a fleet card.
     *
     * @param type ship type represented by the card
     */
    public FleetCard(ShipType type) {
        this.type = type;
        getStyleClass().add("fleet-card");
        setSpacing(12);
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(10, 12, 10, 12));
        setCursor(Cursor.OPEN_HAND);
        Tooltip.install(this, new Tooltip(
                "Arrastra el barco al tablero o haz clic para seleccionarlo."));

        StackPane icon = createIcon(type);
        Label name = new Label(type.getDisplayName());
        name.getStyleClass().add("fleet-name");
        Label size = new Label(type.getSize() == 1 ? "1 casilla" : type.getSize() + " casillas");
        size.getStyleClass().add("fleet-size");
        VBox text = new VBox(2, name, size);
        HBox.setHgrow(text, Priority.ALWAYS);
        countLabel.getStyleClass().add("fleet-count");
        getChildren().addAll(icon, text, countLabel);
    }

    private StackPane createIcon(ShipType type) {
        StackPane box = new StackPane();
        box.getStyleClass().add("fleet-icon");
        box.setPrefSize(42, 30);
        box.setMinSize(42, 30);
        box.setMaxSize(42, 30);
        Color color = ViewPalette.shipColor(type);
        Rectangle hull = new Rectangle(type.getSize() == 1 ? 20 : 30, 10, color);
        hull.setArcWidth(5);
        hull.setArcHeight(5);
        Circle porthole = new Circle(2.2, Color.WHITE);
        porthole.setOpacity(0.8);
        box.getChildren().addAll(hull, porthole);
        return box;
    }

    /**
     * @return ship type represented by this card
     */
    public ShipType getType() {
        return type;
    }

    /**
     * Updates the card counters and selection style.
     *
     * @param remaining number of ships of this type still to be placed
     * @param total     total number of ships of this type
     * @param selected  whether this card is the active selection
     */
    public void update(int remaining, int total, boolean selected) {
        countLabel.setText((total - remaining) + "/" + total);
        getStyleClass().removeAll("fleet-card-selected", "fleet-card-complete");
        if (selected) {
            getStyleClass().add("fleet-card-selected");
        }
        if (remaining == 0) {
            getStyleClass().add("fleet-card-complete");
        }
    }
}
