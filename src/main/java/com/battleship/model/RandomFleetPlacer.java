package com.battleship.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Places a complete fleet at random while respecting the board limits and the
 * no-overlap rule.
 *
 * @author Batalla Naval team
 */
public final class RandomFleetPlacer {

    private static final int MAX_ATTEMPTS_PER_SHIP = 5_000;

    private RandomFleetPlacer() {
        // Utility class.
    }

    /**
     * Places a complete fleet on an empty board.
     *
     * @param board  destination board, which must be empty
     * @param random source of randomness
     * @throws IllegalStateException if the board already contains ships
     */
    public static void placeFleet(Board board, Random random) {
        if (!board.getShips().isEmpty()) {
            throw new IllegalStateException("The board already contains ships");
        }
        List<ShipType> fleet = new ArrayList<>(ShipType.fleetComposition());
        for (ShipType type : fleet) {
            boolean placed = false;
            for (int attempt = 0; attempt < MAX_ATTEMPTS_PER_SHIP && !placed; attempt++) {
                Coordinate origin = new Coordinate(random.nextInt(Board.SIZE), random.nextInt(Board.SIZE));
                Orientation orientation = random.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                try {
                    board.placeShip(type, origin, orientation);
                    placed = true;
                } catch (InvalidPlacementException ignored) {
                    // Try another random position.
                }
            }
            if (!placed) {
                throw new IllegalStateException("Could not place the " + type.getDisplayName());
            }
        }
    }
}
