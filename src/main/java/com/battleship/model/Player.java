package com.battleship.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Player information that must survive a game save.
 *
 * <p>The human player has a nickname; both players keep a counter with the
 * number of enemy ships they have sunk.</p>
 *
 * @author Batalla Naval team
 */
public final class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nickname;
    private int shipsSunk;

    /**
     * Creates a player.
     *
     * @param nickname display name
     * @throws IllegalArgumentException if the nickname is blank
     */
    public Player(String nickname) {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("El nickname no puede estar vacío");
        }
        this.nickname = nickname.trim();
    }

    /**
     * @return player nickname
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * @return number of enemy ships sunk by this player
     */
    public int getShipsSunk() {
        return shipsSunk;
    }

    /**
     * Increases the sunk-ship counter by one.
     */
    public void incrementShipsSunk() {
        shipsSunk++;
    }

    /**
     * Restores the counter when a saved game is loaded.
     *
     * @param shipsSunk new counter value
     * @throws IllegalArgumentException if the value is negative
     */
    public void setShipsSunk(int shipsSunk) {
        if (shipsSunk < 0) {
            throw new IllegalArgumentException("El contador de barcos hundidos no puede ser negativo");
        }
        this.shipsSunk = shipsSunk;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Player)) {
            return false;
        }
        Player player = (Player) other;
        return shipsSunk == player.shipsSunk && nickname.equals(player.nickname);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nickname, shipsSunk);
    }

    @Override
    public String toString() {
        return nickname + " (" + shipsSunk + " hundidos)";
    }
}
