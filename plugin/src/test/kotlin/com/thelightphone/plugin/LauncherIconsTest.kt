package com.thelightphone.plugin

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Local fork: the launcher icon in the generated manifest. */
class LauncherIconsTest {

    private val metadata = LightToolMetadata(
        toolId = "com.example.mytool",
        label = "My App",
        versionCode = 1,
        versionName = "1.0.0",
        permissions = emptyList(),
        capabilities = emptyList(),
        serverPackage = "com.lightos",
        orientation = null,
        largeHeap = false,
    )

    private fun res(dir: Path, vararg files: String): File {
        val res = File(dir.toFile(), "src/main/res")
        for (file in files) {
            File(res, file).apply { parentFile.mkdirs() }.writeText("")
        }
        return res
    }

    @Test
    fun `a tool with no icon gets a manifest that names none`() {
        val xml = ManifestGenerator.render(metadata)
        assertFalse(xml.contains("android:icon"))
        assertFalse(xml.contains("android:roundIcon"))
        assertFalse(xml.contains("ic_launcher"))
    }

    @Test
    fun `a tool with both icons gets both named on the application`() {
        val xml = ManifestGenerator.render(metadata, LauncherIcons(icon = true, round = true))
        assertTrue(
            xml.contains(
                """
                |        android:label="My App"
                |        android:icon="@mipmap/ic_launcher"
                |        android:roundIcon="@mipmap/ic_launcher_round"
                |        android:supportsRtl="true"
                """.trimMargin()
            ),
            "expected both icons between the label and supportsRtl; got:\n$xml"
        )
    }

    @Test
    fun `a tool with only the square icon gets only that one named`() {
        val xml = ManifestGenerator.render(metadata, LauncherIcons(icon = true))
        assertTrue(xml.contains("""android:icon="@mipmap/ic_launcher""""))
        assertFalse(xml.contains("android:roundIcon"))
    }

    @Test
    fun `icons are found at any density, as png or xml`(@TempDir dir: Path) {
        val res = res(
            dir,
            "mipmap-hdpi/ic_launcher.png",
            "mipmap-anydpi-v26/ic_launcher_round.xml",
        )
        assertEquals(LauncherIcons(icon = true, round = true), LauncherIcons.of(res))
    }

    @Test
    fun `the round icon alone is not taken for the square one`(@TempDir dir: Path) {
        val res = res(dir, "mipmap-mdpi/ic_launcher_round.png", "mipmap-mdpi/ic_launcher_foreground.png")
        assertEquals(LauncherIcons(icon = false, round = true), LauncherIcons.of(res))
    }

    @Test
    fun `an icon outside a mipmap folder does not count`(@TempDir dir: Path) {
        val res = res(dir, "drawable/ic_launcher.png", "values/strings.xml")
        assertEquals(LauncherIcons(), LauncherIcons.of(res))
    }

    @Test
    fun `a tool with no res folder has no icons`(@TempDir dir: Path) {
        assertEquals(LauncherIcons(), LauncherIcons.of(File(dir.toFile(), "src/main/res")))
    }
}
