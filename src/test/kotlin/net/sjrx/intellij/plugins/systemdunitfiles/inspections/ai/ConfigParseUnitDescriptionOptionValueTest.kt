package net.sjrx.intellij.plugins.systemdunitfiles.inspections.ai

import net.sjrx.intellij.plugins.systemdunitfiles.AbstractUnitFileTest
import net.sjrx.intellij.plugins.systemdunitfiles.inspections.InvalidValueInspection
import org.junit.Test

class ConfigParseUnitDescriptionOptionValueTest : AbstractUnitFileTest() {

    @Test
    fun testValidValues() {
        // language=unit file (systemd)
        val file = """
            [Unit]
            Description=My Web Service
            Description=Service for %i on %H
            Description=100%% complete
            Description=café and 日本
            Description="Foo" \Bar\ with *?[ globs
            Description=Ends with a percent %
            Description=a %-x
            Description=
        """.trimIndent()

        setupFileInEditor("file.service", file)
        enableInspection(InvalidValueInspection::class.java)
        val highlights = myFixture.doHighlighting()

        assertSize(0, highlights)
    }

    @Test
    fun testInvalidValues() {
        // unit_full_printf rejects unknown specifiers (%e, %1), and unit_set_description rejects control
        // characters such as a literal tab or ESC.
        // language=unit file (systemd)
        val file = """
            [Unit]
            Description=Bad %e specifier
            Description=Bad %1 specifier
            Description=tab${"\t"}here
            Description=esc${"\u001b"}[0m
        """.trimIndent()

        setupFileInEditor("file.service", file)
        enableInspection(InvalidValueInspection::class.java)
        val highlights = myFixture.doHighlighting()

        assertSize(4, highlights)
    }
}
