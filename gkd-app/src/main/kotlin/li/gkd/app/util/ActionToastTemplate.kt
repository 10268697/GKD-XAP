package li.gkd.app.util

object ActionToastTemplate {
    private const val RULE_VAR = $$"${1}"
    private const val GROUP_VAR = $$"${2}"
    private const val COUNT_VAR = $$"${3}"

    private val escapedRule = Regex.escape(RULE_VAR)
    private val ruleWithTrailingSeparator = Regex("$escapedRule\\s*[/／|·•\\-—、,，]\\s*")
    private val ruleWithLeadingSeparator = Regex("\\s*[/／|·•\\-—、,，]\\s*$escapedRule")
    private val separators = setOf('/', '／', '|', '·', '•', '-', '—', '、', ',', '，')

    fun render(template: String, ruleName: String?, groupName: String, count: Long): String {
        val actualRuleName = ruleName?.takeIf { it.isNotBlank() }
        val text = if (actualRuleName == null && template.contains(GROUP_VAR)) {
            // 子规则名为空且模板同时含 ${2}：移除 ${1} 及相邻分隔符，避免重复显示规则组名
            template
                .replace(ruleWithTrailingSeparator, "")
                .replace(ruleWithLeadingSeparator, "")
                .replace(RULE_VAR, "")
                .trimSeparators()
        } else {
            template.replace(RULE_VAR, actualRuleName ?: groupName)
        }
        return text
            .replace(GROUP_VAR, groupName)
            .replace(COUNT_VAR, count.toString())
    }

    private fun String.trimSeparators(): String {
        var start = 0
        var end = length
        while (start < end && (this[start].isWhitespace() || this[start] in separators)) start++
        while (end > start && (this[end - 1].isWhitespace() || this[end - 1] in separators)) end--
        return substring(start, end)
    }
}
