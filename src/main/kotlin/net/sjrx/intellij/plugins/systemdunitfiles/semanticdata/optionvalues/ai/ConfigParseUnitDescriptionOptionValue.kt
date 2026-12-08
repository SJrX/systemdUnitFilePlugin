package net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.ai

import net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.SimpleGrammarOptionValues
import net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.grammar.*

/**
 * Validator for Unit.Description, parsed by config_parse_unit_description since systemd 658bbb5e3e
 * (https://github.com/systemd/systemd/commit/658bbb5e3e). Before that it used config_parse_unit_string_printf.
 *
 * The parser runs unit_full_printf() (specifier expansion) and then unit_set_description(), which drops the
 * assignment if unit_description_is_valid() fails: string_is_safe() with
 * STRING_ALLOW_EMPTY|STRING_ALLOW_BACKSLASHES|STRING_ALLOW_QUOTES|STRING_ALLOW_GLOBS. That means no control
 * characters (0x01-0x1F, 0x7F, so a literal tab is rejected) and valid UTF-8. Quotes, backslashes and glob
 * characters are fine.
 *
 * Specifier rules are the same as ConfigParseUnitStringPrintfOptionValue: "%%", a known specifier, or a '%'
 * that is not followed by a letter or digit (copied verbatim). Any other "%x" is rejected.
 *
 * Specifiers can expand to control characters, which systemd would then reject. We can't know what they expand
 * to, so we don't flag them.
 */
class ConfigParseUnitDescriptionOptionValue : SimpleGrammarOptionValues(
    "config_parse_unit_description",
    SequenceCombinator(
        RegexTerminal(
            ".*",
            "(?:[^%\\x00-\\x1F\\x7F]|%%|%[iIjJnNpPfyYcrRCdDELSthsaAbBHlqmMovwWgGuUTV]|%(?![A-Za-z0-9%]))*"
        ),
        EOF()
    )
)
