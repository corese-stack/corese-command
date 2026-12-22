package fr.inria.corese.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.inria.corese.command.utils.wrapper.CoreseVersionProvider;

import org.junit.jupiter.api.Test;

import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;

class AppTest {

    @Test
    void testHelpOption() {
        StringWriter out = new StringWriter();
        StringWriter err = new StringWriter();
        CommandLine cmd = App.createCommandLine();
        cmd.setOut(new PrintWriter(out));
        cmd.setErr(new PrintWriter(err));

        int exitCode = cmd.execute("--help");

        assertEquals(0, exitCode);
        assertTrue(out.toString().contains("Usage: Corese"));
        assertTrue(err.toString().isEmpty());
    }

    @Test
    void testVersionOption() {
        StringWriter out = new StringWriter();
        StringWriter err = new StringWriter();
        CommandLine cmd = App.createCommandLine();
        cmd.setOut(new PrintWriter(out));
        cmd.setErr(new PrintWriter(err));

        int exitCode = cmd.execute("--version");

        assertEquals(0, exitCode);
        assertTrue(out.toString().contains(CoreseVersionProvider.COMMAND_VERSION));
        assertTrue(err.toString().isEmpty());
    }

    @Test
    void testInvalidOptionWritesToStderr() {
        StringWriter out = new StringWriter();
        StringWriter err = new StringWriter();
        CommandLine cmd = App.createCommandLine();
        cmd.setOut(new PrintWriter(out));
        cmd.setErr(new PrintWriter(err));

        int exitCode = cmd.execute("--unknown-option");

        assertEquals(2, exitCode);
        assertTrue(out.toString().isEmpty());
        assertFalse(err.toString().isEmpty());
    }

    @Test
    void testNoArgsHidesGenerateCompletion() {
        StringWriter out = new StringWriter();
        StringWriter err = new StringWriter();
        CommandLine cmd = App.createCommandLine();
        cmd.setOut(new PrintWriter(out));
        cmd.setErr(new PrintWriter(err));

        int exitCode = cmd.execute();

        assertEquals(0, exitCode);
        assertTrue(out.toString().contains("Usage: Corese"));
        assertFalse(out.toString().contains("generate-completion"));
        assertTrue(err.toString().isEmpty());
    }
}
