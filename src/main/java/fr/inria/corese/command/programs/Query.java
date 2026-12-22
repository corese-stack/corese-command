package fr.inria.corese.command.programs;

import fr.inria.corese.command.exceptions.CoreseCommandException;
import fr.inria.corese.command.exceptions.SparqlExecutionException;
import fr.inria.corese.command.utils.exporter.OutputFormat;
import fr.inria.corese.command.utils.exporter.sparql.SparqlOutputFormatCandidates;
import fr.inria.corese.command.utils.exporter.sparql.SparqlOutputFormatConverter;
import fr.inria.corese.command.utils.exporter.sparql.SparqlResultExporter;
import fr.inria.corese.command.utils.loader.rdf.RdfLoader;
import fr.inria.corese.command.utils.loader.rdf.RdfInputFormat;
import fr.inria.corese.command.utils.loader.rdf.RdfInputFormatCandidates;
import fr.inria.corese.command.utils.loader.rdf.RdfInputFormatConverter;
import fr.inria.corese.command.utils.loader.sparql.SparqlQueryLoader;
import fr.inria.corese.command.utils.wrapper.CoreseRdfGraph;
import fr.inria.corese.command.utils.wrapper.CoreseSparqlQuery;
import fr.inria.corese.command.utils.wrapper.CoreseSparqlResult;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "query",
        description = "Run a SPARQL query.",
        mixinStandardHelpOptions = true,
        footer = {
            "",
            "Examples:",
            "  corese query -i data.ttl -q 'SELECT * WHERE { ?s ?p ?o } LIMIT 10'",
            "  corese query -i data.ttl -q query.rq -r json -o result.srj"
        })
public class Query extends AbstractInputCommand {

    @Option(
            names = {"-f", "--input-format"},
            paramLabel = "<FORMAT>",
            description =
                    "Specifies the RDF serialization format of the input file. Possible values:"
                            + " @|fg(magenta) ${COMPLETION-CANDIDATES}|@.",
            converter = RdfInputFormatConverter.class,
            completionCandidates = RdfInputFormatCandidates.class)
    private RdfInputFormat inputFormat = null;

    @Option(
            names = {"-r", "--output-format"},
            paramLabel = "<FORMAT>",
            description =
                    "Specifies the format of the result file (defaults to markdown for SELECT/ASK,"
                            + " turtle for graph queries). Possible values: @|fg(magenta)"
                            + " ${COMPLETION-CANDIDATES}|@.",
            converter = SparqlOutputFormatConverter.class,
            completionCandidates = SparqlOutputFormatCandidates.class)
    private OutputFormat resultFormat = null;

    @Option(
            names = {"-q", "--query"},
            paramLabel = "<QUERY>",
            description =
                    "Specifies the SPARQL query string or the path/URL to a .rq file containing the"
                            + " query.",
            required = true)
    private String queryUrlOrFile;

    @Override
    public Integer call() {

        super.call();

        this.checkOutputDoesNotOverwrite(this.inputsRdfData, this.resultFormat);

        try {
            // Create data graph
            CoreseRdfGraph graph = new CoreseRdfGraph();

            // Load the data file(s)
            RdfLoader loader = new RdfLoader(this.spec, this.verbose, graph);
            loader.load(this.inputsRdfData, this.inputFormat, this.recursive);

            // Load the query
            SparqlQueryLoader queryLoader = new SparqlQueryLoader(this.spec, this.verbose);
            String query = queryLoader.load(this.queryUrlOrFile);

            // Execute the query
            CoreseSparqlResult mappings = this.execute(graph, query);

            // Check overwrite protection with the effective output format (handles implicit format)
            OutputFormat effectiveFormat =
                    this.resultFormat != null
                            ? this.resultFormat
                            : (mappings.isUpdate() || mappings.isConstruct() || mappings.isDescribe()
                                    ? OutputFormat.TURTLE
                                    : OutputFormat.MARKDOWN);
            this.checkOutputDoesNotOverwrite(this.inputsRdfData, effectiveFormat);

            // Export the result
            SparqlResultExporter exporter =
                    new SparqlResultExporter(this.spec, this.verbose, this.output);
            exporter.export(mappings, graph, this.resultFormat);

            return AbstractCommand.EXIT_CODE_SUCCESS;
        } catch (CoreseCommandException e) {
            this.spec.commandLine().getErr().println("Error: " + e.getMessage());
            if (this.verbose && e.getCause() != null) {
                e.printStackTrace(this.spec.commandLine().getErr());
            }
            return AbstractCommand.EXIT_CODE_ERROR;
        }
    }

    /**
     * Execute SPARQL query on the given graph.
     * 
     * @param graph The RDF graph
     * @param query The SPARQL query string
     * @return The SPARQL result
     * @throws SparqlExecutionException if an error occurs during query execution
     */
    private CoreseSparqlResult execute(CoreseRdfGraph graph, String query) {

        if (this.verbose) {
            this.spec.commandLine().getErr().println("Query: " + query);
            this.spec.commandLine().getErr().println("Executing query...");
        }

        try {
            long startNs = System.nanoTime();
            CoreseSparqlQuery sparqlQuery = new CoreseSparqlQuery(query);
            CoreseSparqlResult result = sparqlQuery.execute(graph);
            if (this.verbose) {
                long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
                this.spec
                        .commandLine()
                        .getErr()
                        .println("Query completed in " + elapsedMs + " ms");
            }
            return result;
        } catch (Exception e) {
            throw new SparqlExecutionException(
                    "Error when executing SPARQL query : " + e.getMessage(), e);
        }
    }
}
