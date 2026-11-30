import com.zalphion.controwl.ApplicationProperty;
import com.zalphion.controwl.FeatureFlag;

import java.util.Arrays;

public class JavaAppModule {
    private final FeatureFlag dashboardFlag;
    private final ApplicationProperty<Integer> excitementLevel;

    /*
     * It behooves a good developer to inject flags and properties into the app.
     * Prefer not to use the Controwl client directly; it should exist only for init.
     */
    public JavaAppModule(
            FeatureFlag dashboardFlag,
            ApplicationProperty<Integer> excitementLevel
    ) {
        this.dashboardFlag = dashboardFlag;
        this.excitementLevel = excitementLevel;
    }

    public String renderIndex(String principalId) {
        final StringBuilder html = new StringBuilder();
        html.append("<html><body>");
        html.append("<h1>Welcome to our website</h1>");
        html.append("<p>This is the homepage").append(generateExcitement()).append("</p>");

        final var variant = dashboardFlag.evaluate(principalId);
        if ("on".equals(variant)) {
            html.append("<a href=\"/dashboard\">Go to Dashboard</a>");
        }

        html.append("</body></html>");
        return html.toString();
    }

    private String generateExcitement() {
        final int currentLevel = excitementLevel.getValue();
        char[] chars = new char[currentLevel];
        Arrays.fill(chars, '!');
        return new String(chars);
    }
}
