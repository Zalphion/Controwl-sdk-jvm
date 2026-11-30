
import com.zalphion.controwl.Controwl
import io.javalin.Javalin
import io.javalin.http.ContentType

fun main() {
    val features = Controwl.custom(
        baseUri = System.getenv("CONTROWL_HOST"),
        sdkKey = System.getenv("CONTROWL_SDK_KEY")
    ).preFetching()

    val module = KotlinAppModule(
        dashboardFlag = features.flag("dashboard", "off"),
        excitementLevel = features.property("excitement", String::toInt, 1)
    )

    // Start a web server to server the dashboard
    Javalin.create { config ->
        config.routes.get("/", { ctx ->
            val html = module.renderIndex("user1")
            ctx.result(html)
            ctx.contentType(ContentType.TEXT_HTML)
        })
    }.start(8080)

    Thread.currentThread().join()
}