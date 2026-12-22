package com.evolutionarysoftwares.vmathebula.justpoetry.ui

import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.initials
import org.junit.Assert.assertEquals
import org.junit.Test

class InitialsTest {
    @Test
    fun initialsUseTheFirstAndLastName() {
        assertEquals("EB", Poet("Elizabeth Barrett Browning").initials)
        assertEquals("GB", Poet("George Gordon, Lord Byron").initials)
        assertEquals("ML", Poet("Major Henry Livingston, Jr.").initials)
        assertEquals("H", Poet("Homer").initials)
    }
}
