package org.example.OrderSource;

import org.example.entity.Order;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class PipeDelimitedOrderSourceTest {

    @TempDir
    Path tempDir;

    private final OrderSource orderSource = new PipeDelimitedOrderSource();

    @Test
    void shouldReadSingleOrder() throws IOException {

        Path orderFile = tempDir.resolve("order.txt");
        Files.writeString(orderFile,
                "2026-11-24T10:00:00|Company A|100");

        List<Order> actual = orderSource.getOrders(orderFile.toFile());

        Assertions.assertEquals(1, actual.size());

        Order actualOrder = actual.getFirst();

        String expectedName = "Company A";
        int expectedAmountKg = 100;
        LocalDateTime expectedDate = LocalDateTime.of(2026, 11, 24, 10, 0, 0);

        Assertions.assertEquals(expectedAmountKg, actualOrder.getAmountKg());
        Assertions.assertEquals(expectedName, actualOrder.getCompanyName());
        Assertions.assertEquals(expectedDate, actualOrder.getOrderDate());
    }

    @Test
    void shouldReadMultipleOrders() throws IOException {

        Path orderFile = tempDir.resolve("order.txt");

        Files.writeString(orderFile, """
                2026-11-24T10:00:00|Company A|100
                2026-11-24T11:00:00|Company B|200
                2026-11-24T12:00:00|Company C|300
                """);

        List<Order> actual = orderSource.getOrders(orderFile.toFile());

        Assertions.assertEquals(3, actual.size());

        Order actualOrder1 = actual.getFirst();
        Order actualOrder2 = actual.get(1);
        Order actualOrder3 = actual.get(2);

        String expectedName1 = "Company A";
        int expectedAmountKg1 = 100;
        LocalDateTime expectedDate1 = LocalDateTime.of(2026, 11, 24, 10, 0, 0);

        String expectedName2 = "Company B";
        int expectedAmountKg2 = 200;
        LocalDateTime expectedDate2 = LocalDateTime.of(2026, 11, 24, 11, 0, 0);

        String expectedName3 = "Company C";
        int expectedAmountKg3 = 300;
        LocalDateTime expectedDate3 = LocalDateTime.of(2026, 11, 24, 12, 0, 0);

        Assertions.assertEquals(expectedName1, actualOrder1.getCompanyName());
        Assertions.assertEquals(expectedAmountKg1, actualOrder1.getAmountKg());
        Assertions.assertEquals(expectedDate1, actualOrder1.getOrderDate());

        Assertions.assertEquals(expectedName2, actualOrder2.getCompanyName());
        Assertions.assertEquals(expectedAmountKg2, actualOrder2.getAmountKg());
        Assertions.assertEquals(expectedDate2, actualOrder2.getOrderDate());

        Assertions.assertEquals(expectedName3, actualOrder3.getCompanyName());
        Assertions.assertEquals(expectedAmountKg3, actualOrder3.getAmountKg());
        Assertions.assertEquals(expectedDate3, actualOrder3.getOrderDate());
    }

    @Test
    void shouldReturnEmptyListWhenNoOrders() throws IOException {

        Path orderFile = tempDir.resolve("order.txt");
        Files.createFile(orderFile);

        List<Order> actual = orderSource.getOrders(orderFile.toFile());

        Assertions.assertEquals(0, actual.size());
    }

    @Test
    void shouldThrowExceptionWhenFileNotFound() {

        Path orderFile = tempDir.resolve("order.txt");

        Assertions.assertThrows(
                FileNotFoundException.class,
                () -> orderSource.getOrders(orderFile.toFile())
        );
    }

    @Test
    void shouldThrowExceptionWhenAmountIsInvalid() throws IOException {

        Path orderFile = tempDir.resolve("order.txt");

        Files.writeString(orderFile,
                "2026-11-24T10:00:00|Company A|abc");

        Assertions.assertThrows(
                NumberFormatException.class,
                () -> orderSource.getOrders(orderFile.toFile())
        );
    }
}