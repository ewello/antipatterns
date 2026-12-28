package ru.uniprint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrintServiceTest {

    private PrintService service;

    @BeforeEach
    void setUp() {
        service = new PrintService();
        service.clearHistory();
    }

    // Успешный результат "OK:<число>"
    private void assertAmount(double expected, String result) {
        assertNotNull(result, "Результат не должен быть null");
        assertTrue(result.startsWith("OK:"),
                "Ожидался успешный результат OK:<сумма>, получено: " + result);
        double actual = Double.parseDouble(result.substring(3));
        assertEquals(expected, actual, 0.000001);
    }

    @Test
    @DisplayName("1. BW, 10, STAFF -> 50")
    void scenario01_bwStaff() {
        assertAmount(50.0, service.submit("BW", 10, "STAFF", false, false));
    }

    @Test
    @DisplayName("2. BW, 10, STUDENT -> 45")
    void scenario02_bwStudent() {
        assertAmount(45.0, service.submit("BW", 10, "STUDENT", false, false));
    }

    @Test
    @DisplayName("3. COLOR, 10, STAFF -> 150")
    void scenario03_colorStaff() {
        assertAmount(150.0, service.submit("COLOR", 10, "STAFF", false, false));
    }

    @Test
    @DisplayName("4. COLOR, 10, STUDENT, urgent -> 235")
    void scenario04_colorStudentUrgent() {
        assertAmount(235.0, service.submit("COLOR", 10, "STUDENT", true, false));
    }

    @Test
    @DisplayName("5. COLOR, 10, STAFF, delivery -> 350")
    void scenario05_colorStaffDelivery() {
        assertAmount(350.0, service.submit("COLOR", 10, "STAFF", false, true));
    }

    @Test
    @DisplayName("6. BW, 0, STAFF -> отклонение, без сохранения")
    void scenario06_bwZeroPages() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submit("BW", 0, "STAFF", false, false));
        assertEquals(0, service.getOrders().size(), "Заявка не должна сохраняться");
    }

    @Test
    @DisplayName("7. BW, -10, STAFF -> отклонение, без сохранения")
    void scenario07_bwNegativePages() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submit("BW", -10, "STAFF", false, false));
        assertEquals(0, service.getOrders().size(), "Заявка не должна сохраняться");
    }

    @Test
    @DisplayName("8. BW, 501, STAFF -> отклонение, без сохранения")
    void scenario08_bwTooManyPages() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submit("BW", 501, "STAFF", false, false));
        assertEquals(0, service.getOrders().size(), "Заявка не должна сохраняться");
    }

    @Test
    @DisplayName("9. PHOTO, 10, STAFF -> отклонение, без сохранения")
    void scenario09_unknownType() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submit("PHOTO", 10, "STAFF", false, false));
        assertEquals(0, service.getOrders().size(), "Заявка не должна сохраняться");
    }

    @Test
    @DisplayName("10. BW, 10, OTHER -> отклонение, без сохранения")
    void scenario10_unknownCustomer() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submit("BW", 10, "OTHER", false, false));
        assertEquals(0, service.getOrders().size(), "Заявка не должна сохраняться");
    }

    @Test
    @DisplayName("11. null, 10, STAFF -> отклонение, без сохранения")
    void scenario11_nullType() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submit(null, 10, "STAFF", false, false));
        assertEquals(0, service.getOrders().size(), "Заявка не должна сохраняться");
    }

    // ---------- Дополнительные проверки ----------

    @Test
    @DisplayName("Граница: 1 страница BW STAFF -> 5")
    void boundary_onePage() {
        assertAmount(5.0, service.submit("BW", 1, "STAFF", false, false));
    }

    @Test
    @DisplayName("Граница: 500 страниц BW STAFF -> 2500")
    void boundary_500Pages() {
        assertAmount(2500.0, service.submit("BW", 500, "STAFF", false, false));
    }

    @Test
    @DisplayName("COLOR, 10, STUDENT, urgent+delivery -> 150*0.9 + 100 + 200 = 435")
    void studentUrgentAndDelivery() {
        assertAmount(435.0, service.submit("COLOR", 10, "STUDENT", true, true));
    }

    @Test
    @DisplayName("BW, 10, STAFF, urgent+delivery -> 50 + 100 + 200 = 350")
    void staffUrgentAndDelivery() {
        assertAmount(350.0, service.submit("BW", 10, "STAFF", true, true));
    }

    @Test
    @DisplayName("Независимость экземпляров: история второго сервиса пуста")
    void independentInstances() {
        PrintService first = new PrintService();
        PrintService second = new PrintService();
        first.clearHistory();
        first.submit("BW", 10, "STAFF", false, false);

        assertEquals(0, second.getOrders().size(),
                "История независимого экземпляра должна быть пустой");
        assertEquals(1, first.getOrders().size(),
                "Заявка должна сохраниться в своём сервисе");
    }

    @Test
    @DisplayName("17. Сбой сохранения не должен сообщаться как успех")
    void saveFailureIsNotReportedAsSuccess() {
        PrintService failing = new PrintService(new FailingOrderRepository());

        assertThrows(RuntimeException.class,
                () -> failing.submit("BW", 10, "STAFF", false, false),
                "Сбой сохранения должен приводить к ошибке, а не к успеху");
    }

    @Test
    @DisplayName("BW, 100, LECTOR, urgent+delivery -> 500*0.85 + 100 + 200 = 725")
    void lectorUrgentAndDelivery() {
        assertAmount(725.0, service.submit("BW", 100, "LECTOR", true, true));
    }

    @Test
    @DisplayName("COLOR, 10, LECTOR, urgent -> 300*0.85 + 100 = 355")
    void lectorUrgent() {
        assertAmount(355.0, service.submit("COLOR", 20, "LECTOR", true, false));
    }
}