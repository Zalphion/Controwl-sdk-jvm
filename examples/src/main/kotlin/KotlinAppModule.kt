import com.zalphion.controwl.ApplicationProperty
import com.zalphion.controwl.FeatureFlag

/*
* It behooves a good developer to inject flags and properties into the app.
* Prefer not to use the Controwl client directly; it should exist only for init.
*/
class KotlinAppModule(
    private val dashboardFlag: FeatureFlag,
    private val excitementLevel: ApplicationProperty<Int?>
) {
    fun renderIndex(principalId: String): String {
        val variant = dashboardFlag.evaluate(principalId)
        val dashboardContent = when (variant) {
            "on" -> "\n<a href=\"/dashboard\">Go to Dashboard</a>"
            else -> ""
        }

        return """<html>
    <body>
        <h1>Welcome to our website</h1>
        <p>This is the homepage${generateExcitement()}</p>$dashboardContent
    </body>
</html>
"""
    }

    private fun generateExcitement(): String {
        val currentLevel = excitementLevel.getValue()!!
        return 1.rangeTo(currentLevel).map { '!' }.joinToString("")
    }
}
