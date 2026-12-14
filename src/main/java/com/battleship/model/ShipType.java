package com.battleship.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Types of ships used in the game and the size of the fleet.
 *
 * @author Batalla Naval team
 */
public enum ShipType {

    /** One carrier that occupies four cells. */
    CARRIER("Portaaviones", 4, 1),

    /** Two submarines that occupy three cells each. */
    SUBMARINE("Submarino", 3, 2),

    /** Three destroyers that occupy two cells each. */
    DESTROYER("Destructor", 2, 3),

    /** Four frigates that occupy one cell each. */
    FRIGATE("Fragata", 1, 4);

    private final String displayName;
    private final int size;
    private final int quantity;

    ShipType(String displayName, int size, int quantity) {
        this.displayName = displayName;
        this.size = size;
        this.quantity = quantity;
    }

    /**
     * @return label suitable for the user interface
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * @return number of cells occupied by one ship of this type
     */
    public int getSize() {
        return size;
    }

    /**
     * @return number of ships of this type in a complete fleet
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Builds the list of all ship types required by a complete fleet,
     * repeating each type according to its quantity.
     *
     * @return immutable fleet composition
     */
    public static List<ShipType> fleetComposition() {
        List<ShipType> fleet = new ArrayList<>();
        for (ShipType type : values()) {
            for (int i = 0; i < type.quantity; i++) {
                fleet.add(type);
            }
        }
        return Collections.unmodifiableList(fleet);
    }

    /**
     * @return total number of ships in a complete fleet
     */
    public static int totalShips() {
        int total = 0;
        for (ShipType type : values()) {
            total += type.quantity;
        }
        return total;
    }

    /**
     * @return total number of occupied cells in a complete fleet
     */
    public static int totalOccupiedCells() {
        int total = 0;
        for (ShipType type : values()) {
            total += type.size * type.quantity;
        }
        return total;
    }
}
