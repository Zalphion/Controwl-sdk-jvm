import com.zalphion.controwl.Controwl;
import io.javalin.Javalin;
import io.javalin.http.ContentType;

public class JavaMain {
    public static void main(String[] args) throws Exception {

        final var features = Controwl.custom(
                System.getenv("CONTROWL_HOST"),
                System.getenv("CONTROWL_SDK_KEY")
        ).preFetching();

        final var module = new KotlinAppModule(
                features.flag("dashboard", "off"),
                features.property("excitement", Integer::parseInt, 1)
        );

        // Start a web server to server the dashboard
        Javalin.create(config -> {
            config.routes.get("/", ctx -> {
                final var html = module.renderIndex("user1");
                ctx.result(html);
                ctx.contentType(ContentType.TEXT_HTML);
            });
        }).start(8080);

        Thread.currentThread().join();
    }
}
