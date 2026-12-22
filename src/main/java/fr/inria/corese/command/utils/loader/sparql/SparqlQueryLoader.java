package fr.inria.corese.command.utils.loader.sparql;

import fr.inria.corese.command.utils.ConvertString;
import fr.inria.corese.command.utils.InputTypeDetector;

import picocli.CommandLine.Model.CommandSpec;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Utility class to load SPARQL queries. */
public class SparqlQueryLoader {

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 30_000;

    // Command specification
    private CommandSpec spec;
    private boolean verbose;

    // ===== Constructor ===== //

    /**
     * Constructor.
     *
     * @param spec Command specification.
     * @param verbose If true, print information about the loaded files.
     */
    public SparqlQueryLoader(CommandSpec spec, boolean verbose) {
        this.spec = spec;
        this.verbose = verbose;
    }

    // ===== Public methods ===== //

    /**
     * Load a SPARQL query from a path, URL, or standard input.
     *
     * <p>Load from standard input if no input is provided. Load from URL or file if input is a
     * valid URL or file path.
     *
     * @param input Path, URL, or SPARQL query to load.
     * @return The loaded query.
     */
    public String load(String input) {

        // If no input is provided, load from standard input
        if (input == null || input.isEmpty()) {
            return this.loadFromStdin();
        }

        InputTypeDetector.InputType type = InputTypeDetector.detect(input);

        switch (type) {
            case SPARQL:
                return input;

            case URL:
                return this.loadFromUrl(ConvertString.toUrlOrThrow(input));

            case FILE_PATH:
                return this.loadFromFile(ConvertString.toPathOrThrow(input));

            default:
                throw new IllegalArgumentException("Unrecognized input format: " + input);
        }
    }

    // ===== Private methods ===== //

    /**
     * Load a SPARQL query from standard input.
     *
     * @return The loaded query.
     */
    private String loadFromStdin() {
        String query = this.loadFromInputStream(System.in);

        if (this.verbose) {
            this.spec.commandLine().getErr().println("Loaded SPARQL query from standard input");
        }

        return query;
    }

    /**
     * Load a SPARQL query from a path.
     *
     * @param path Path of the file to load.
     * @return The loaded query.
     */
    private String loadFromFile(Path path) {
        String query;
        try (InputStream inputStream = Files.newInputStream(path)) {
            query = this.loadFromInputStream(inputStream);
        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Failed to open SPARQL query file: " + path.toString(), e);
        }

        if (this.verbose) {
            this.spec
                    .commandLine()
                    .getErr()
                    .println("Loaded SPARQL query file: " + path.toString());
        }

        return query;
    }

    /**
     * Load a SPARQL query from a URL.
     *
     * @param url URL of the file to load.
     * @return The loaded query.
     */
    private String loadFromUrl(URL url) {
        String query;
        try {
            URLConnection connection = url.openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            try (InputStream inputStream = connection.getInputStream()) {
                query = this.loadFromInputStream(inputStream);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Failed to open SPARQL query file: " + url.toString(), e);
        }

        if (this.verbose) {
            this.spec.commandLine().getErr().println("Loaded SPARQL query file: " + url.toString());
        }

        return query;
    }

    /**
     * Load a SPARQL query from standard input.
     *
     * @param inputStream Input stream of the file to load.
     * @return The loaded query.
     */
    private String loadFromInputStream(InputStream inputStream) {
        try {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to read SPARQL query from input stream", e);
        }
    }
}
