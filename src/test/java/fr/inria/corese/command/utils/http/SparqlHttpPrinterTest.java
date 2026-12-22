package fr.inria.corese.command.utils.http;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;

import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.Test;

import picocli.CommandLine;
import picocli.CommandLine.Model.CommandSpec;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

class SparqlHttpPrinterTest {

    @CommandLine.Command(name = "test")
    private static class DummyCommand implements Runnable {
        @Override
        public void run() {
            // no-op
        }
    }

    private static SparqlHttpPrinter createPrinter(StringWriter errWriter) {
        CommandLine cmd = new CommandLine(new DummyCommand());
        cmd.setErr(new PrintWriter(errWriter));
        CommandSpec spec = cmd.getCommandSpec();
        return new SparqlHttpPrinter(spec);
    }

    @Test
    void shouldPrintRequestDetailsAndRedactSensitiveHeaders() {
        StringWriter err = new StringWriter();
        SparqlHttpPrinter printer = createPrinter(err);
        WebTarget target =
                ClientBuilder.newClient()
                        .target("http://example.org/sparql")
                        .queryParam("default-graph-uri", "http://example.org/graph");

        List<Pair<String, String>> headers =
                List.of(
                        Pair.of("Accept", "application/sparql-results+json"),
                        Pair.of("Authorization", "Bearer secret-token"),
                        Pair.of("Proxy-Authorization", "Basic secret"),
                        Pair.of("Cookie", "session=abc123"));

        printer.printRequest(
                target,
                "SELECT * WHERE { ?s ?p ?o }\n\n",
                "application/sparql-query",
                headers,
                HttpRequestMethod.POST_DIRECT);

        String output = err.toString();
        assertTrue(output.contains("http://example.org/sparql"));
        assertTrue(output.contains("POST_DIRECT"));
        assertTrue(output.contains("application/sparql-results+json"));
        assertTrue(output.contains("application/sparql-query"));
        assertTrue(output.contains("[REDACTED]"));
        assertFalse(output.contains("secret-token"));
        assertFalse(output.contains("Basic secret"));
        assertFalse(output.contains("session=abc123"));
    }

    @Test
    void shouldPrintMinimalRequestWhenOptionalFieldsAreNull() {
        StringWriter err = new StringWriter();
        SparqlHttpPrinter printer = createPrinter(err);

        printer.printRequest(null, null, null, null, null);

        String output = err.toString();
        assertTrue(output.contains("REQUEST DETAILS"));
    }

    @Test
    void shouldPrintResponseDetailsAndRedactSetCookieHeader() {
        StringWriter err = new StringWriter();
        SparqlHttpPrinter printer = createPrinter(err);

        Response response = mock(Response.class);
        when(response.getStatus()).thenReturn(200);
        when(response.getStatusInfo()).thenReturn(Response.Status.OK);

        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.putSingle("Content-Type", "text/csv");
        headers.putSingle("Set-Cookie", "sid=supersecret; HttpOnly");
        when(response.getHeaders()).thenReturn(headers);

        printer.printResponse(response);

        String output = err.toString();
        assertTrue(output.contains("200"));
        assertTrue(output.contains("OK"));
        assertTrue(output.contains("text/csv"));
        assertTrue(output.contains("[REDACTED]"));
        assertFalse(output.contains("supersecret"));
    }
}
