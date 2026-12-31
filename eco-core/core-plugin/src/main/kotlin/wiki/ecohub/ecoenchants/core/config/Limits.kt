package wiki.ecohub.ecoenchants.core.config



/** Config limits below one mean "no limit". */
fun Int.infiniteIfNegative(): Int = if (this < 1) Int.MAX_VALUE else this
