package ru.uniprint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PrintServiceTest {
    private PrintService service;

    @BeforeEach
    void setUp() {
        service = new PrintService();
    }

    @Test
    void blackAndWhiteForStaff() {
        assertAmount(50.0, service.submit("BW", 10, "STAFF", false, false));
    }

    @Test
    void blackAndWhiteForStudent() {
        assertAmount(45.0, service.submit("BW", 10, "STUDENT", false, false));
    }

    @Test
    void colorWithDelivery() {
        assertAmount(350.0, service.submit("COLOR", 10, "STAFF", false, true));
    }

    @Test
    void colorForStaff() {
        assertAmount(150, service.submit("COLOR", 10, "STAFF", false, false));
    }

    @Test
    void urgentColorForStudent() {
        assertAmount(235, service.submit("COLOR", 10, "STUDENT", true, false));
    }

    @Test
    void onePage() {
        assertAmount(4.50, service.submit("BW", 1, "STUDENT", false, false));
    }

    @Test
    void fiveHundredPages() {
        assertAmount(7500, service.submit("COLOR", 500, "STAFF", false, false));
    }

    @Test
    void bothExtrasForStudent() {
        assertAmount(435, service.submit("COLOR", 10, "STUDENT", true, true));
    }

    @Test
    void bothExtrasForStaff() {
        assertAmount(350, service.submit("BW", 10, "STAFF", true, true));
    }

    @Test void zeroPages()       { assertRejected("BW", 0, "STAFF"); }
    @Test void negativePages()   { assertRejected("BW", -10, "STAFF"); }
    @Test void tooManyPages()    { assertRejected("BW", 501, "STAFF"); }
    @Test void unknownType()     { assertRejected("PHOTO", 10, "STAFF"); }
    @Test void unknownCustomer() { assertRejected("BW", 10, "OTHER"); }
    @Test void nullType()        { assertRejected(null, 10, "STAFF"); }
    @Test void nullCustomer()    { assertRejected("BW", 10, null); }

    private void assertRejected(String type, int pages, String customer) {
        service.submit("BW", 1, "STAFF", false, false);
        var before = service.history();
        assertEquals(1, before.size());
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> {
                    String reply = service.submit(type, pages, customer, false, false);
                    fail("Unexpected reply: " + reply);
                }),
                () -> assertEquals(before, service.history()));
    }

    @Test
    void independentServices() {
        PrintService other = new PrintService();
        service.submit("BW", 1, "STAFF", false, false);
        other.clearHistory();
        assertEquals(1, service.history().size());
        assertTrue(other.history().isEmpty());
    }

    @Test
    void failedSave() {
        OrderRepository broken = new OrderRepository() {
            public void save(PrintOrder order) { throw new UnsupportedOperationException(); }
            public java.util.List<PrintOrder> findAll() { return java.util.List.of(); }
            public void clear() {}
        };
        PrintService failing = new PrintService(broken);
        assertThrows(UnsupportedOperationException.class,
                () -> failing.submit("BW", 10, "STAFF", false, false));
        assertTrue(failing.history().isEmpty());
    }

    private void assertAmount(double expected, String result) {
        assertTrue(result.startsWith("OK:"));
        assertEquals(expected, Double.parseDouble(result.substring(3)), 0.000001);
    }
}
