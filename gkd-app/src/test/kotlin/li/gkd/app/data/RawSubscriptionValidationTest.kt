package li.gkd.app.data

import kotlinx.serialization.json.JsonObject
import li.songe.json5.Json5
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RawSubscriptionValidationTest {

    @Test
    fun nullOptionalPositionCoordinateDoesNotInvalidateGroup() {
        val group = parseAppGroup(
            """
            {
              name: 'App rules', key: 1,
              rules: [{ position: { x: '1', y: '2', left: null } }],
            }
            """.trimIndent(),
        )

        assertTrue(group.valid)
        assertNotNull(group.rules[0].position)
    }

    private fun parseAppGroup(source: String): RawSubscription.RawAppGroup =
        RawSubscription.parseAppGroup(Json5.parseToJsonElement(source) as JsonObject)
}
