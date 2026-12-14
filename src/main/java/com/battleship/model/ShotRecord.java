package com.battleship.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable record of one shot. The history is stored inside the game state and
 * serialized together with the boards.
 *
 * @author Batalla Naval team
 */
public final class ShotRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Turn shooter;
    private final Coordinate target;
    private final ShotOutcome outcome;
    private final long timestamp;

    /**
     * Creates a shot record.
     *
     * @param shooter   side that fired
     * @param target    targeted coordinate
     * @param outcome   result of the shot
     * @param timestamp epoch milliseconds
     */
    public ShotRecord(Turn shooter, Coordinate target, ShotOutcome outcome, long timestamp) {
        this.shooter = Objects.requireNonNull(shooter, "shooter");
        this.target = Objects.requireNonNull(target, "target");
        this.outcome = Objects.requireNonNull(outcome, "outcome");
        this.timestamp = timestamp;
    }

    /**
     * Creates a shot record using the current time.
     *
     * @param shooter side that fired
     * @param target  targeted coordinate
     * @param outcome result of the shot
     */
    public ShotRecord(Turn shooter, Coordinate target, ShotOutcome outcome) {
        this(shooter, target, outcome, System.currentTimeMillis());
    }

    /**
     * @return side that fired
     */
    public Turn getShooter() {
        return shooter;
    }

    /**
     * @return targeted coordinate
     */
    public Coordinate getTarget() {
        return target;
    }

    /**
     * @return result of the shot
     */
    public ShotOutcome getOutcome() {
        return outcome;
    }

    /**
     * @return epoch milliseconds
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * @return clickable time label for the battle log
     */
    public String getTimeLabel() {
        java.time.LocalTime time = Instant.ofEpochMilli(timestamp)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalTime();
        return String.format("%02d:%02d:%02d", time.getHour(), time.getMinute(), time.getSecond());
    }

    @Override
    public String toString() {
        return getTimeLabel() + " · " + shooter.getDisplayName() + " → " + target.toNotation() + ": "
                + outcome.getDisplayName();
    }
}
