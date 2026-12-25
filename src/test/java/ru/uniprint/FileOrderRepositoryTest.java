package ru.uniprint;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileOrderRepositoryTest {
    @TempDir Path directory;

    private PrintService open() {
        return new PrintService(new FileOrderRepository(directory.resolve("orders.csv")));
    }

    @Test
    void reopenAndAppend() {
        PrintService first = open();
        assertTrue(first.history().isEmpty());
        assertEquals("OK:435.00", first.submit("COLOR", 10, "STUDENT", true, true));
        open().submit("BW", 1, "STAFF", false, false);
        var orders = open().history();
        assertEquals(2, orders.size());
        assertEquals(new PrintOrder(PrintRequest.parse("COLOR", 10, "STUDENT", true, true),
                new BigDecimal("435.00")), orders.get(0));
        assertEquals(new PrintOrder(PrintRequest.parse("BW", 1, "STAFF", false, false),
                new BigDecimal("5.00")), orders.get(1));
    }

    @Test
    void invalidInputLeavesFileUnchanged() throws IOException {
        PrintService service = open();
        service.submit("BW", 10, "STAFF", false, false);
        Path file = directory.resolve("orders.csv");
        byte[] before = Files.readAllBytes(file);
        assertThrows(IllegalArgumentException.class,
                () -> service.submit("BW", 0, "STAFF", false, false));
        assertArrayEquals(before, Files.readAllBytes(file));
    }

    @Test
    void writeToDirectoryFails() {
        var service = new PrintService(new FileOrderRepository(directory));
        assertThrows(UncheckedIOException.class,
                () -> service.submit("BW", 1, "STAFF", false, false));
    }

    @Test
    void clearPersists() {
        open().submit("BW", 1, "STAFF", false, false);
        open().clearHistory();
        assertTrue(open().history().isEmpty());
    }

    @Test
    void malformedFlagIsReported() throws IOException {
        Files.writeString(directory.resolve("orders.csv"), "BW;10;STAFF;invalid;false;50.00\n");
        assertThrows(IllegalStateException.class, () -> open().history());
    }
}
