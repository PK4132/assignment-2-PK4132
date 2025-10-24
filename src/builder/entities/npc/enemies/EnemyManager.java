package builder.entities.npc.enemies;

import builder.GameState;
import builder.Tickable;
import builder.entities.Interactable;
import builder.entities.npc.spawners.Spawner;
import builder.player.Player;
import builder.ui.RenderableGroup;

import engine.EngineState;
import engine.game.HasPosition;
import engine.renderer.Dimensions;
import engine.renderer.Renderable;

import java.util.ArrayList;
import java.util.List;

/**
 * The following class manages all the enemies and enemy spawners. It is able to add spawners and
 * Enemy birds to their existing list of spawners and birds.
 */
public class EnemyManager implements Tickable, Interactable, RenderableGroup {

    private final ArrayList<Spawner> spawners = new ArrayList<>();
    private final ArrayList<Enemy> enemyBirds = new ArrayList<>();
    private int spawnX;
    private int spawnY;

    /**
     * This is the constructor for the enemy manager
     * @param dimensions - the dimensions of the game.
     */
    public EnemyManager(Dimensions dimensions) {}

    /**
     * Getter method for the enemyBirds list.
     * @return a list of enemy birds.
     */
    public ArrayList<Enemy> getEnemyBirds() {
        return enemyBirds;
    }

    /**
     * Setter method for spawnX
     * @param spawnX - the horizontal coordinate of the spawn point.
     */
    public void setSpawnX(int spawnX) {
        this.spawnX = spawnX;
    }

    /**
     * Setter method for spawnY
     * @param spawnY - the vertical coordinate of the spawn point
     */
    public void setSpawnY(int spawnY) {
        this.spawnY = spawnY;
    }

    /**
     * The following function goes through the list of enemy birds and removes them if
     * they are marked for removal.
     */
    public void cleanup() {
        for (int i = this.enemyBirds.size() - 1; i >= 0; i -= 1) {
            if (this.enemyBirds.get(i).isMarkedForRemoval()) {
                this.enemyBirds.remove(i);
            }
        }
    }

    /**
     * The following function adds a new Spawner to the existing list of spawners.
     * @param spawner - the type of spawner to be added.
     */
    public void add(Spawner spawner) {
        this.spawners.add(spawner);
    }

    /**
     * Adds a Magpie that tracks down the player to the existing list of enemy Birds.
     * @param player - the player it is attacking
     * @return a new Magpie.
     */
    public Magpie mkM(Player player) {
        final Magpie magpie = new Magpie(this.spawnX, this.spawnY, player);
        this.enemyBirds.add(magpie);
        return magpie;
    }

    /**
     * Adds a Pigeon that tracks down a certain target
     * @param hasPosition - the position entity of the Pigeon's target
     * @return a new Pigeon.
     */
    public Pigeon mkP(HasPosition hasPosition) {
        final Pigeon pigeon = new Pigeon(this.spawnX, this.spawnY, hasPosition);
        this.enemyBirds.add(pigeon);
        return pigeon;
    }

    /**
     * Adds an Eagle that tracks down the player.
     * @param player - the player it is attacking
     * @return a new Eagle.
     */
    public Eagle mkE(Player player) {
        final Eagle eagle = new Eagle(this.spawnX, this.spawnY, player);
        return eagle;
    }

    @Override
    public void tick(EngineState state, GameState game) {
        this.cleanup();
        for (Spawner spawner : this.spawners) {
            spawner.tick(state, game);
        }
        // Tick each enemy bird
        for (Enemy bird : enemyBirds) {
            if (bird instanceof Magpie temp) {
                temp.tick(state, game);
            }
            if (bird instanceof Eagle temp) {
                temp.tick(state, game);
            }
            if (bird instanceof Pigeon temp) {
                temp.tick(state, game);
            }
        }
    }

    /**
     * Get all {@link Magpie}s positions from the enemy manager.
     *
     * @return all {@link Magpie}s positions from the enemy manager.
     */
    public ArrayList<Magpie> getMagpies() {
        final ArrayList<Magpie> magpies = new ArrayList<Magpie>();
        for (Enemy bird : enemyBirds) {
            if (bird instanceof Magpie temp) {
                magpies.add(temp);
            }
        }
        return magpies;
    }

    /**
     * The following function helps the Enemy Manager interact with the game.
     * @param state The state of the engine, including the mouse, keyboard information and
     *     dimension. Useful for processing keyboard presses or mouse movement.
     * @param game The state of the game, including the player and world. Can be used to query or
     *     update the game state.
     */
    @Override
    public void interact(EngineState state, GameState game) {
        /* @todo cleanup */
    }

    @Override
    public List<Renderable> render() {
        return new ArrayList<>(this.enemyBirds);
    }
}
