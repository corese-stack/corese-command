package fr.inria.corese.command.programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.inria.corese.command.utils.TestCanonicalizer;
import fr.inria.corese.command.utils.loader.rdf.RdfLoader;
import fr.inria.corese.command.utils.loader.rdf.RdfInputFormat;
import fr.inria.corese.command.utils.wrapper.CoreseRdfGraph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;

class ConvertTest {

    private Convert convert = new Convert();
    private CommandLine cmd = new CommandLine(convert);

    private StringWriter out = new StringWriter();
    private StringWriter err = new StringWriter();

    Path inputPath;
    Path referencesPath;
    Path resultPath;

    ConvertTest() throws URISyntaxException {
        this.inputPath =
                Paths.get(
                        ConvertTest.class
                                .getResource("/fr/inria/corese/command/programs/convert/input/")
                                .toURI());

        this.referencesPath =
                Paths.get(
                        ConvertTest.class
                                .getResource(
                                        "/fr/inria/corese/command/programs/convert/references/")
                                .toURI());

        this.resultPath =
                Paths.get(
                        ConvertTest.class
                                .getResource("/fr/inria/corese/command/programs/convert/results/")
                                .toURI());
    }

    @BeforeEach
    void setUp() {
        PrintWriter outputWriter = new PrintWriter(this.out);
        PrintWriter errorWriter = new PrintWriter(this.err);
        cmd.setOut(outputWriter);
        cmd.setErr(errorWriter);
    }

    @Test
    void testConvertTurtleToXml() {
        String pathInputBeatlesTTL = inputPath.resolve("beatles.ttl").toString();
        String pathRefBeatlesXML = referencesPath.resolve("ttl.beatles.rdf").toString();
        String pathOutBeatlesXML = resultPath.resolve("ttl.beatles.rdf").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTTL, "-r", "RDFXML", "-o", pathOutBeatlesXML);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesXML),
                TestCanonicalizer.canonicalize(pathOutBeatlesXML));
        assertNotEquals("", pathOutBeatlesXML);
    }

    @Test
    void testConvertTurtleToJsonld() {
        String pathInputBeatlesTTL = inputPath.resolve("beatles.ttl").toString();
        String pathRefBeatlesJSON = referencesPath.resolve("ttl.beatles.jsonld").toString();
        String pathOutBeatlesJSON = resultPath.resolve("ttl.beatles.jsonld").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTTL, "-r", "JSONLD", "-o", pathOutBeatlesJSON);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesJSON),
                TestCanonicalizer.canonicalize(pathOutBeatlesJSON));
        assertNotEquals("", pathOutBeatlesJSON);
    }

    @Test
    void testConvertTurtleToTrig() {
        String pathInputBeatlesTTL = inputPath.resolve("beatles.ttl").toString();
        String pathRefBeatlesTRIG = referencesPath.resolve("ttl.beatles.trig").toString();
        String pathOutBeatlesTRIG = resultPath.resolve("ttl.beatles.trig").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTTL, "-r", "TRIG", "-o", pathOutBeatlesTRIG);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTRIG),
                TestCanonicalizer.canonicalize(pathOutBeatlesTRIG));
        assertNotEquals("", pathOutBeatlesTRIG);
    }

    @Test
    void testConvertTurtleToTurtle() {
        String pathInputBeatlesTTL = inputPath.resolve("beatles.ttl").toString();
        String pathRefBeatlesTTL = referencesPath.resolve("ttl.beatles.ttl").toString();
        String pathOutBeatlesTTL = resultPath.resolve("ttl.beatles.ttl").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTTL, "-r", "TURTLE", "-o", pathOutBeatlesTTL);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTTL),
                TestCanonicalizer.canonicalize(pathOutBeatlesTTL));
        assertNotEquals("", pathOutBeatlesTTL);
    }

    @Test
    void testConvertTurtleToNt() {
        String pathInputBeatlesTTL = inputPath.resolve("beatles.ttl").toString();
        String pathRefBeatlesNT = referencesPath.resolve("ttl.beatles.nt").toString();
        String pathOutBeatlesNT = resultPath.resolve("ttl.beatles.nt").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTTL, "-r", "NTRIPLES", "-o", pathOutBeatlesNT);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNT),
                TestCanonicalizer.canonicalize(pathOutBeatlesNT));
        assertNotEquals("", pathOutBeatlesNT);
    }

    @Test
    void testConvertTurtleToNq() {
        String pathInputBeatlesTTL = inputPath.resolve("beatles.ttl").toString();
        String pathRefBeatlesNQ = referencesPath.resolve("ttl.beatles.nq").toString();
        String pathOutBeatlesNQ = resultPath.resolve("ttl.beatles.nq").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTTL, "-r", "NQUADS", "-o", pathOutBeatlesNQ);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNQ),
                TestCanonicalizer.canonicalize(pathOutBeatlesNQ));
        assertNotEquals("", pathOutBeatlesNQ);
    }

    @Test
    void testConvertXmltoXml() {
        String pathInputBeatlesXML = inputPath.resolve("beatles.rdf").toString();
        String pathRefBeatlesXML = referencesPath.resolve("rdf.beatles.rdf").toString();
        String pathOutBeatlesXML = resultPath.resolve("rdf.beatles.rdf").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesXML, "-r", "RDFXML", "-o", pathOutBeatlesXML);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesXML),
                TestCanonicalizer.canonicalize(pathOutBeatlesXML));
        assertNotEquals("", pathOutBeatlesXML);
    }

    @Test
    void testConvertXmlToJsonld() {
        String pathInputBeatlesXML = inputPath.resolve("beatles.rdf").toString();
        String pathRefBeatlesJSON = referencesPath.resolve("rdf.beatles.jsonld").toString();
        String pathOutBeatlesJSON = resultPath.resolve("rdf.beatles.jsonld").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesXML, "-r", "JSONLD", "-o", pathOutBeatlesJSON);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesJSON),
                TestCanonicalizer.canonicalize(pathOutBeatlesJSON));
        assertNotEquals("", pathOutBeatlesJSON);
    }

    @Test
    void testConvertXmlToTrig() {
        String pathInputBeatlesXML = inputPath.resolve("beatles.rdf").toString();
        String pathRefBeatlesTRIG = referencesPath.resolve("rdf.beatles.trig").toString();
        String pathOutBeatlesTRIG = resultPath.resolve("rdf.beatles.trig").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesXML, "-r", "TRIG", "-o", pathOutBeatlesTRIG);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTRIG),
                TestCanonicalizer.canonicalize(pathOutBeatlesTRIG));
        assertNotEquals("", pathOutBeatlesTRIG);
    }

    @Test
    void testConvertXmlTiTurtle() {
        String pathInputBeatlesXML = inputPath.resolve("beatles.rdf").toString();
        String pathRefBeatlesTTL = referencesPath.resolve("rdf.beatles.ttl").toString();
        String pathOutBeatlesTTL = resultPath.resolve("rdf.beatles.ttl").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesXML, "-r", "TURTLE", "-o", pathOutBeatlesTTL);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTTL),
                TestCanonicalizer.canonicalize(pathOutBeatlesTTL));
        assertNotEquals("", pathOutBeatlesTTL);
    }

    @Test
    void testConvertXmlToNt() {
        String pathInputBeatlesXML = inputPath.resolve("beatles.rdf").toString();
        String pathRefBeatlesNT = referencesPath.resolve("rdf.beatles.nt").toString();
        String pathOutBeatlesNT = resultPath.resolve("rdf.beatles.nt").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesXML, "-r", "NTRIPLES", "-o", pathOutBeatlesNT);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNT),
                TestCanonicalizer.canonicalize(pathOutBeatlesNT));
        assertNotEquals("", pathOutBeatlesNT);
    }

    @Test
    void testConvertXmlToNq() {
        String pathInputBeatlesXML = inputPath.resolve("beatles.rdf").toString();
        String pathRefBeatlesNQ = referencesPath.resolve("rdf.beatles.nq").toString();
        String pathOutBeatlesNQ = resultPath.resolve("rdf.beatles.nq").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesXML, "-r", "NQUADS", "-o", pathOutBeatlesNQ);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNQ),
                TestCanonicalizer.canonicalize(pathOutBeatlesNQ));
        assertNotEquals("", pathOutBeatlesNQ);
    }

    @Test
    void testConvertTrigToXml() {
        String pathInputBeatlesTRIG = inputPath.resolve("beatles.trig").toString();
        String pathRefBeatlesXML = referencesPath.resolve("trig.beatles.rdf").toString();
        String pathOutBeatlesXML = resultPath.resolve("trig.beatles.rdf").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTRIG, "-r", "RDFXML", "-o", pathOutBeatlesXML);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesXML),
                TestCanonicalizer.canonicalize(pathOutBeatlesXML));
        assertNotEquals("", pathOutBeatlesXML);
    }

    @Test
    void testConvertTrigToJsonld() {
        String pathInputBeatlesTRIG = inputPath.resolve("beatles.trig").toString();
        String pathRefBeatlesJSON = referencesPath.resolve("trig.beatles.jsonld").toString();
        String pathOutBeatlesJSON = resultPath.resolve("trig.beatles.jsonld").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTRIG, "-r", "JSONLD", "-o", pathOutBeatlesJSON);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesJSON),
                TestCanonicalizer.canonicalize(pathOutBeatlesJSON));
        assertNotEquals("", pathOutBeatlesJSON);
    }

    @Test
    void testConvertTrigToTrig() {
        String pathInputBeatlesTRIG = inputPath.resolve("beatles.trig").toString();
        String pathExpectBeatlesTRIG = referencesPath.resolve("trig.beatles.trig").toString();
        String pathOutBeatlesTRIG = resultPath.resolve("trig.beatles.trig").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTRIG, "-r", "TRIG", "-o", pathOutBeatlesTRIG);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathExpectBeatlesTRIG),
                TestCanonicalizer.canonicalize(pathOutBeatlesTRIG));
        assertNotEquals("", pathOutBeatlesTRIG);
    }

    @Test
    void testConvertTrigToTurtle() {
        String pathInputBeatlesTRIG = inputPath.resolve("beatles.trig").toString();
        String pathRefBeatlesTTL = referencesPath.resolve("trig.beatles.ttl").toString();
        String pathOutBeatlesTTL = resultPath.resolve("trig.beatles.ttl").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTRIG, "-r", "TURTLE", "-o", pathOutBeatlesTTL);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTTL),
                TestCanonicalizer.canonicalize(pathOutBeatlesTTL));
        assertNotEquals("", pathOutBeatlesTTL);
    }

    @Test
    void testConvertTrigToNt() {
        String pathInputBeatlesTRIG = inputPath.resolve("beatles.trig").toString();
        String pathRefBeatlesNT = referencesPath.resolve("trig.beatles.nt").toString();
        String pathOutBeatlesNT = resultPath.resolve("trig.beatles.nt").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTRIG, "-r", "NTRIPLES", "-o", pathOutBeatlesNT);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNT),
                TestCanonicalizer.canonicalize(pathOutBeatlesNT));
        assertNotEquals("", pathOutBeatlesNT);
    }

    @Test
    void testConvertTrigToNq() {
        String pathInputBeatlesTRIG = inputPath.resolve("beatles.trig").toString();
        String pathRefBeatlesNQ = referencesPath.resolve("trig.beatles.nq").toString();
        String pathOutBeatlesNQ = resultPath.resolve("trig.beatles.nq").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTRIG, "-r", "NQUADS", "-o", pathOutBeatlesNQ);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNQ),
                TestCanonicalizer.canonicalize(pathOutBeatlesNQ));
        assertNotEquals("", pathOutBeatlesNQ);
    }

    @Test
    void testConvertJsonldToXml() {
        String pathInputBeatlesJSONLD = inputPath.resolve("beatles.jsonld").toString();
        String pathRefBeatlesXML = referencesPath.resolve("jsonld.beatles.rdf").toString();
        String pathOutBeatlesXML = resultPath.resolve("jsonld.beatles.rdf").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesJSONLD, "-r", "RDFXML", "-o", pathOutBeatlesXML);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesXML),
                TestCanonicalizer.canonicalize(pathOutBeatlesXML));
        assertNotEquals("", pathOutBeatlesXML);
    }

    @Test
    void testConvertJsonldToJsonld() {
        String pathInputBeatlesJSONLD = inputPath.resolve("beatles.jsonld").toString();
        String pathRefBeatlesJSON = referencesPath.resolve("jsonld.beatles.jsonld").toString();
        String pathOutBeatlesJSON = resultPath.resolve("jsonld.beatles.jsonld").toString();

        int exitCode =
                cmd.execute(
                        "-i", pathInputBeatlesJSONLD, "-r", "JSONLD", "-o", pathOutBeatlesJSON);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesJSON),
                TestCanonicalizer.canonicalize(pathOutBeatlesJSON));
        assertNotEquals("", pathOutBeatlesJSON);
    }

    @Test
    void testConvertJsonldToTrig() {
        String pathInputBeatlesJSONLD = inputPath.resolve("beatles.jsonld").toString();
        String pathRefBeatlesTRIG = referencesPath.resolve("jsonld.beatles.trig").toString();
        String pathOutBeatlesTRIG = resultPath.resolve("jsonld.beatles.trig").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesJSONLD, "-r", "TRIG", "-o", pathOutBeatlesTRIG);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTRIG),
                TestCanonicalizer.canonicalize(pathOutBeatlesTRIG));
        assertNotEquals("", pathOutBeatlesTRIG);
    }

    @Test
    void testConvertJsonldToTurtle() {
        String pathInputBeatlesJSONLD = inputPath.resolve("beatles.jsonld").toString();
        String pathRefBeatlesTTL = referencesPath.resolve("jsonld.beatles.ttl").toString();
        String pathOutBeatlesTTL = resultPath.resolve("jsonld.beatles.ttl").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesJSONLD, "-r", "TURTLE", "-o", pathOutBeatlesTTL);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTTL),
                TestCanonicalizer.canonicalize(pathOutBeatlesTTL));
        assertNotEquals("", pathOutBeatlesTTL);
    }

    @Test
    void testConvertJsonldToNt() {
        String pathInputBeatlesJSONLD = inputPath.resolve("beatles.jsonld").toString();
        String pathRefBeatlesNT = referencesPath.resolve("jsonld.beatles.nt").toString();
        String pathOutBeatlesNT = resultPath.resolve("jsonld.beatles.nt").toString();

        int exitCode =
                cmd.execute(
                        "-i", pathInputBeatlesJSONLD, "-r", "NTRIPLES", "-o", pathOutBeatlesNT);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNT),
                TestCanonicalizer.canonicalize(pathOutBeatlesNT));
        assertNotEquals("", pathOutBeatlesNT);
    }

    @Test
    void testConvertJsonldToNq() {
        String pathInputBeatlesJSONLD = inputPath.resolve("beatles.jsonld").toString();
        String pathRefBeatlesNQ = referencesPath.resolve("jsonld.beatles.nq").toString();
        String pathOutBeatlesNQ = resultPath.resolve("jsonld.beatles.nq").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesJSONLD, "-r", "NQUADS", "-o", pathOutBeatlesNQ);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNQ),
                TestCanonicalizer.canonicalize(pathOutBeatlesNQ));
        assertNotEquals("", pathOutBeatlesNQ);
    }

    @Test
    void testConvertNtToXml() {
        String pathInputBeatlesNT = inputPath.resolve("beatles.nt").toString();
        String pathRefBeatlesXML = referencesPath.resolve("nt.beatles.rdf").toString();
        String pathOutBeatlesXML = resultPath.resolve("nt.beatles.rdf").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNT, "-r", "RDFXML", "-o", pathOutBeatlesXML);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesXML),
                TestCanonicalizer.canonicalize(pathOutBeatlesXML));
        assertNotEquals("", pathOutBeatlesXML);
    }

    @Test
    void testConvertNtToJsonld() {
        String pathInputBeatlesNT = inputPath.resolve("beatles.nt").toString();
        String pathRefBeatlesJSON = referencesPath.resolve("nt.beatles.jsonld").toString();
        String pathOutBeatlesJSON = resultPath.resolve("nt.beatles.jsonld").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNT, "-r", "JSONLD", "-o", pathOutBeatlesJSON);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesJSON),
                TestCanonicalizer.canonicalize(pathOutBeatlesJSON));
        assertNotEquals("", pathOutBeatlesJSON);
    }

    @Test
    void testConvertNtToTrig() {
        String pathInputBeatlesNT = inputPath.resolve("beatles.nt").toString();
        String pathRefBeatlesTRIG = referencesPath.resolve("nt.beatles.trig").toString();
        String pathOutBeatlesTRIG = resultPath.resolve("nt.beatles.trig").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNT, "-r", "TRIG", "-o", pathOutBeatlesTRIG);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTRIG),
                TestCanonicalizer.canonicalize(pathOutBeatlesTRIG));
        assertNotEquals("", pathOutBeatlesTRIG);
    }

    @Test
    void testConvertNtToTurtle() {
        String pathInputBeatlesNT = inputPath.resolve("beatles.nt").toString();
        String pathRefBeatlesTTL = referencesPath.resolve("nt.beatles.ttl").toString();
        String pathOutBeatlesTTL = resultPath.resolve("nt.beatles.ttl").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNT, "-r", "TURTLE", "-o", pathOutBeatlesTTL);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTTL),
                TestCanonicalizer.canonicalize(pathOutBeatlesTTL));
        assertNotEquals("", pathOutBeatlesTTL);
    }

    @Test
    void testConvertNtToNt() {
        String pathInputBeatlesNT = inputPath.resolve("beatles.nt").toString();
        String pathRefBeatlesNT = referencesPath.resolve("nt.beatles.nt").toString();
        String pathOutBeatlesNT = resultPath.resolve("nt.beatles.nt").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNT, "-r", "NTRIPLES", "-o", pathOutBeatlesNT);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNT),
                TestCanonicalizer.canonicalize(pathOutBeatlesNT));
        assertNotEquals("", pathOutBeatlesNT);
    }

    @Test
    void testConvertNtToNq() {
        String pathInputBeatlesNT = inputPath.resolve("beatles.nt").toString();
        String pathRefBeatlesNQ = referencesPath.resolve("nt.beatles.nq").toString();
        String pathOutBeatlesNQ = resultPath.resolve("nt.beatles.nq").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNT, "-r", "NQUADS", "-o", pathOutBeatlesNQ);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNQ),
                TestCanonicalizer.canonicalize(pathOutBeatlesNQ));
        assertNotEquals("", pathOutBeatlesNQ);
    }

    @Test
    void testConvertNqToXml() {
        String pathInputBeatlesNQ = inputPath.resolve("beatles.nq").toString();
        String pathRefBeatlesXML = referencesPath.resolve("nq.beatles.rdf").toString();
        String pathOutBeatlesXML = resultPath.resolve("nq.beatles.rdf").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNQ, "-r", "RDFXML", "-o", pathOutBeatlesXML);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesXML),
                TestCanonicalizer.canonicalize(pathOutBeatlesXML));
        assertNotEquals("", pathOutBeatlesXML);
    }

    @Test
    void testConvertNqToJsonld() {
        String pathInputBeatlesNQ = inputPath.resolve("beatles.nq").toString();
        String pathRefBeatlesJSON = referencesPath.resolve("nq.beatles.jsonld").toString();
        String pathOutBeatlesJSON = resultPath.resolve("nq.beatles.jsonld").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNQ, "-r", "JSONLD", "-o", pathOutBeatlesJSON);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesJSON),
                TestCanonicalizer.canonicalize(pathOutBeatlesJSON));
        assertNotEquals("", pathOutBeatlesJSON);
    }

    @Test
    void testConvertNqToTrig() {
        String pathInputBeatlesNQ = inputPath.resolve("beatles.nq").toString();
        String pathRefBeatlesTRIG = referencesPath.resolve("nq.beatles.trig").toString();
        String pathOutBeatlesTRIG = resultPath.resolve("nq.beatles.trig").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNQ, "-r", "TRIG", "-o", pathOutBeatlesTRIG);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTRIG),
                TestCanonicalizer.canonicalize(pathOutBeatlesTRIG));
        assertNotEquals("", pathOutBeatlesTRIG);
    }

    @Test
    void testConvertNqToTurtle() {
        String pathInputBeatlesNQ = inputPath.resolve("beatles.nq").toString();
        String pathRefBeatlesTTL = referencesPath.resolve("nq.beatles.ttl").toString();
        String pathOutBeatlesTTL = resultPath.resolve("nq.beatles.ttl").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNQ, "-r", "TURTLE", "-o", pathOutBeatlesTTL);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTTL),
                TestCanonicalizer.canonicalize(pathOutBeatlesTTL));
        assertNotEquals("", pathOutBeatlesTTL);
    }

    @Test
    void testConvertNqToNt() {
        String pathInputBeatlesNQ = inputPath.resolve("beatles.nq").toString();
        String pathRefBeatlesNT = referencesPath.resolve("nq.beatles.nt").toString();
        String pathOutBeatlesNT = resultPath.resolve("nq.beatles.nt").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNQ, "-r", "NTRIPLES", "-o", pathOutBeatlesNT);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNT),
                TestCanonicalizer.canonicalize(pathOutBeatlesNT));
        assertNotEquals("", pathOutBeatlesNT);
    }

    @Test
    void testConvertNqToNq() {
        String pathInputBeatlesNQ = inputPath.resolve("beatles.nq").toString();
        String pathRefBeatlesNQ = referencesPath.resolve("nq.beatles.nq").toString();
        String pathOutBeatlesNQ = resultPath.resolve("nq.beatles.nq").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesNQ, "-r", "NQUADS", "-o", pathOutBeatlesNQ);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNQ),
                TestCanonicalizer.canonicalize(pathOutBeatlesNQ));
        assertNotEquals("", pathOutBeatlesNQ);
    }

    @Test
    void testConvertRdfaToXml() {
        String pathInputStringHtml = inputPath.resolve("beatles.html").toString();
        String pathRefBeatlesXML = referencesPath.resolve("html.beatles.rdf").toString();
        String pathOutBeatlesXML = resultPath.resolve("html.beatles.rdf").toString();

        int exitCode =
                cmd.execute("-i", pathInputStringHtml, "-r", "RDFXML", "-o", pathOutBeatlesXML);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesXML),
                TestCanonicalizer.canonicalize(pathOutBeatlesXML));
        assertNotEquals("", pathOutBeatlesXML);
    }

    @Test
    void testConvertRdfaToJsonld() {
        String pathInputStringHtml = inputPath.resolve("beatles.html").toString();
        String pathRefBeatlesJSON = referencesPath.resolve("html.beatles.jsonld").toString();
        String pathOutBeatlesJSON = resultPath.resolve("html.beatles.jsonld").toString();

        int exitCode =
                cmd.execute("-i", pathInputStringHtml, "-r", "JSONLD", "-o", pathOutBeatlesJSON);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesJSON),
                TestCanonicalizer.canonicalize(pathOutBeatlesJSON));
        assertNotEquals("", pathOutBeatlesJSON);
    }

    @Test
    void testConvertRdfaToTrig() {
        String pathInputStringHtml = inputPath.resolve("beatles.html").toString();
        String pathRefBeatlesTRIG = referencesPath.resolve("html.beatles.trig").toString();
        String pathOutBeatlesTRIG = resultPath.resolve("html.beatles.trig").toString();

        int exitCode =
                cmd.execute("-i", pathInputStringHtml, "-r", "TRIG", "-o", pathOutBeatlesTRIG);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTRIG),
                TestCanonicalizer.canonicalize(pathOutBeatlesTRIG));
        assertNotEquals("", pathOutBeatlesTRIG);
    }

    @Test
    void testConvertRdfaToTurtle() {
        String pathInputStringHtml = inputPath.resolve("beatles.html").toString();
        String pathRefBeatlesTTL = referencesPath.resolve("html.beatles.ttl").toString();
        String pathOutBeatlesTTL = resultPath.resolve("html.beatles.ttl").toString();

        int exitCode =
                cmd.execute("-i", pathInputStringHtml, "-r", "TURTLE", "-o", pathOutBeatlesTTL);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesTTL),
                TestCanonicalizer.canonicalize(pathOutBeatlesTTL));
        assertNotEquals("", pathOutBeatlesTTL);
    }

    @Test
    void testConvertRdfaToNt() {
        String pathInputStringHtml = inputPath.resolve("beatles.html").toString();
        String pathRefBeatlesNT = referencesPath.resolve("html.beatles.nt").toString();
        String pathOutBeatlesNT = resultPath.resolve("html.beatles.nt").toString();

        int exitCode =
                cmd.execute("-i", pathInputStringHtml, "-r", "NTRIPLES", "-o", pathOutBeatlesNT);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNT),
                TestCanonicalizer.canonicalize(pathOutBeatlesNT));
        assertNotEquals("", pathOutBeatlesNT);
    }

    @Test
    void testConvertRdfaToNq() {
        String pathInputStringHtml = inputPath.resolve("beatles.html").toString();
        String pathRefBeatlesNQ = referencesPath.resolve("html.beatles.nq").toString();
        String pathOutBeatlesNQ = resultPath.resolve("html.beatles.nq").toString();

        int exitCode =
                cmd.execute("-i", pathInputStringHtml, "-r", "NQUADS", "-o", pathOutBeatlesNQ);

        assertEquals(0, exitCode);
        assertEquals("", out.toString());
        assertEquals("", err.toString());
        assertEquals(
                TestCanonicalizer.canonicalize(pathRefBeatlesNQ),
                TestCanonicalizer.canonicalize(pathOutBeatlesNQ));
        assertNotEquals("", pathOutBeatlesNQ);
    }

    @Test
    void testConvertWithSameInputAndOutputPath() {
        String pathInputBeatlesTTL = referencesPath.resolve("beatles.ttl").toString();
        int exitCode =
                cmd.execute("-i", pathInputBeatlesTTL, "-r", "TURTLE", "-o", pathInputBeatlesTTL);
        assertEquals(1, exitCode);
        assertEquals("", out.toString());
        assertTrue(err.toString().trim().contains("Input path cannot be same as output path"));
    }

    @Test
    void testConvertWithInvalidInputPath() {
        String pathInputBeatlesTTL = "invalid_path.ttl";
        String pathOutBeatlesTTL = resultPath.resolve("ttlbeatles.ttl").toString();

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTTL, "-r", "TURTLE", "-o", pathOutBeatlesTTL);
        assertEquals(1, exitCode);
        assertEquals("", out.toString());
        assertTrue(err.toString().trim().contains("Failed to open RDF data file:"));
    }

    @Test
    void testConvertWithInvalidOutputPath() {
        String pathInputBeatlesTTL = referencesPath.resolve("beatles.ttl").toString();
        String pathOutBeatlesTTL = "/invalid/path/for/output.ttl";

        int exitCode =
                cmd.execute("-i", pathInputBeatlesTTL, "-r", "TURTLE", "-o", pathOutBeatlesTTL);
        assertEquals(1, exitCode);
        assertEquals("", out.toString());
        assertTrue(err.toString().trim().contains("Failed to open RDF data file:"));
    }

    @Test
    @SuppressWarnings("java:S5778") // Multiple invocations in tested method is unavoidable
    void testGraphUtilsLoadWithInvalidFormat() {
        Path pathInputBeatlesTTL = referencesPath.resolve("beatles.ttl");
        CoreseRdfGraph graph = new CoreseRdfGraph();
        RdfLoader loader = new RdfLoader(null, false, graph);

        assertThrows(
                fr.inria.corese.command.exceptions.RdfLoadException.class,
                () ->
                        loader.load(
                                new String[] {pathInputBeatlesTTL.toString()},
                                RdfInputFormat.JSONLD,
                                false));
    }

    @Test
    void testConvertFromStdin() {
        java.io.InputStream originalIn = System.in;
        String turtle = "@prefix ex: <http://example.org/> .\nex:a ex:b ex:c .\n";
        System.setIn(
                new java.io.ByteArrayInputStream(
                        turtle.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        try {
            int exitCode = cmd.execute("-f", "turtle", "-r", "ntriples");
            assertEquals(0, exitCode);
            assertTrue(
                    out.toString()
                            .contains("<http://example.org/a> <http://example.org/b> <http://example.org/c> ."));
            assertTrue(err.toString().isEmpty());
        } finally {
            System.setIn(originalIn);
        }
    }
}
