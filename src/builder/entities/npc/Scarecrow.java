package builder.entities.npc;

import builder.GameState;
import builder.entities.npc.enemies.Enemy;
import builder.entities.npc.enemies.EnemyManager;
import builder.entities.npc.enemies.Magpie;
import builder.entities.npc.enemies.Pigeon;
import builder.entities.npc.spawners.SpawnerConstants;
import builder.ui.SpriteGallery;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.timing.RepeatingTimer;

import java.util.ArrayList;

/**
 * The Scarecrow class is an NPC that stops the Magpies and Pigeons from attacking when they
 * are within a certain radius.
 */
public class Scarecrow extends Npc {
    private static final int DEFAULT_SPAWN_INTERVAL = SpawnerConstants.SCARECROW_TIMER_INTERVAL;
    private final RepeatingTimer timer = new RepeatingTimer(DEFAULT_SPAWN_INTERVAL);
    public static final int COIN_COST = 2;
    private static final SpriteGroup art = SpriteGallery.scarecrow;

    /**
     * This is the Scarecrow's constructor
     * @param x - the horizontal coordinate of the scarecrow
     * @param y - the vertical coordinate of the scarecrow
     */
    public Scarecrow(int x, int y) {
        super(x, y);
        this.setSprite(art.getSprite("default"));
        this.setSpeed(0);
    }

    /**
     * Gets the default spawn interval for the Scarecrow
     * @return - the default spawn interval
     */
    public int getDefaultSpawnInterval() {
        return DEFAULT_SPAWN_INTERVAL;
    }

    @Override
    public void tick(EngineState state) {
        timer.tick();
        super.tick(state);
    }

    @Override
    public void interact(EngineState state, GameState game) {
        super.interact(state, game);
        EnemyManager enemies = game.getEnemies();
        final int scareRadius = state.getDimensions().tileSize() * 4;
        final ArrayList<Magpie> magpies = new ArrayList<>();
        final ArrayList<Pigeon> pigeons = new ArrayList<>();
        for (Enemy bird : enemies.getEnemyBirds()) {
            if (bird instanceof Magpie) {
                magpies.add((Magpie) bird);
                for (Magpie magpie : magpies) {
                    if (this.distanceFrom(magpie) < scareRadius) {
                        magpie.setAttacking(false);
                        // trigger the scare animation
                    }
                }
            }
            if (bird instanceof Pigeon) {
                pigeons.add((Pigeon) bird);
                for (Pigeon pigeon : pigeons) {
                    if (this.distanceFrom(pigeon) < scareRadius) {
                        pigeon.setAttacking(false);
                        // trigger the scare animation
                    }
                }
            }
        }
    }
}
