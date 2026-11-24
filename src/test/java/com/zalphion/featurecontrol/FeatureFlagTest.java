package com.zalphion.featurecontrol;

import com.zalphion.featurecontrol.dto.ApplicationDto;
import com.zalphion.featurecontrol.dto.FlagDto;
import com.zalphion.featurecontrol.dto.audience.AudienceDto;
import com.zalphion.featurecontrol.dto.audience.BucketDto;
import com.zalphion.featurecontrol.dto.audience.RuleDto;
import com.zalphion.featurecontrol.lib.Pair;
import com.zalphion.featurecontrol.lib.Result;
import com.zalphion.featurecontrol.source.ApplicationSource;
import com.zalphion.featurecontrol.source.StaticApplicationSource;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class FeatureFlagTest {

    private final ApplicationSource source = TestFixtures.getSource();
    private final FeatureFlag flag = source.flag("lasers", "off");

    @Test
    public void getVariant_fromOverride() {
        assertThat(flag.getVariant("user1")).isEqualTo("on");
        assertThat(flag.getVariant("user2")).isEqualTo("off");
    }

    @Test
    public void getVariant_notFound() {
        assertThat(source.flag("missing", "default").getVariant("user1"))
                .isEqualTo("default");

    }

    @Test
    public void getVariant_sourceFailure() {
        var source = new StaticApplicationSource(Result.failure("foo"));
        assertThat(source.flag("lasers", "default").getVariant("user1"))
                .isEqualTo("default");
    }

    @Test
    public void getVariant_fromBucketing() {
        assertThat(flag.getVariant("user3")).isEqualTo("on");
        assertThat(flag.getVariant("user6")).isEqualTo("off");
    }

    @Test
    public void getVariant_emptyBuckets() {
        assertThat(source.flag("treats", "none").getVariant("toggles"))
                .isEqualTo("none");
    }

    @Test
    public void getVariant_stickyBuckets() {
        var offThreshold = new AtomicInteger(2);

        var flag = new StaticApplicationSource(() -> {
            var flagBundle = FlagDto.builder("bGFzZXJz")
                    .audience(AudienceDto.builder(AudienceDto.LogicalOperator.Or)
                            .rule(RuleDto.catchAll())
                            .bucket(new BucketDto("off", offThreshold.get()))
                            .bucket(new BucketDto("on", 8))
                            .build()
                    )
                    .build();

            return Result.success(ApplicationDto.builder().flag("lasers", flagBundle).build());
        }).flag("lasers", "lol");

        var offSubjectsBefore = getManyVariants(flag)
                .stream()
                .filter(e -> e.value().equals("off"))
                .map(Pair::key)
                .collect(Collectors.toSet());

        offThreshold.set(4);

        var offSubjectsAfter = getManyVariants(flag)
                .stream()
                .filter(e -> e.value().equals("off"))
                .map(Pair::key)
                .toList();

        assertThat(offSubjectsAfter).hasSizeGreaterThan(offSubjectsBefore.size());
        assertThat(offSubjectsAfter).containsAll(offSubjectsBefore);
    }

    private static @NonNull List<Pair<String, String>> getManyVariants(FeatureFlag flag) {
        var results = new ArrayList<Pair<String, String>>();

        for (int i = 0; i < 1000; i++) {
            var recipient = "user" + i;
            var variant = flag.getVariant(recipient);
            results.add(new Pair<>(recipient, variant));
        }

        return results;
    }
}
