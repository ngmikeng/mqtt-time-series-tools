package com.mntools.mqttsuite.broker.csv;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvParserTest {

    @TempDir
    File tempDir;

    private File createCsvFile(String content) throws IOException {
        File f = new File(tempDir, "test.csv");
        try (FileWriter w = new FileWriter(f)) {
            w.write(content);
        }
        return f;
    }

    @Test
    void testReadAllWithHeaderOnly() throws IOException {
        File f = createCsvFile("A,B,C\n1,2,3\n4,5,6\n");
        CsvParser parser = new CsvParser(f, ',', 1);
        List<String[]> rows = parser.readAll();

        assertArrayEquals(new String[]{"A", "B", "C"}, parser.getHeaders());
        assertNull(parser.getUnitsRow());
        assertEquals(2, rows.size());
        assertEquals("1", rows.get(0)[0]);
    }

    @Test
    void testReadAllWithUnitsRow() throws IOException {
        File f = createCsvFile("Time,Pressure,Rate\n(min),(psi),(bpm)\n0,3000,50\n1,3100,52\n");
        CsvParser parser = new CsvParser(f, ',', 2);
        List<String[]> rows = parser.readAll();

        assertArrayEquals(new String[]{"Time", "Pressure", "Rate"}, parser.getHeaders());
        assertNotNull(parser.getUnitsRow());
        assertEquals("(psi)", parser.getUnitsRow()[1]);
        assertEquals(2, rows.size());
        assertEquals("3000", rows.get(0)[1]);
    }

    @Test
    void testReadPreview() throws IOException {
        StringBuilder sb = new StringBuilder("A,B\n");
        for (int i = 0; i < 50; i++) {
            sb.append(i).append(",").append(i * 2).append("\n");
        }
        File f = createCsvFile(sb.toString());

        CsvParser parser = new CsvParser(f, ',', 1);
        List<String[]> preview = parser.readPreview(5);
        assertEquals(5, preview.size());
        assertEquals("A", preview.get(0)[0]); // header is row 0
    }

    @Test
    void testGetRowCount() throws IOException {
        File f = createCsvFile("X,Y\n1,2\n3,4\n5,6\n");
        CsvParser parser = new CsvParser(f, ',', 1);
        assertEquals(3, parser.getRowCount());
    }

    @Test
    void testDetectDelimiterComma() throws IOException {
        File f = createCsvFile("A,B,C\n1,2,3\n");
        assertEquals(',', CsvParser.detectDelimiter(f));
    }

    @Test
    void testDetectDelimiterSemicolon() throws IOException {
        File f = createCsvFile("A;B;C\n1;2;3\n");
        assertEquals(';', CsvParser.detectDelimiter(f));
    }

    @Test
    void testDetectUnitsRowPositive() {
        assertTrue(CsvParser.detectUnitsRow(new String[]{"(min)", "(psi)", "(bpm)"}));
    }

    @Test
    void testDetectUnitsRowNegative() {
        assertFalse(CsvParser.detectUnitsRow(new String[]{"100", "200", "300"}));
    }

    @Test
    void testDetectUnitsRowNullInput() {
        assertFalse(CsvParser.detectUnitsRow(null));
    }
}
