package com.battleship.model.strategy;

import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import java.util.Random;

/**
 * Strategy used to choose where the machine fires.
 *
 * <p>The interface makes the machine behaviour replaceable without changing
 * the controller, which is an example of the Strategy design pattern.</p>
 *
 * @author Batalla Naval team
 */
public interface ShotStrategy {

    /**
     * Chooses the next target.
     *
     * @param board  board that will receive the shot
     * @param random source of randomness
     * @return target coordinate, or {@code null} when every cell was already shot
     */
    Coordinate chooseTarget(Board board, Random random);
}
