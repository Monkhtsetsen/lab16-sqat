package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ==========================================
    // NEW TESTS — T1 to T22
    // ==========================================

    // T1, T10: Хүчингүй нас
    @ParameterizedTest
    @DisplayName("T1, T10: Хүчингүй нас exception")
    @ValueSource(ints = {-1, 121})
    void basePriceRejectsInvalidAge(int age) {
        assertThrows(
            IllegalArgumentException.class,
            () -> tp.basePrice(age)
        );
    }

    // T2-T9: basePrice зааг утгууд
    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    // T11-T15, T17-T22: finalPrice тооцоолол
    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        // T11: Том хүн, энгийн өдөр, 1 хүн
        "18, false, 1, 10000",

        // T12: Том хүн, амралтын өдөр, 1 хүн
        "18, true, 1, 12000",

        // T13: Том хүн, энгийн өдөр, 9 хүн
        "18, false, 9, 10000",

        // T14: Том хүн, энгийн өдөр, 10 хүн
        "18, false, 10, 8500",

        // T15: Том хүн, амралтын өдөр, 10 хүн
        "18, true, 10, 10200",

        // T17: Хүүхэд, энгийн өдөр
        "6, false, 1, 5000",

        // T18: Ахмад, энгийн өдөр
        "65, false, 1, 4000",

        // T19: Багачууд, амралтын өдөр (үнэгүй)
        "5, true, 1, 0",

        // T20: Хүүхэд, амралтын өдөр
        "17, true, 1, 6000",

        // T21: Том хүн, амралтын өдөр
        "64, true, 1, 12000",

        // T22: Ахмад, энгийн өдөр, 10 хүн
        "120, false, 10, 3400"
    })
    void finalPriceCalculations(
        int age,
        boolean weekend,
        int groupSize,
        int expected
    ) {
        assertEquals(
            expected,
            tp.finalPrice(age, weekend, groupSize)
        );
    }

    // T16: Хүчингүй бүлгийн хэмжээ
    @ParameterizedTest
    @DisplayName("T16: Хүчингүй бүлгийн хэмжээ exception")
    @ValueSource(ints = {0, -1})
    void finalPriceRejectsInvalidGroupSize(int groupSize) {
        assertThrows(
            IllegalArgumentException.class,
            () -> tp.finalPrice(18, false, groupSize)
        );
    }

    // PR #2: weekendCostsMore зөвхөн чиглэлийг (>) шалгадаг сул тест.
    // Энэ тест нэмэгдлийн ХЭМЖЭЭГ (яг 20%) шалгаж, bug #3 шиг алдааг барина.
    @Test
    @DisplayName("finalPrice: weekend нэмэгдэл яг 20%")
    void weekendSurchargeIsExactlyTwentyPercent() {
        int weekday = tp.finalPrice(30, false, 1);
        int weekend = tp.finalPrice(30, true, 1);
        assertEquals(12000, weekend);
        assertEquals(weekday / 5, weekend - weekday);
    }
}
