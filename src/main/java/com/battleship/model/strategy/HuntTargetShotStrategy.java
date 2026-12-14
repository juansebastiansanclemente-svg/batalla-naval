package com.battleship.model.strategy;

import com.battleship.model.Board;
import com.battleship.model.CellState;
import com.battleship.model.Coordinate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Hunt-and-target machine strategy that prioritizes orthogonal neighbors of
 * damaged, unsunk ships before falling back to random unshot cells.
 *
 * <p>Implements {@link ShotStrategy} to provide a smarter alternative to
 * {@link RandomShotStrategy} without modifying controller or board logic.</p>
 *
 * @author Batalla Naval team
 */
public final class HuntTargetShotStrategy implements ShotStrategy {

    private static final int[][] ORTHOGONAL_OFFSETS = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
    };

    @Override
    public Coordinate chooseTarget(Board board, Random random) {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(random, "random");

        Set<Coordinate> priorityTargets = new LinkedHashSet<>();
        List<Coordinate> fallbackTargets = new ArrayList<>();

        for (int row = 0; row < Board.SIZE; row++) {
            for (int column = 0; column < Board.SIZE; column++) {
                CellState state = board.getCellState(row, column);
                if (!state.isShot()) {
                    fallbackTargets.add(new Coordinate(row, column));
                } else if (state == CellState.HIT) {
                    collectAdjacentUnshot(board, row, column, priorityTargets);
                }
            }
        }

        if (!priorityTargets.isEmpty()) {
            List<Coordinate> targets = new ArrayList<>(priorityTargets);
            return targets.get(random.nextInt(targets.size()));
        }

        if (fallbackTargets.isEmpty()) {
            return null;
        }
        return fallbackTargets.get(random.nextInt(fallbackTargets.size()));
    }

    private void collectAdjacentUnshot(
            Board board, int row, int column, Set<Coordinate> priorityTargets) {
        for (int[] offset : ORTHOGONAL_OFFSETS) {
            int nextRow = row + offset[0];
            int nextColumn = column + offset[1];
            if (nextRow >= 0 && nextRow < Board.SIZE && nextColumn >= 0 && nextColumn < Board.SIZE) {
                if (!board.getCellState(nextRow, nextColumn).isShot()) {
                    priorityTargets.add(new Coordinate(nextRow, nextColumn));
                }
            }
        }
    }
}
