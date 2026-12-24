package net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.ai

import net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.SimpleGrammarOptionValues
import net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.grammar.AlternativeCombinator
import net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.grammar.EOF
import net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.grammar.FlexibleLiteralChoiceTerminal
import net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.grammar.SafeAtoTerminal
import net.sjrx.intellij.plugins.systemdunitfiles.semanticdata.optionvalues.grammar.SequenceCombinator

/*
 * [Slice] ConcurrencyHardMax= / ConcurrencySoftMax= / ActivatingConcurrencyMax=, [Service] RestartMaxConsecutive=.
 *
 * man    https://www.freedesktop.org/software/systemd/man/latest/systemd.slice.html#ConcurrencyHardMax=
 * man    https://www.freedesktop.org/software/systemd/man/latest/systemd.slice.html#ActivatingConcurrencyMax=
 * parser https://github.com/systemd/systemd/blob/8dcada60e1/src/core/load-fragment.c   config_parse_unsigned_or_infinity (0)
 *        (renamed from config_parse_concurrency_max in 8dcada60e1, logic unchanged; was
 *        https://github.com/systemd/systemd/blob/0f0682b773/src/core/load-fragment.c#L6091-L6111)
 * leaf   https://github.com/systemd/systemd/blob/0f0682b773/src/shared/conf-parser.c#L966           config_parse_unsigned → safe_atou
 * leaf   https://github.com/systemd/systemd/blob/0f0682b773/src/basic/parse-util.c#L429            safe_atou_full (base 0, plus mangle_base 0b/0o at L403)
 */

/**
 * Validator for config_parse_unsigned_or_infinity (ltype 0), used by the [Slice] concurrency limits
 * `ConcurrencyHardMax=`, `ConcurrencySoftMax=` and `ActivatingConcurrencyMax=`, and by [Service]
 * `RestartMaxConsecutive=`. Older systemd called this parser config_parse_concurrency_max; both names
 * are registered (see [OLD_VALIDATOR_NAME]).
 *
 * `infinity` (exact, streq), or an unsigned int as safe_atou() reads it (see [SafeAtoTerminal]), up to
 * UINT_MAX (4294967295). The value is the whole (stripped) setting, so whitespace can still reach the parser:
 * `0b 1` and a leading `\v` are accepted, as are `0b+1`, `0b-0`, a negative zero such as `-0`, and `+`-signed
 * numbers (but not `+0b1`/`-0b0`, which mangle_base misses). `0` is legal (it blocks all activation).
 */
class ConfigParseUnsignedOrInfinityOptionValue(validatorName: String = NEW_VALIDATOR_NAME) : SimpleGrammarOptionValues(
  validatorName,
  SequenceCombinator(
    AlternativeCombinator(
      FlexibleLiteralChoiceTerminal("infinity"),
      SafeAtoTerminal(
        signed = false,
        base = 0,
        flags = emptySet(),
        minInclusive = 0L,
        maxInclusive = 4_294_967_295L,
        acceptsWhitespace = true,
        acceptsMinus = true,
      ),
    ),
    EOF(),
  )
) {
  companion object {
    /** Name of this parser before systemd 8dcada60e1; kept so units for older systemd still validate. */
    const val OLD_VALIDATOR_NAME = "config_parse_concurrency_max"
    const val NEW_VALIDATOR_NAME = "config_parse_unsigned_or_infinity"
  }
}
