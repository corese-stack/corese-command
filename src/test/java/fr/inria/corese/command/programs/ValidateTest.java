package fr.inria.corese.command.programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.inria.corese.command.utils.TestCanonicalizer;
import fr.inria.corese.command.utils.loader.rdf.RdfInputFormat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import picocli.CommandLine;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

class ValidateTest {

    private Validate validate = new Validate();
    private CommandLine cmd = new CommandLine(validate);

    private StringWriter out = new StringWriter();
    private StringWriter err = new StringWriter();

    Path inputRdfPath;
    Path inputRdfPathRecursive;
    Path inputShaclPath;
    Path referencesPath;
    Path resultPath;

    ValidateTest() throws URISyntaxException {
        this.inputRdfPath =
                Paths.get(
                        ValidateTest.class
                                .getResource("/fr/inria/corese/command/programs/validate/inputRdf")
                                .toURI());

        this.inputRdfPathRecursive =
                Paths.get(
                        ValidateTest.class
                                .getResource(
                                        "/fr/inria/corese/command/programs/validate/inputRdf-Recursive1")
                                .toURI());

        this.inputShaclPath =
                Paths.get(
                        ValidateTest.class
                                .getResource(
                                        "/fr/inria/corese/command/programs/validate/inputShacl")
                                .toURI());

        this.referencesPath =
                Paths.get(
                        ValidateTest.class
                                .getResource(
                                        "/fr/inria/corese/command/programs/validate/references")
                                .toURI());

        this.resultPath =
                Paths.get(
                        ValidateTest.class
                                .getResource("/fr/inria/corese/command/programs/validate/results")
                                .toURI());
    }

    private static final String UUID_REGEX =
            "<urn:uuid:[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}>";
    private static final String NEUTRAL_UUID = "<urn:uuid:00000000-0000-0000-0000-000000000000>";

    @BeforeEach
    void setUp() {
        PrintWriter outputWriter = new PrintWriter(this.out);
        PrintWriter errorWriter = new PrintWriter(this.err);
        cmd.setOut(outputWriter);
        cmd.setErr(errorWriter);
    }

    boolean compareFiles(String filePath1, String filePath2, RdfInputFormat format)
            throws IOException {
        // Get content of files
        String content1 = getStringContent(filePath1);
        String content2 = getStringContent(filePath2);

        // Remove UUIDs and Blank Nodes
        String clearContent1 = maskUUIDs(content1);
        String clearContent2 = maskUUIDs(content2);

        // Canonicalize RDF content
        String canonicallFile1 = canonicalize(clearContent1, format);
        String canonicallFile2 = canonicalize(clearContent2, format);

        return canonicallFile1.equals(canonicallFile2);
    }

    private String maskUUIDs(String content) {
        content = Pattern.compile(UUID_REGEX).matcher(content).replaceAll(NEUTRAL_UUID);
        return content;
    }

    private String getStringContent(String path) throws IOException {
        return new String(java.nio.file.Files.readAllBytes(Paths.get(path)));
    }

    private String canonicalize(String content, RdfInputFormat format) {
        // Content String to Input Stream
        InputStream is = new ByteArrayInputStream(content.getBytes());

        // Canonicalize using TestCanonicalizer
        return TestCanonicalizer.canonicalize(is, format);
    }

    @Test
    void test1RDF1SHACLBeatlesOk() throws IOException {

        String inputRdf = this.inputRdfPath.resolve("beatles-ok.ttl").toString();
        String inputShacl = this.inputShaclPath.resolve("beatles-validator.ttl").toString();

        String expected = this.referencesPath.resolve("beatles-ok.ttl").toString();
        String result = this.resultPath.resolve("beatles-ok.ttl").toString();

        int exitCode =
                cmd.execute(
                        "-i", inputRdf,
                        "-s", inputShacl,
                        "-o", result);

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.TURTLE));
        assertNotEquals("", result);
    }

    @Test
    void test1RDF1SHACLBeatlesErr() throws IOException {

        String inputRdf = this.inputRdfPath.resolve("beatles-err.ttl").toString();
        String inputShacl = this.inputShaclPath.resolve("beatles-validator.ttl").toString();

        String expected = this.referencesPath.resolve("beatles-err.ttl").toString();
        String result = this.resultPath.resolve("beatles-err.ttl").toString();

        int exitCode =
                cmd.execute(
                        "-i", inputRdf,
                        "-s", inputShacl,
                        "-o", result);

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.TURTLE));
        assertNotEquals("", result);
    }

    @Test
    void test2RDF2SHACLBeatlesOk() throws IOException {

        String inputRdf1 = this.inputRdfPath.resolve("beatles-ok.ttl").toString();
        String inputShacl1 = this.inputShaclPath.resolve("beatles-validator.ttl").toString();

        String inputRdf2 = this.inputRdfPath.resolve("person-ok.ttl").toString();
        String inputShacl2 = this.inputShaclPath.resolve("person-validator.ttl").toString();

        String expected = this.referencesPath.resolve("beatles-person-ok.ttl").toString();
        String result = this.resultPath.resolve("beatles-person-ok.ttl").toString();

        int exitCode =
                cmd.execute(
                        "-i", inputRdf1,
                        "-i", inputRdf2,
                        "-s", inputShacl1,
                        "-s", inputShacl2,
                        "-o", result);

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.TURTLE));
        assertNotEquals("", result);
    }

    @Test
    void test2RDF2SHACLBeatlesErr() throws IOException {

        String inputRdf1 = this.inputRdfPath.resolve("beatles-err.ttl").toString();
        String inputShacl1 = this.inputShaclPath.resolve("beatles-validator.ttl").toString();

        String inputRdf2 = this.inputRdfPath.resolve("person-err.ttl").toString();
        String inputShacl2 = this.inputShaclPath.resolve("person-validator.ttl").toString();

        String expected = this.referencesPath.resolve("beatles-person-err.ttl").toString();
        String result = this.resultPath.resolve("beatles-person-err.ttl").toString();

        int exitCode =
                cmd.execute(
                        "-i", inputRdf1,
                        "-i", inputRdf2,
                        "-s", inputShacl1,
                        "-s", inputShacl2,
                        "-o", result);

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.TURTLE));
        assertNotEquals("", result);
    }

    @Test
    void test1RDFUrl1SHACLBeatlesOk() throws IOException {

        String inputRdf = "https://files.inria.fr/corese/data/unit-test/beatles.ttl";
        String inputShacl = this.inputShaclPath.resolve("beatles-validator.ttl").toString();

        String expected = this.referencesPath.resolve("beatles-ok.ttl").toString();
        String result = this.resultPath.resolve("beatles-ok.ttl").toString();

        int exitCode =
                cmd.execute(
                        "-i", inputRdf,
                        "-s", inputShacl,
                        "-o", result);

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.TURTLE));
        assertNotEquals("", result);
    }

    @Test
    void test1RDF1SHACLUrlBeatlesOk() throws IOException {

        String inputRdf = this.inputRdfPath.resolve("beatles-ok.ttl").toString();
        String inputShacl = "https://files.inria.fr/corese/data/unit-test/beatles-validator.ttl";

        String expected = this.referencesPath.resolve("beatles-ok.ttl").toString();
        String result = this.resultPath.resolve("beatles-ok.ttl").toString();

        int exitCode =
                cmd.execute(
                        "-i", inputRdf,
                        "-s", inputShacl,
                        "-o", result);

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.TURTLE));
        assertNotEquals("", result);
    }

    @Test
    void testRDFSHACLDirectoryBeatlesErr() throws IOException {

        String inputRdf = this.inputRdfPath.toString();
        String inputShacl = this.inputShaclPath.toString();

        String expected = this.referencesPath.resolve("directory-err.ttl").toString();
        String result = this.resultPath.resolve("directory-err.ttl").toString();

        int exitCode =
                cmd.execute(
                        "-i", inputRdf,
                        "-s", inputShacl,
                        "-o", result);

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.TURTLE));
        assertNotEquals("", result);
    }

    @Test
    void test1RDF1SHACLBeatlesOkrdf() throws IOException {

        String inputRdf = this.inputRdfPath.resolve("beatles-ok.rdf").toString();
        String inputShacl = this.inputShaclPath.resolve("beatles-validator.rdf").toString();

        String expected = this.referencesPath.resolve("beatles-ok.rdf").toString();
        String result = this.resultPath.resolve("beatles-ok.rdf").toString();

        int exitCode =
                cmd.execute(
                        "-i",
                        inputRdf,
                        "-f",
                        "rdfxml",
                        "-s",
                        inputShacl,
                        "-a",
                        "rdfxml",
                        "-o",
                        result,
                        "-r",
                        "rdfxml");

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.RDFXML));
        assertNotEquals("", result);
    }

    @Test
    void test1RDF1SHACLBeatlesOkjsonld() throws IOException {

        String inputRdf = this.inputRdfPath.resolve("beatles-ok.jsonld").toString();
        String inputShacl = this.inputShaclPath.resolve("beatles-validator.jsonld").toString();

        String expected = this.referencesPath.resolve("beatles-ok.jsonld").toString();
        String result = this.resultPath.resolve("beatles-ok.jsonld").toString();

        int exitCode =
                cmd.execute(
                        "-i",
                        inputRdf,
                        "-f",
                        "jsonld",
                        "-s",
                        inputShacl,
                        "-a",
                        "jsonld",
                        "-o",
                        result,
                        "-r",
                        "jsonld");

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.JSONLD));
        assertNotEquals("", result);
    }

    @Test
    void testRDFSHACLDirectoryRecursiveBeatlesErr() throws IOException {

        String inputRdf = this.inputRdfPathRecursive.toString();
        String inputShacl = this.inputShaclPath.toString();

        String expected = this.referencesPath.resolve("directory-err.ttl").toString();
        String result = this.resultPath.resolve("directory-err.ttl").toString();

        int exitCode = cmd.execute("-i", inputRdf, "-s", inputShacl, "-o", result, "-R");

        assertEquals(0, exitCode);
        assertEquals("", this.out.toString());
        assertEquals("", this.err.toString());
        assertTrue(this.compareFiles(expected, result, RdfInputFormat.TURTLE));
        assertNotEquals("", result);
    }

    @Test
    void testRefusesOverwritingShaclShapesWithoutExtension() throws IOException {
        Path tempDir = java.nio.file.Files.createTempDirectory("corese-validate-test");
        Path dataFile = tempDir.resolve("data.ttl");
        Path shapesFile = tempDir.resolve("shapes.ttl");
        String originalShapes =
                "@prefix sh: <http://www.w3.org/ns/shacl#> .\n"
                        + "@prefix ex: <http://example.org/> .\n"
                        + "ex:S a sh:NodeShape ; sh:targetClass ex:C .\n";
        java.nio.file.Files.writeString(dataFile, "");
        java.nio.file.Files.writeString(shapesFile, originalShapes);
        Path outputWithoutExt = tempDir.resolve("shapes");

        try {
            int exitCode =
                    cmd.execute(
                            "-i",
                            dataFile.toString(),
                            "-s",
                            shapesFile.toString(),
                            "-o",
                            outputWithoutExt.toString(),
                            "-r",
                            "turtle");

            assertNotEquals(0, exitCode);
            assertTrue(this.err.toString().contains("Input path cannot be same as output path"));
            assertEquals(originalShapes, java.nio.file.Files.readString(shapesFile));
        } finally {
            java.nio.file.Files.deleteIfExists(dataFile);
            java.nio.file.Files.deleteIfExists(shapesFile);
            java.nio.file.Files.deleteIfExists(tempDir);
        }
    }

    @Test
    void testRefusesOverwritingInputDataWithoutExtension() throws IOException {
        Path tempDir = java.nio.file.Files.createTempDirectory("corese-validate-test");
        Path dataFile = tempDir.resolve("data.ttl");
        Path shapesFile = tempDir.resolve("shapes.ttl");
        String originalData = "@prefix ex: <http://example.org/> .\nex:a ex:b ex:c .\n";
        String validShapes =
                "@prefix sh: <http://www.w3.org/ns/shacl#> .\n"
                        + "@prefix ex: <http://example.org/> .\n"
                        + "ex:S a sh:NodeShape ; sh:targetClass ex:C .\n";
        java.nio.file.Files.writeString(dataFile, originalData);
        java.nio.file.Files.writeString(shapesFile, validShapes);
        Path outputWithoutExt = tempDir.resolve("data");

        try {
            int exitCode =
                    cmd.execute(
                            "-i",
                            dataFile.toString(),
                            "-s",
                            shapesFile.toString(),
                            "-o",
                            outputWithoutExt.toString(),
                            "-r",
                            "turtle");

            assertNotEquals(0, exitCode);
            assertTrue(this.err.toString().contains("Input path cannot be same as output path"));
            assertEquals(originalData, java.nio.file.Files.readString(dataFile));
        } finally {
            java.nio.file.Files.deleteIfExists(dataFile);
            java.nio.file.Files.deleteIfExists(shapesFile);
            java.nio.file.Files.deleteIfExists(tempDir);
        }
    }
}
