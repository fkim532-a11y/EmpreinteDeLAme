package com.francekim.empreintedelame

import com.francekim.empreintedelame.data.model.UserProfile
import com.francekim.empreintedelame.ui.home.needsUtcCheck
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UtcCheckNoteTest {

    private fun profile(hour: Int, minute: Int, country: String) = UserProfile(
        firstName = "Test", lastName = "Test", birthDay = 1, birthMonth = 1, birthYear = 1970,
        birthHour = hour, birthMinute = minute, birthCity = "", birthCountryCode = country
    )

    @Test
    fun `seuls les profils avec une heure mais sans pays sont a verifier`() {
        assertTrue(profile(17, 30, "").needsUtcCheck())
        assertTrue(profile(0, 15, "").needsUtcCheck())
        assertFalse(profile(0, 0, "").needsUtcCheck())
        assertFalse(profile(17, 30, "FR").needsUtcCheck())
    }
}
