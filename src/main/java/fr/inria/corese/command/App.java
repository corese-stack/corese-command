package fr.inria.corese.command;

import fr.inria.corese.command.programs.Canonicalize;
import fr.inria.corese.command.programs.Convert;
import fr.inria.corese.command.programs.Query;
import fr.inria.corese.command.programs.QueryEndpoint;
import fr.inria.corese.command.programs.Validate;
import fr.inria.corese.command.utils.wrapper.CoreseVersionProvider;

import picocli.AutoComplete.GenerateCompletion;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Help.Ansi.Style;
import picocli.CommandLine.Help.ColorScheme;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@Command(
        name = "Corese",
        versionProvider = CoreseVersionProvider.class,
        mixinStandardHelpOptions = true,
        subcommands = {
            Convert.class,
            Query.class,
            QueryEndpoint.class,
            Validate.class,
            Canonicalize.class,
            GenerateCompletion.class
        })
public final class App implements Runnable {

    @Spec private CommandSpec spec;

    public static void main(String[] args) {
        int exitCode = createCommandLine().execute(args);
        System.exit(exitCode);
    }

    /** Creates and configures the root Picocli {@link CommandLine} instance. */
    public static CommandLine createCommandLine() {
        // Define the color scheme
        ColorScheme colorScheme =
                new ColorScheme.Builder()
                        .commands(Style.bold) // Commands in blue
                        .options(Style.fg_yellow) // Options in yellow
                        .parameters(Style.fg_cyan, Style.bold) // Parameters in cyan and bold
                        .optionParams(Style.italic, Style.fg_cyan) // Option parameters in italic
                        .errors(Style.fg_red, Style.bold) // Errors in red and bold
                        .stackTraces(Style.italic) // Stack traces in italic
                        .applySystemProperties() // Apply system properties for colors
                        .build();

        CommandLine commandLine = new CommandLine(new App()).setColorScheme(colorScheme);
        commandLine.setExecutionExceptionHandler(
                (ex, cmd, parseResult) -> {
                    String message =
                            ex.getMessage() != null
                                    ? ex.getMessage()
                                    : ex.getClass().getSimpleName();
                    String formatted = message.startsWith("Error:") ? message : "Error: " + message;
                    cmd.getErr().println(cmd.getColorScheme().errorText(formatted));
                    return 1;
                });
        commandLine.setParameterExceptionHandler(
                (ex, args) -> {
                    CommandLine cmd = ex.getCommandLine();
                    cmd.getErr().println(cmd.getColorScheme().errorText("Error: " + ex.getMessage()));
                    if (!CommandLine.UnmatchedArgumentException.printSuggestions(ex, cmd.getErr())) {
                        String commandName =
                                cmd.getCommandSpec()
                                        .qualifiedName()
                                        .replaceFirst("^Corese", "corese");
                        cmd.getErr().println("Try '" + commandName + " --help' for more information.");
                    }
                    return cmd.getCommandSpec().exitCodeOnInvalidInput();
                });

        // Hide the generate-completion command
        CommandLine gen = commandLine.getSubcommands().get("generate-completion");
        if (gen != null) {
            gen.getCommandSpec().usageMessage().hidden(true);
        }

        return commandLine;
    }

    @Override
    public void run() {
        // Print usage
        CommandLine commandLine = spec.commandLine();
        commandLine.usage(commandLine.getOut());
    }
}
