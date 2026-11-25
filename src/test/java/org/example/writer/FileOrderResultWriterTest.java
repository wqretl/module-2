package org.example.writer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class FileOrderResultWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldWriteSingleCompany() throws IOException {

        Path resultFile = tempDir.resolve("result.txt");

        OrderResultWriter writer =
                new FileOrderResultWriter(resultFile.toFile());

        Map<String, BigDecimal> orderTotals = Map.of(
                "Company A", new BigDecimal("500")
        );

        writer.write(orderTotals);

        List<String> actual = Files.readAllLines(resultFile);
        String expected = "Company A - 500";

        Assertions.assertEquals(1, actual.size());
        Assertions.assertEquals(expected, actual.getFirst());
    }

    @Test
    void shouldWriteMultipleCompanies() throws IOException {

        Path resultFile = tempDir.resolve("result.txt");

        OrderResultWriter writer =
                new FileOrderResultWriter(resultFile.toFile());

        Map<String, BigDecimal> orderTotals = Map.of(
                "Company A", new BigDecimal("500"),
                "Company B", new BigDecimal("550"),
                "Company C", new BigDecimal("600")
        );

        writer.write(orderTotals);

        List<String> actual = Files.readAllLines(resultFile);

        String expectedForA = "Company A - 500";
        String expectedForB = "Company B - 550";
        String expectedForC = "Company C - 600";

        Assertions.assertEquals(3, actual.size());
        Assertions.assertTrue(actual.contains(expectedForA));
        Assertions.assertTrue(actual.contains(expectedForB));
        Assertions.assertTrue(actual.contains(expectedForC));
    }

    @Test
    void shouldWriteEmptyFileWhenMapIsEmpty() throws IOException {

        Path resultFile = tempDir.resolve("result.txt");

        OrderResultWriter writer =
                new FileOrderResultWriter(resultFile.toFile());

        Map<String, BigDecimal> orderTotals = Map.of();

        writer.write(orderTotals);

        List<String> actual = Files.readAllLines(resultFile);

        Assertions.assertEquals(0, actual.size());
    }

    @Test
    void shouldOverwriteExistingFile() throws IOException {

        Path resultFile = tempDir.resolve("result.txt");

        Files.writeString(resultFile, "Old information");

        OrderResultWriter writer =
                new FileOrderResultWriter(resultFile.toFile());

        Map<String, BigDecimal> orderTotals = Map.of(
                "Company A", new BigDecimal("500")
        );

        writer.write(orderTotals);

        List<String> actual = Files.readAllLines(resultFile);
        String expected = "Company A - 500";

        Assertions.assertEquals(1, actual.size());
        Assertions.assertEquals(expected, actual.getFirst());
    }

    @Test
    void shouldThrowExceptionWhenFileCannotBeWritten() {

        Path resultFile = tempDir.resolve("missing").resolve("result.txt");

        Map<String, BigDecimal> orderTotals = Map.of(
                "Company A", new BigDecimal("500")
        );

        Assertions.assertThrows(
                IOException.class,
                () -> {
                    OrderResultWriter writer =
                            new FileOrderResultWriter(resultFile.toFile());

                    writer.write(orderTotals);
                }
        );
    }
}