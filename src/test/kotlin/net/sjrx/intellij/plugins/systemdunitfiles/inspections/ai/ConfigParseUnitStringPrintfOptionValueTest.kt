package net.sjrx.intellij.plugins.systemdunitfiles.inspections.ai

import net.sjrx.intellij.plugins.systemdunitfiles.AbstractUnitFileTest
import net.sjrx.intellij.plugins.systemdunitfiles.inspections.InvalidValueInspection
import org.junit.Test

class ConfigParseUnitStringPrintfOptionValueTest : AbstractUnitFileTest() {

    // Unit.Description moved to config_parse_unit_description in systemd 658bbb5e3e, so these use
    // Service.SyslogIdentifier, which is still parsed by config_parse_unit_string_printf.

    @Test
    fun testValidValues() {
        // language=unit file (systemd)
        val file = """
            [Service]
            SyslogIdentifier=my-web-service
            SyslogIdentifier=svc-%i-%H
            SyslogIdentifier=100%% complete
            SyslogIdentifier=café and 日本
            SyslogIdentifier=Ends with a percent %
            SyslogIdentifier=a %-x
            SyslogIdentifier=tab\there
        """.trimIndent()

        setupFileInEditor("file.service", file)
        enableInspection(InvalidValueInspection::class.java)
        val highlights = myFixture.doHighlighting()

        assertSize(0, highlights)
    }

    @Test
    fun testInvalidValues() {
        // Unknown specifiers (%e, %1) are rejected by unit_full_printf. A trailing bare '%' used to be listed here, but
        // specifier_printf copies a '%' that is not followed by a letter or digit verbatim.
        // language=unit file (systemd)
        val file = """
            [Service]
            SyslogIdentifier=Bad %e specifier
            SyslogIdentifier=Bad %1 specifier
        """.trimIndent()

        setupFileInEditor("file.service", file)
        enableInspection(InvalidValueInspection::class.java)
        val highlights = myFixture.doHighlighting()

        assertSize(2, highlights)
    }
}
