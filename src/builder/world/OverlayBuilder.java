package builder.world;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Extracts a list of information that changes the default beginning game state regarding starting
 * resources, placement of the player, cabbages, spawner locations and times etc
 */
public class OverlayBuilder {

    /**
     * Search the given string for a line equivalent to the given label surrounded by a pair of ':'
     * then collect all lines of text between that label and the next line that reads as 'end;'
     *
     * @param label label we are searching for
     * @param contents file contents we are searching through
     * @return a {@code ArrayList<String>} of lines within the searched for section.
     * @throws IOException if the section is not found
     */
    public static List<String> getSection(String label, String contents) throws IOException {
        final String[] lines = contents.split("\n");
        boolean collectingLines = false;
        final List<String> section = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            if (collectingLines && lines[i].toLowerCase().trim().equals("end;")) {
                return section;
            }
            if (collectingLines) {
                section.add(lines[i].toLowerCase().trim());
            }
            if (lines[i].toLowerCase().trim().equals(":" + label.toLowerCase().trim() + ":")) {
                collectingLines = true;
            }
        }
        throw new IOException("Section not Found!");
    }

    private static int extractIntFromChunk(String[] chunk, int index) {
        String[] parts = chunk[index].split(":");
        return Integer.parseInt(parts[1]);
    }

    /**
     * This gets the spawner details from the given string.
     * @param line - the line containing the details of the spawner
     * @return a SpawnerDetails representing the spawner found in the line
     */
    public static SpawnerDetails extractSpawnDetailsFromLine(String line) {
        String[] chunks = line.split(" ");
        assert chunks.length == 3; // should always be 3 chunks in a correctly shaped line.
        final int x = extractIntFromChunk(chunks, 0);
        final int y = extractIntFromChunk(chunks, 1);
        final int duration = extractIntFromChunk(chunks, 2);
        return new SpawnerDetails() {
            @Override
            public int getX() {
                return x;
            }

            @Override
            public int getY() {
                return y;
            }

            @Override
            public void setX(int x) {}

            @Override
            public void setY(int y) {}

            @Override
            public int getDuration() {
                return duration;
            }

            @Override
            public String toString() {
                return "OverlayBuilder["
                        + "x:"
                        + x
                        + ","
                        + "y:"
                        + y
                        + ",duration:"
                        + duration
                        + "]";
            }
        };
    }

    /**
     * This gets the spawner details from the given string.
     * @param spawner - the spawner type (e.g. "magpiespawner")
     * @param detailsContent - the details of the spawner
     * @return a List of SpawnerDetails representing the spawners found in the detailsContent
     * @throws IOException if either the spawner or detailsContent are invalid.
     */
    public static List<SpawnerDetails> getEnemySpawnDetailsFromString(String spawner,
                                                                      String detailsContent)
            throws IOException {
        List<String> section = OverlayBuilder.getSection(spawner, detailsContent);
        final List<SpawnerDetails> list = new ArrayList<>();
        for (String entry : section) {
            list.add(extractSpawnDetailsFromLine(entry));
        }
        return list;
    }

    /**
     * This function extracts the player details from a given line
     * @param line the line to extract the player details from
     * @return a new PlayerDetails with the details from the line.
     */
    public static PlayerDetails extractPlayerDetailsFromLine(String line) {
        String[] chunks = line.split(" ");
        assert chunks.length == 4; // should always be 3 chunks in a correctly shaped line.

        //Call upon the private helper method
        final int x = extractIntFromChunk(chunks, 0);
        final int y = extractIntFromChunk(chunks, 1);
        final int coins = extractIntFromChunk(chunks, 2);
        final int food = extractIntFromChunk(chunks, 3);

        //Anonymous class implementation of PlayerDetails is used
        return new PlayerDetails() {
            @Override
            public int getStartingFood() {
                return food;
            }

            @Override
            public int getStartingCoins() {
                return coins;
            }

            @Override
            public int getX() {
                return x;
            }

            @Override
            public int getY() {
                return y;
            }

            @Override
            public String toString() {
                return "OverlayBuilder["
                        + "x:"
                        + x
                        + ","
                        + "y:"
                        + y
                        + ",coins:"
                        + coins
                        + ",food:"
                        + food
                        + "]";
            }
        };
    }

    /**
     * THis function calls upon the extractPlayerDetailsFromLine function to get the player details
     * from the given detailsContent string.
     * @param detailsContent - the string of player details
     * @return - a new PlayerDetails with the details from the detailsContent
     * @throws IOException - if the detailsContent is invalid.
     */
    public static PlayerDetails getPlayerDetailsFromFile(String detailsContent) throws IOException {
        List<String> section = OverlayBuilder.getSection("chickenFarmer", detailsContent);
        assert section.size()
                == 1; // right now we only expect there to ever be one chicken farmer entry
        String entry = section.getFirst();
        return OverlayBuilder.extractPlayerDetailsFromLine(entry);
    }

    /**
     * This function calls upon the getCabbageSpawnDetailsFromLine function to get the cabbage
     * from the given detailsContent string.
     * @param detailsContent - the string containing the cabbage details
     * @return a new list of CabbageDetails representing the cabbage spawn details found
     * @throws IOException - if the detailsContent is invalid.
     */
    public static List<CabbageDetails> getCabbageSpawnDetailsFromString(String detailsContent)
            throws IOException {
        final List<String> section = OverlayBuilder.getSection("cabbages", detailsContent);
        final List<CabbageDetails> list = new ArrayList<>();
        for (String entry : section) {
            list.add(extractCabbageDetailsFromLine(entry));
        }
        return list;
    }

    /**
     * This function extracts the cabbage details from a given line
     * @param line - the line which contains the cabbage details
     * @return - the CabbageDetails representing the cabbage found in the line.
     */
    private static CabbageDetails extractCabbageDetailsFromLine(String line) {
        final String[] chunks = line.split(" ");
        final int x = extractIntFromChunk(chunks, 0);
        final int y = extractIntFromChunk(chunks, 1);
        return new CabbageDetails() {
            @Override
            public int getX() {
                return x;
            }

            @Override
            public int getY() {
                return y;
            }

            @Override
            public String toString() {
                return "OverlayBuilder[" + "x:" + x + "," + "y:" + y + "]";
            }
        };
    }
}
