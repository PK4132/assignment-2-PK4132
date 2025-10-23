package builder.entities.npc.spawners;

import builder.entities.npc.enemies.EnemyManager;
import builder.world.OverlayBuilder;
import builder.world.SpawnerDetails;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class SpawnerFactory {

    private final Map<String, Function<SpawnerDetails, Spawner>> spawnerCreators;

    public SpawnerFactory() {
        spawnerCreators = new HashMap<>();
        spawnerCreators.put("magpiespawner", this::createMagpieSpawner);
        spawnerCreators.put("eaglespawner", this::createEagleSpawner);
        spawnerCreators.put("pigeonspawner", this::createPigeonSpawner);
    }

    private Spawner createMagpieSpawner(SpawnerDetails details) {
        return new MagpieSpawner(details.getX(), details.getY(), details.getDuration());
    }

    private Spawner createEagleSpawner(SpawnerDetails details) {
        return new EagleSpawner(details.getX(), details.getY(), details.getDuration());
    }

    private Spawner createPigeonSpawner(SpawnerDetails details) {
        return new PigeonSpawner(details.getX(), details.getY(), details.getDuration());
    }

    public Spawner createSpawner(String type, SpawnerDetails details) {
        Function<SpawnerDetails, Spawner> creator = spawnerCreators.get(type.toLowerCase());
        if (creator == null) {
            throw new IllegalArgumentException("Unknown spawner type: " + type);
        }
        return creator.apply(details);
    }

    public void loadSpawners(String detailsContent, EnemyManager enemyManager)
            throws IOException {
        for (String spawnerType : spawnerCreators.keySet()) {
            List<SpawnerDetails> spawnPoints =
                    OverlayBuilder.getEnemySpawnDetailsFromString(spawnerType, detailsContent);

            for (SpawnerDetails details : spawnPoints) {
                enemyManager.add(createSpawner(spawnerType, details));
            }
        }
    }
}