package com.battleship.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Creational factory responsible for instantiating {@link Ship} objects and
 * building the standard fleet composition defined by the game rules.
 *
 * <p>Applying the Factory Method pattern decouples ship instantiation from
 * {@link Board} and fleet placement helpers.</p>
 *
 * @author Batalla Naval team
 */
public final class ShipFactory {

    private ShipFactory() {
        // Utility factory class.
    }

    /**
     * Creates a single ship of the requested type, origin, and orientation.
     *
     * @param type        ship type
     * @param origin      starting coordinate of the ship
     * @param orientation horizontal or vertical orientation
     * @return a validated {@link Ship} instance
     * @throws InvalidPlacementException if the ship extends outside the board boundaries
     */
    public static Ship createShip(ShipType type, Coordinate origin, Orientation orientation) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(orientation, "orientation");
        return new Ship(type, origin, orientation);
    }

    /**
     * Builds the ordered list of ship types for a standard 10-ship fleet:
     * 1 carrier (4), 2 submarines (3), 3 destroyers (2), and 4 frigates (1).
     *
     * @return mutable list containing the 10 standard {@link ShipType} entries
     */
    public static List<ShipType> createStandardFleetTypes() {
        return new ArrayList<>(ShipType.fleetComposition());
    }
}
