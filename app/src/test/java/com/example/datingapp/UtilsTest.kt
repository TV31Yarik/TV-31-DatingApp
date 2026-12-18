package com.example.datingapp

import com.example.datingapp.core.utils.ageFromBirthDate
import com.example.datingapp.core.utils.matchIdFor
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class UtilsTest {

    @Test
    fun ageWhenBirthdayAlreadyPassed() {
        assertEquals(26, ageFromBirthDate(LocalDate.of(2000, 3, 10), LocalDate.of(2026, 12, 17)))
    }

    @Test
    fun ageWhenBirthdayNotYet() {
        assertEquals(25, ageFromBirthDate(LocalDate.of(2000, 12, 31), LocalDate.of(2026, 12, 17)))
    }

    @Test
    fun ageOnBirthday() {
        assertEquals(26, ageFromBirthDate(LocalDate.of(2000, 12, 17), LocalDate.of(2026, 12, 17)))
    }

    @Test
    fun matchIdDoesNotDependOnOrder() {
        assertEquals(matchIdFor("bob", "alice"), matchIdFor("alice", "bob"))
        assertEquals("alice_bob", matchIdFor("bob", "alice"))
    }
}
