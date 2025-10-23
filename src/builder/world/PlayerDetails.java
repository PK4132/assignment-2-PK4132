package builder.world;

import engine.game.ImmutablePosition;

/**
 * The PlayerDetails interface represents the player's details in the game
 */
public interface PlayerDetails extends ImmutablePosition {
    /**
     * Getter method for the starting food of the player.
     * @return - the starting food of the player
     */
    int getStartingFood();

    /**
     * Getter method for the starting coins of the player.
     * @return - the starting coins of the player
     */
    int getStartingCoins();
}
