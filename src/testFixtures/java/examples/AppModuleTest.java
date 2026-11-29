package examples;

import com.zalphion.controwl.ApplicationProperty;
import com.zalphion.controwl.FeatureFlag;
import com.zalphion.controwl.dto.StringSubjectId;
import com.zalphion.controwl.dto.SubjectId;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class AppModuleTest {
    // Define your own evaluation logic, independent of Controwl audiences and buckets.
    private final List<SubjectId> betaUsers = List.of(
        new StringSubjectId("admin"),
        new StringSubjectId("tester")
    );

    private boolean dashboardGloballyEnabled = false;
    private int excitementLevel = 3;

    private final AppModule module = new AppModule(
        FeatureFlag.create(subject -> {
            final var isBetaUser = betaUsers.contains(subject.getId());
            if (isBetaUser || dashboardGloballyEnabled) {
                return "on";
            }
            return "off";
        }),
        ApplicationProperty.create(excitementLevel)
    );

    @Test
    public void dashboardEnabled_forBetaUser() {
        final var html = module.renderIndex("admin");
        Assertions.assertThat(html).contains("Go to Dashboard");
    }

    @Test
    public void dashboardDisabled_forEveryoneElse() {
        final var html = module.renderIndex("user1");
        Assertions.assertThat(html).doesNotContain("Go to Dashboard");
    }

    @Test
    public void dashboardEnabled_forEveryone() {
        dashboardGloballyEnabled = true;
        final var html = module.renderIndex("user1");
        Assertions.assertThat(html).contains("Go to Dashboard");
    }

    @Test
    public void excitementLevel_default() {
        final var html = module.renderIndex("user1");
        Assertions.assertThat(html).contains("This is the homepage!");
    }

    @Test
    public void excitementLevel_excessive() {
        excitementLevel = 3;
        final var html = module.renderIndex("user1");
        Assertions.assertThat(html).contains("This is the homepage!!!");
    }
}

