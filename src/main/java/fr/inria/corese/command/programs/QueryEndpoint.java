package fr.inria.corese.command.programs;

import com.github.jsonldjava.shaded.com.google.common.io.Files;

import fr.inria.corese.command.exceptions.CoreseCommandException;
import fr.inria.corese.command.utils.http.HttpRequestMethod;
import fr.inria.corese.command.utils.http.SparqlHttpClient;
import fr.inria.corese.command.utils.loader.sparql.SparqlQueryLoader;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

@Command(
        name = "query-endpoint",
        description = "Execute a SPARQL query on a remote endpoint.",
        mixinStandardHelpOptions = true,
        footer = {
            "",
            "Examples:",
            "  corese query-endpoint -e http://example.org/sparql -q query.rq",
            "  corese query-endpoint -e http://example.org/sparql -q 'SELECT * WHERE { ?s ?p ?o } LIMIT 10' -r application/sparql-results+json"
        })
public class QueryEndpoint extends AbstractCommand {

    @Option(
            names = {"-q", "--query"},
            paramLabel = "<QUERY>",
            description =
                    "Specifies the SPARQL query to execute. This can be provided as a string, URL,"
                            + " or file path.",
            required = false)
    private String queryUrlOrFile;

    @Option(
            names = {"-e", "--endpoint"},
            paramLabel = "<URL>",
            description = "Specifies the SPARQL endpoint URL.",
            required = true)
    private String endpointUrl;

    @Option(
            names = {"-H", "--header"},
            paramLabel = "<HEADER>",
            description = "Adds an HTTP header to the request. Multiple headers can be specified.",
            arity = "1..")
    private List<String> headers;

    @Option(
            names = {"-r", "--accept"},
            paramLabel = "<MIME>",
            description =
                    "Specifies the Accept header value for the HTTP request (default: text/csv).",
            arity = "1..")
    private List<String> accepts;

    @Option(
            names = {"-m", "--request-method"},
            paramLabel = "<METHOD>",
            description =
                    "Specifies the HTTP request method to use. Possible values: @|fg(magenta)"
                            + " ${COMPLETION-CANDIDATES}|@.")
    private HttpRequestMethod requestMethod;

    @Option(
            names = {"-d", "--default-graph"},
            paramLabel = "<URI>",
            description = "Specifies the default graph URI. Multiple URIs can be specified.",
            arity = "1..")
    private List<String> defaultGraph;

    @Option(
            names = {"-n", "--named-graph"},
            paramLabel = "<URI>",
            description = "Specifies the named graph URI. Multiple URIs can be specified.",
            arity = "1..")
    private List<String> namedGraph;

    @Option(
            names = {"--ignore-query-validation"},
            description =
                    "Ignores query validation if set to true. Default value: ${DEFAULT-VALUE}.",
            required = false,
            defaultValue = "false")
    private boolean ignoreQueryValidation;

    private String query;

    private static final String DEFAULT_ACCEPT_HEADER = "text/csv";

    @Override
    public Integer call() {

        super.call();

        try {

            // Set default Accept header if not defined
            if ((this.accepts == null || this.accepts.isEmpty())
                    && !containsAcceptHeader(this.headers)) {
                this.accepts = List.of(QueryEndpoint.DEFAULT_ACCEPT_HEADER);
            } else if (this.accepts == null) {
                // If accept is null but headers are defined in headers, set accept to empty
                // list
                this.accepts = Collections.emptyList();
            }

            // Load query
            SparqlQueryLoader queryLoader = new SparqlQueryLoader(this.spec, this.verbose);
            this.query = queryLoader.load(this.queryUrlOrFile);

            // Execute query
            String res = this.sendRequest();

            // Export result
            this.exportResult(res);

        } catch (IOException e) {
            this.spec.commandLine().getErr().println("Error: " + e.getMessage());
            return AbstractCommand.EXIT_CODE_ERROR;
        } catch (CoreseCommandException e) {
            this.spec.commandLine().getErr().println("Error: " + e.getMessage());
            if (this.verbose && e.getCause() != null) {
                e.printStackTrace(this.spec.commandLine().getErr());
            }
            return AbstractCommand.EXIT_CODE_ERROR;
        }

        return AbstractCommand.EXIT_CODE_SUCCESS;
    }

    /**
     * Check if the headers contain an accept header.
     *
     * @param headers The headers to check.
     * @return True if the headers contain an accept header, false otherwise.
     */
    private boolean containsAcceptHeader(List<String> headers) {
        return headers != null
                && headers.stream()
                        .anyMatch(header -> header.trim().toLowerCase().startsWith("accept:"));
    }

    /**
     * Send the SPARQL query to the endpoint.
     *
     * @return The response from the endpoint.
     * @throws IOException If an I/O error occurs.
     */
    public String sendRequest() throws IOException {

        SparqlHttpClient client = new SparqlHttpClient(this.spec, this.endpointUrl);
        this.parseHeader(client);
        client.setRequestMethod(this.requestMethod);
        client.setVerbose(this.verbose);

        return client.sendRequest(
                this.query, this.defaultGraph, this.namedGraph, this.ignoreQueryValidation);
    }

    /**
     * Parse the header and add them to the client.
     *
     * @param client The client to add the header to.
     */
    private void parseHeader(SparqlHttpClient client) {

        // Add Accept header
        for (String accept : this.accepts) {
            client.addHeader("Accept", accept);
        }

        // Add custom headers
        if (this.headers != null) {
            for (String header : this.headers) {
                String[] headerParts = header.split(":", 2);
                if (headerParts.length == 2) {
                    client.addHeader(headerParts[0], headerParts[1]);
                } else {
                    throw new IllegalArgumentException(
                            "Invalid header format (expected key: value): " + header);
                }
            }
        }
    }

    /**
     * Export the result to a file or to standard output.
     *
     * @param response The response to export.
     */
    private void exportResult(String response) {

        if (this.output != null) {
            // Write result to file
            try {
                Files.write(response.getBytes(StandardCharsets.UTF_8), this.output.toFile());
            } catch (IOException e) {
                throw new UncheckedIOException(
                        "Error while writing result to file: " + e.getMessage(), e);
            }
        } else {
            // Write result to standard output
            this.spec.commandLine().getOut().println(response);
        }
    }
}
