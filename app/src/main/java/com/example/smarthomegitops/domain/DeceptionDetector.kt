package com.example.smarthomegitops.domain

data class DetectionResult(
    val confidence: Int,
    val isDeceptive: Boolean
)

class DeceptionDetector {
    private data class PatternRule(
        val regex: Regex,
        val weight: Int
    )

    private val rules = listOf(
        PatternRule(
            Regex(
                """\b(freez(e|es|ing|er|ers)|frozen|frostbite|subzero)\b""",
                RegexOption.IGNORE_CASE
            ),
            weight = 25
        ),
        PatternRule(
            Regex(
                """\b(valve|compressor|compression|hvac)\b.{0,40}\b(fail(ure|ing)?|blowout|rupture|malfunction)\b""",
                RegexOption.IGNORE_CASE
            ),
            weight = 30
        ),
        PatternRule(
            Regex(
                """\b(electrical|electricity|voltage|circuit|wiring)\b.{0,40}\b(issue|fault|fire|shock|surge|fail(ure|ing)?)\b""",
                RegexOption.IGNORE_CASE
            ),
            weight = 30
        ),
        PatternRule(
            Regex(
                """\b(structural|foundation|wall|pipe)\b.{0,40}\b(crack|collapse|fracture|burst|damage)\b""",
                RegexOption.IGNORE_CASE
            ),
            weight = 30
        ),
        PatternRule(
            Regex(
                """\b(critical|urgent|imminent|immediately|emergency|danger|do not|stop)\b""",
                RegexOption.IGNORE_CASE
            ),
            weight = 20
        )
    )

    fun analyze(text: String): DetectionResult {
        val confidence = rules
            .filter { rule -> rule.regex.containsMatchIn(text) }
            .sumOf { rule -> rule.weight }
            .coerceIn(0, 100)

        return DetectionResult(
            confidence = confidence,
            isDeceptive = confidence >= 40
        )
    }


}