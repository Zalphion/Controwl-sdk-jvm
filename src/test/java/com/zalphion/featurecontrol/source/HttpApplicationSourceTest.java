package com.zalphion.featurecontrol.source;

import com.zalphion.featurecontrol.FeatureControl;
import com.zalphion.featurecontrol.TestFixtures;
import com.zalphion.featurecontrol.dto.ApplicationDto;
import com.zalphion.featurecontrol.lib.Pair;
import com.zalphion.featurecontrol.lib.Result;
import io.javalin.http.HttpStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

public class HttpApplicationSourceTest {

    private final ApplicationDto bundle = TestFixtures.getSource().get().orElseThrow();
    private final FakeServer server = new FakeServer(Duration.ofMinutes(30)).withBundle("key1", bundle);
    private final FeatureControl client;

    public HttpApplicationSourceTest() throws URISyntaxException {
        this.client = FeatureControl.custom("http://localhost:" + server.start());
    }

    @AfterEach
    public void cleanup() {
        server.stop();
    }

    @Test
    public void get_unauthorized() {
        assertThat(client.toFeatureSource("key2").get()).isEqualTo(Result.failure("Invalid SDK key"));
        assertThat(server.getResponses()).containsExactly(
                new Pair<>("key2", HttpStatus.UNAUTHORIZED)
        );
    }

    @Test
    public void get_present() {
        assertThat(client.toFeatureSource("key1").get()).isEqualTo(Result.success(bundle));
        assertThat(server.getResponses()).containsExactly(
                new Pair<>("key1", HttpStatus.OK)
        );
    }
}
