package com.battleship.model.strategy;

import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Machine strategy that selects a random cell that has not been shot yet.
 *
 * @author Batalla Naval team
 */
public final class RandomShotStrategy implements ShotStrategy {

    @Override
    public Coordinate chooseTarget(Board board, Random random) {
        List<Coordinate> candidates = new ArrayList<>();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int column = 0; column < Board.SIZE; column++) {
                if (!board.getCellState(row, column).isShot()) {
                    candidates.add(new Coordinate(row, column));
                }
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(random.nextInt(candidates.size()));
    }
}
