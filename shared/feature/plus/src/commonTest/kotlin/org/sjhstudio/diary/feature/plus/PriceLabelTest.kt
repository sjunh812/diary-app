package org.sjhstudio.diary.feature.plus

import kotlin.test.Test
import kotlin.test.assertEquals

class PriceLabelTest {
    @Test
    fun groups_every_three_digits() {
        assertEquals("900", groupThousands(900))
        assertEquals("9,900", groupThousands(9_900))
        assertEquals("14,900", groupThousands(14_900))
        assertEquals("1,234,567", groupThousands(1_234_567))
    }

    @Test
    fun a_month_of_a_year_rounds_to_the_nearest_won() {
        // 14,900 / 12 = 1,241.67 → 1,242(내리면 실제보다 싸 보임)
        assertEquals(1_242, wholeWon(1_241_666_666))
        assertEquals(14_900, wholeWon(14_900_000_000))
    }
}
