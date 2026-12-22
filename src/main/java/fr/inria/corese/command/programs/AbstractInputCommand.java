package fr.inria.corese.command.programs;

import fr.inria.corese.command.utils.ConvertString;
import fr.inria.corese.command.utils.InputTypeDetector;
import fr.inria.corese.command.utils.exporter.AbstractExporter;
import fr.inria.corese.command.utils.exporter.OutputFormat;

import picocli.CommandLine.Option;

import java.nio.file.Path;

public abstract class AbstractInputCommand extends AbstractCommand {

    @Option(
            names = {"-i", "--input-data"},
            description =
                    "Specifies the path or URL of the input RDF data. Multiple values are allowed.",
            arity = "1...")
    protected String[] inputsRdfData;

    @Option(
            names = {"-R", "--recursive"},
            description =
                    "If set to true and an input is a directory, all files in the directory will be"
                            + " loaded recursively. Default value: ${DEFAULT-VALUE}.",
            defaultValue = "false")
    protected boolean recursive = false;

    @Override
    public Integer call() {
        super.call();

        // Check input values
        this.checkOutputDoesNotOverwrite(this.inputsRdfData);

        return 0;
    }

    /**
     * Check that the output path does not match any of the given input file paths.
     *
     * @param inputs Input paths or URLs to protect against overwriting.
     * @throws IllegalArgumentException if an input path matches the output path.
     */
    protected void checkOutputDoesNotOverwrite(String[] inputs) {
        this.checkOutputDoesNotOverwrite(inputs, null);
    }

    /**
     * Check that the resolved output path (with format extension appended if missing) does not
     * match any of the given input file paths.
     *
     * @param inputs Input paths or URLs to protect against overwriting.
     * @param outputFormat Output format whose extension may be appended to the output path.
     * @throws IllegalArgumentException if an input path matches the resolved output path.
     */
    protected void checkOutputDoesNotOverwrite(String[] inputs, OutputFormat outputFormat) {
        if (inputs == null || this.output == null) {
            return;
        }

        Path resolvedOutput = this.output;
        if (outputFormat != null && !AbstractExporter.hasExtension(resolvedOutput)) {
            resolvedOutput = Path.of(resolvedOutput.toString() + "." + outputFormat.getExtension());
        }
        Path normalizedOutput = resolvedOutput.toAbsolutePath().normalize();

        for (String input : inputs) {
            InputTypeDetector.InputType type = InputTypeDetector.detect(input);
            if (type != InputTypeDetector.InputType.FILE_PATH) {
                continue;
            }

            Path normalizedInput = ConvertString.toPathOrThrow(input).toAbsolutePath().normalize();
            if (normalizedInput.equals(normalizedOutput)) {
                throw new IllegalArgumentException(
                        "Input path cannot be same as output path: " + input);
            }
        }
    }
}
