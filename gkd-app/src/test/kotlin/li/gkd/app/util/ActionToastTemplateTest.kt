package li.gkd.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ActionToastTemplateTest {
    @Test
    fun repeatedVariablesAndMultilineTextRenderForPreviewAndActualToast() {
        assertEquals(
            "子规则 / 规则组\n2147483648 · 子规则",
            ActionToastTemplate.render($$"${1} / ${2}\n${3} · ${1}", "子规则", "规则组", 2147483648L),
        )
    }

    @Test
    fun plainTextAndUnknownVariablesArePreserved() {
        assertEquals(
            $$"GKD ${unknown}",
            ActionToastTemplate.render($$"GKD ${unknown}", "子规则", "规则组", 3L),
        )
    }

    @Test
    fun nullRuleNameFallsBackToGroupNameWhenOnlyRuleVariable() {
        assertEquals(
            "规则组",
            ActionToastTemplate.render($$"${1}", null, "规则组", 3L),
        )
        assertEquals(
            "3 · 规则组",
            ActionToastTemplate.render($$"${3} · ${1}", null, "规则组", 3L),
        )
    }

    @Test
    fun nullRuleNameDoesNotDuplicateGroupNameWithBothVariables() {
        assertEquals(
            "规则组",
            ActionToastTemplate.render($$"${1}/${2}", null, "规则组", 3L),
        )
        assertEquals(
            "规则组",
            ActionToastTemplate.render($$"${2}/${1}", null, "规则组", 3L),
        )
        assertEquals(
            "触发了 规则组",
            ActionToastTemplate.render($$"${1} 触发了 ${2}", null, "规则组", 3L),
        )
        assertEquals(
            "规则组\n3",
            ActionToastTemplate.render($$"${1} / ${2}\n${3} · ${1}", null, "规则组", 3L),
        )
    }

    @Test
    fun blankRuleNameIsTreatedAsNull() {
        assertEquals(
            "规则组",
            ActionToastTemplate.render($$"${1}", "  ", "规则组", 3L),
        )
    }

    @Test
    fun realRuleNameKeepsBothVariables() {
        assertEquals(
            "子规则/规则组",
            ActionToastTemplate.render($$"${1}/${2}", "子规则", "规则组", 3L),
        )
    }

}
