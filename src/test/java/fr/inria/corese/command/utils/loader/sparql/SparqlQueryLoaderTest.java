package fr.inria.corese.command.utils.loader.sparql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import picocli.CommandLine;
import picocli.CommandLine.Model.CommandSpec;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

class SparqlQueryLoaderTest {

    @CommandLine.Command(name = "test")
    private static class DummyCommand implements Runnable {
        @Override
        public void run() {
            // no-op
        }
    }

    private static CommandSpec createSpec(StringWriter errWriter) {
        CommandLine cmd = new CommandLine(new DummyCommand());
        cmd.setErr(new PrintWriter(errWriter));
        return cmd.getCommandSpec();
    }

    @Test
    void shouldReturnInlineSparqlQueryDirectly() {
        StringWriter err = new StringWriter();
        SparqlQueryLoader loader = new SparqlQueryLoader(createSpec(err), false);
        String query = "SELECT * WHERE { ?s ?p ?o }";

        assertEquals(query, loader.load(query));
    }

    @Test
    void shouldLoadQueryFromFileWithVerboseLogging(@TempDir Path tempDir) throws IOException {
        Path queryFile = tempDir.resolve("query.rq");
        String query = "ASK WHERE { ?s ?p ?o }";
        Files.writeString(queryFile, query, StandardCharsets.UTF_8);

        StringWriter err = new StringWriter();
        SparqlQueryLoader loader = new SparqlQueryLoader(createSpec(err), true);

        assertEquals(query, loader.load(queryFile.toString()));
        assertTrue(err.toString().contains("Loaded SPARQL query file:"));
    }

    @Test
    void shouldThrowWhenFileDoesNotExist(@TempDir Path tempDir) {
        String missingPath = tempDir.resolve("missing.rq").toString();
        StringWriter err = new StringWriter();
        SparqlQueryLoader loader = new SparqlQueryLoader(createSpec(err), false);

        assertThrows(IllegalArgumentException.class, () -> loader.load(missingPath));
    }

    @Test
    void shouldLoadQueryFromStdinWhenInputIsNullOrEmpty() throws IOException {
        InputStream originalIn = System.in;
        String query = "SELECT ?s WHERE { ?s ?p ?o }";
        try (InputStream testIn = new ByteArrayInputStream(query.getBytes(StandardCharsets.UTF_8))) {
            System.setIn(testIn);
            StringWriter err = new StringWriter();
            SparqlQueryLoader loader = new SparqlQueryLoader(createSpec(err), true);

            assertEquals(query, loader.load(null));
            assertTrue(err.toString().contains("standard input"));
        } finally {
            System.setIn(originalIn);
        }
    }
}
