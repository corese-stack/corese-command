package fr.inria.corese.command.utils.exporter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OutputFormatTest {

    @Test
    void shouldResolveRdfFormatsByAlias() {
        assertEquals(OutputFormat.TURTLE, OutputFormat.fromRdf("ttl"));
        assertEquals(OutputFormat.TURTLE, OutputFormat.fromRdf("text/turtle"));
        assertEquals(OutputFormat.JSONLD, OutputFormat.fromRdf("jsonld"));
        assertEquals(OutputFormat.RDFXML, OutputFormat.fromRdf("application/rdf+xml"));
        assertEquals(OutputFormat.TRIG, OutputFormat.fromRdf("trig"));
        assertEquals(OutputFormat.NTRIPLES, OutputFormat.fromRdf("nt"));
        assertEquals(OutputFormat.NQUADS, OutputFormat.fromRdf("nq"));
    }

    @Test
    void shouldResolveMappingAndCanonicalFormats() {
        assertEquals(OutputFormat.JSON, OutputFormat.fromMapping("srj"));
        assertEquals(OutputFormat.XML, OutputFormat.fromMapping("xml"));
        assertEquals(OutputFormat.CSV, OutputFormat.fromMapping("text/csv"));
        assertEquals(OutputFormat.TSV, OutputFormat.fromMapping("tsv"));
        assertEquals(OutputFormat.MARKDOWN, OutputFormat.fromMapping("md"));
        assertEquals(OutputFormat.RDFC10, OutputFormat.fromCanonical("rdfc-1.0"));
        assertEquals(OutputFormat.RDFC10SHA384, OutputFormat.fromCanonical("rdfc-1.0-sha384"));
    }

    @Test
    void shouldThrowForUnknownFormats() {
        assertThrows(IllegalArgumentException.class, () -> OutputFormat.fromRdf("unknown"));
        assertThrows(IllegalArgumentException.class, () -> OutputFormat.fromMapping("unknown"));
        assertThrows(IllegalArgumentException.class, () -> OutputFormat.fromCanonical("unknown"));
    }

    @Test
    void shouldExposeFormatMetadata() {
        assertTrue(OutputFormat.TURTLE.isRdfFormat());
        assertFalse(OutputFormat.TURTLE.isMappingFormat());
        assertTrue(OutputFormat.JSON.isMappingFormat());
        assertTrue(OutputFormat.RDFC10.isCanonicalFormat());
        assertEquals("ttl", OutputFormat.TURTLE.getExtension());
        assertEquals("TURTLE", OutputFormat.TURTLE.getName());
        assertEquals("TURTLE", OutputFormat.TURTLE.toString());
        assertFalse(OutputFormat.rdfAliases().isEmpty());
        assertFalse(OutputFormat.sparqlAliases().isEmpty());
        assertFalse(OutputFormat.canonicalAliases().isEmpty());
    }
}
