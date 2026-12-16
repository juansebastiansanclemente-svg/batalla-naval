package com.battleship.view;

import com.battleship.model.ShipType;
import javafx.scene.paint.Color;

/**
 * Centralised colour palette used by the JavaFX figures.
 *
 * <p>Keeping colours in one place makes the board, the fleet cards and the
 * legend visually consistent.</p>
 *
 * @author Batalla Naval team
 */
public final class ViewPalette {

    /** Deep ocean colour used for the page background. */
    public static final Color OCEAN_DEEP = Color.web("#061a2b");

    /** Ocean colour used for cards and panels. */
    public static final Color OCEAN = Color.web("#0b2b40");

    /** Colour used for empty water cells. */
    public static final Color WATER = Color.web("#0d4f6c");

    /** Accent colour used for highlights and primary actions. */
    public static final Color ACCENT = Color.web("#2dd4bf");

    /** Colour used for a missed shot. */
    public static final Color MISS = Color.web("#67e8f9");

    /** Colour used for a hit ship cell. */
    public static final Color HIT = Color.web("#fb923c");

    /** Colour used for a destroyed ship. */
    public static final Color SUNK = Color.web("#ef4444");

    /** Colour used for the player's own ships. */
    public static final Color SHIP = Color.web("#94a3b8");

    /** Colour used for golden highlights. */
    public static final Color GOLD = Color.web("#fbbf24");

    private ViewPalette() {
        // Utility class.
    }

    /**
     * Returns the identifying colour of a ship type.
     *
     * @param type ship type
     * @return colour used to draw that ship
     */
    public static Color shipColor(ShipType type) {
        switch (type) {
            case CARRIER:
                return Color.web("#6c8cff");
            case SUBMARINE:
                return Color.web("#2dd4bf");
            case DESTROYER:
                return Color.web("#f4a261");
            case FRIGATE:
                return Color.web("#c084fc");
            default:
                return SHIP;
        }
    }

    /**
     * Returns a CSS class that identifies the ship type.
     *
     * @param type ship type
     * @return CSS class name
     */
    public static String shipStyleClass(ShipType type) {
        switch (type) {
            case CARRIER:
                return "ship-carrier";
            case SUBMARINE:
                return "ship-submarine";
            case DESTROYER:
                return "ship-destroyer";
            case FRIGATE:
                return "ship-frigate";
            default:
                return "ship-default";
        }
    }

    /**
     * Converts a colour to a CSS hexadecimal value.
     *
     * @param color colour to convert
     * @return hexadecimal representation such as {@code #2dd4bf}
     */
    public static String toHex(Color color) {
        return String.format("#%02x%02x%02x",
                Math.round(color.getRed() * 255),
                Math.round(color.getGreen() * 255),
                Math.round(color.getBlue() * 255));
    }
}
