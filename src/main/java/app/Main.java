
package app;

import java.io.IOException;

/**
 * Entry point of the application.
 * Selects and runs a B-tree demonstration scenario.
 */
public class Main {

    // ----------------- Entry Point -----------------

    /**
     * Runs the selected demo, or the communes demo by default.
     *
     * @param args command-line arguments
     * @throws IOException if the dataset cannot be loaded
     */
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            BTreeDemo.runCommunesDemo();
            return;
        }

        switch (args[0].toLowerCase()) {
            case "simple" -> BTreeDemo.runSimpleDemo();
            case "communes" -> BTreeDemo.runCommunesDemo();
            default -> System.out.println("Usage: java app.Main [simple|communes]");
        }
    }
}
