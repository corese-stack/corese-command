package fr.inria.corese.command.programs;

import fr.inria.corese.command.exceptions.CoreseCommandException;
import fr.inria.corese.command.exceptions.ValidationException;
import fr.inria.corese.command.utils.exporter.OutputFormat;
import fr.inria.corese.command.utils.exporter.rdf.RdfExporter;
import fr.inria.corese.command.utils.exporter.rdf.RdfOutputFormatCandidates;
import fr.inria.corese.command.utils.exporter.rdf.RdfOutputFormatConverter;
import fr.inria.corese.command.utils.loader.rdf.RdfLoader;
import fr.inria.corese.command.utils.loader.rdf.RdfInputFormat;
import fr.inria.corese.command.utils.loader.rdf.RdfInputFormatCandidates;
import fr.inria.corese.command.utils.loader.rdf.RdfInputFormatConverter;
import fr.inria.corese.command.utils.wrapper.CoreseRdfGraph;
import fr.inria.corese.command.utils.wrapper.CoreseShaclValidator;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "validate",
        description = "Run SHACL validation on an RDF dataset.",
        mixinStandardHelpOptions = true,
        footer = {
            "",
            "Examples:",
            "  corese validate -i data.ttl -s shapes.ttl",
            "  corese validate -i data.ttl -s shapes.ttl -r jsonld -o report.jsonld"
        })
public class Validate extends AbstractInputCommand {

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
            names = {"-a", "--shapes-format"},
            paramLabel = "<FORMAT>",
            description =
                    "Specifies the serialization format of the SHACL shapes. Possible values:"
                            + " @|fg(magenta) ${COMPLETION-CANDIDATES}|@.",
            converter = RdfInputFormatConverter.class,
            completionCandidates = RdfInputFormatCandidates.class)
    private RdfInputFormat shapesFormat = null;

    @Option(
            names = {"-s", "--shapes"},
            paramLabel = "<FILE_OR_URL>",
            description = "Specifies the path or URL of the file containing the SHACL shapes.",
            arity = "1...",
            required = true)
    private String[] shaclShapes;

    @Option(
            names = {"-r", "--output-format"},
            paramLabel = "<FORMAT>",
            description =
                    "Specifies the serialization format of the validation report. Possible values:"
                            + " @|fg(magenta) ${COMPLETION-CANDIDATES}|@. Default value:"
                            + " ${DEFAULT-VALUE}.",
            defaultValue = "TURTLE",
            converter = RdfOutputFormatConverter.class,
            completionCandidates = RdfOutputFormatCandidates.class)
    private OutputFormat outputFormat = null;

    @Override
    public Integer call() {

        super.call();

        this.checkOutputDoesNotOverwrite(this.inputsRdfData, this.outputFormat);
        this.checkOutputDoesNotOverwrite(this.shaclShapes, this.outputFormat);

        try {
            // Create data graph
            CoreseRdfGraph dataGraph = new CoreseRdfGraph();

            // Load data file(s)
            RdfLoader dataLoader = new RdfLoader(this.spec, this.verbose, dataGraph);
            dataLoader.load(this.inputsRdfData, this.inputFormat, this.recursive);

            // Load shapes file(s)
            CoreseRdfGraph shapesGraph = new CoreseRdfGraph();
            RdfLoader shapesLoader = new RdfLoader(this.spec, this.verbose, shapesGraph);
            shapesLoader.load(this.shaclShapes, this.shapesFormat, false);

            // Check if shapes graph contains SHACL shapes
            if (!CoreseShaclValidator.containsShaclShapes(shapesGraph)) {
                throw new ValidationException("No SHACL shapes found in the input file(s).");
            }

            // Evaluation of SHACL shapes
            CoreseRdfGraph reportGraph = this.evaluateSHACLShapes(dataGraph, shapesGraph);

            // Export the report graph
            RdfExporter rdfExporter = new RdfExporter(this.spec, this.verbose, this.output);
            rdfExporter.export(reportGraph, this.outputFormat);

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
     * Evaluate SHACL shapes.
     *
     * @param dataGraph The data graph.
     * @param shapesGraph The shapes graph.
     * @return The report graph.
     * @throws ValidationException If an error occurs while evaluating SHACL shapes.
     */
    private CoreseRdfGraph evaluateSHACLShapes(CoreseRdfGraph dataGraph, CoreseRdfGraph shapesGraph) {

        if (this.verbose) {
            this.spec.commandLine().getErr().println("Evaluating SHACL shapes...");
        }

        CoreseShaclValidator shacl = new CoreseShaclValidator(dataGraph);
        try {
            long startNs = System.nanoTime();
            CoreseRdfGraph report = shacl.eval(shapesGraph);
            if (this.verbose) {
                long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
                this.spec
                        .commandLine()
                        .getErr()
                        .println("SHACL validation completed in " + elapsedMs + " ms");
            }
            return report;
        } catch (Exception e) {
            throw new ValidationException(
                    "Error while evaluating SHACL shapes: " + e.getMessage(), e);
        }
    }
}
