package dev.knthmn.herdr.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LaunchersTest {
    @Test
    fun `wrap matches the app's login shell wrapper`() {
        assertEquals(
            listOf(
                "/bin/fish",
                "-lic",
                "command \$argv[2..]; exec \$argv[1] -li",
                "/bin/fish",
                "pi",
            ),
            Launchers.wrap(listOf("pi"), "/bin/fish"),
        )
        assertEquals(
            listOf("/bin/zsh", "-lic", "\"\$@\"; exec \"\$0\" -li", "/bin/zsh", "pi"),
            Launchers.wrap(listOf("pi"), "/bin/zsh"),
        )
        assertEquals(Programs.of(null, Launchers.wrap(listOf("pi"), "/bin/zsh")).key, "pi")
        assertEquals(Programs.of(null, Launchers.wrap(listOf("pi"), "/bin/fish")).key, "pi")
    }

    @Test
    fun `overrides change run and name and add entries`() {
        val overrides =
            Launchers.parseOverrides(
                """{"programs":{"claude":{"run":["my-claude"]},"alt":{"name":"Alt","run":["alt"]},"lazygit":{"name":"Git"}}}"""
            )
        val agents =
            Programs.launchable(overrides).associate { (p, run) -> p.key to (p.name to run) }
        assertEquals(listOf("my-claude"), agents["claude"]?.second)
        assertEquals("Alt" to listOf("alt"), agents["alt"])
        assertEquals(listOf("pi"), agents["pi"]?.second)
        assertTrue("lazygit" !in agents)
    }

    @Test
    fun `broken overrides are ignored`() {
        assertEquals(emptyMap(), Launchers.parseOverrides("{not json"))
    }
}
