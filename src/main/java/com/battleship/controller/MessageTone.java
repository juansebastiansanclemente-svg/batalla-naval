package com.battleship.controller;

/**
 * Visual tone of a controller message.
 *
 * @author Batalla Naval team
 */
public enum MessageTone {

    /** Neutral information. */
    INFO,

    /** Positive feedback such as a hit. */
    SUCCESS,

    /** Warning such as an invalid action. */
    WARNING,

    /** Negative feedback such as a miss or a lost ship. */
    DANGER
}
