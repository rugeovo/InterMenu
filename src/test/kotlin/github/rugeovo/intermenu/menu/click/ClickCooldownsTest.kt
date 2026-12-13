package github.rugeovo.intermenu.menu.click

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ClickCooldownsTest {
    @Test
    fun `cooldowns are per icon and refused clicks do not extend them`() {
        var time = 0L
        val cooldowns = ClickCooldowns { time }
        assertNull(cooldowns.tryClick('x', 250))
        assertNull(cooldowns.tryClick('y', 250))
        time = 100
        assertEquals(0.2, cooldowns.tryClick('x', 250))
        time = 249
        assertEquals(0.1, cooldowns.tryClick('x', 250))
        time = 250
        assertNull(cooldowns.tryClick('x', 250))
    }
}
