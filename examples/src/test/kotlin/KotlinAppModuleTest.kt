
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test

class KotlinAppModuleTest {
    // Define your own evaluation logic, independent of Controwl audiences and buckets.
    private val betaUsers = listOf("admin", "tester")
    private var dashboardGloballyEnabled = false
    private var excitementLevel = 3

    private val module = KotlinAppModule(
        dashboardFlag = { subject -> when {
            subject.id in betaUsers -> "on"
            dashboardGloballyEnabled -> "on"
            else -> "off"
        } },
        excitementLevel = { excitementLevel }
    )

    @Test
    fun dashboardEnabled_forBetaUser() {
        val html = module.renderIndex("admin")
        Assertions.assertThat(html).contains("Go to Dashboard")
    }

    @Test
    fun dashboardDisabled_forEveryoneElse() {
        val html = module.renderIndex("user1")
        Assertions.assertThat(html).doesNotContain("Go to Dashboard")
    }

    @Test
    fun dashboardEnabled_forEveryone() {
        dashboardGloballyEnabled = true
        val html = module.renderIndex("user1")
        Assertions.assertThat(html).contains("Go to Dashboard")
    }

    @Test
    fun excitementLevel_default() {
        val html = module.renderIndex("user1")
        Assertions.assertThat(html).contains("This is the homepage!")
    }

    @Test
    fun excitementLevel_excessive() {
        excitementLevel = 3
        val html = module.renderIndex("user1")
        Assertions.assertThat(html).contains("This is the homepage!!!")
    }
}