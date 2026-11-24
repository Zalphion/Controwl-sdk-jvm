package com.zalphion.featurecontrol.source;

import com.zalphion.featurecontrol.Subject;
import com.zalphion.featurecontrol.dto.audience.AudienceDto;
import com.zalphion.featurecontrol.dto.FlagDto;
import com.zalphion.featurecontrol.dto.audience.RuleDto;
import com.zalphion.featurecontrol.dto.audience.BucketDto;
import com.zalphion.featurecontrol.lib.Result;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.zip.CRC32;

class FlagEvaluator {

    private FlagEvaluator() {}

    private static final Base64.Decoder saltDecoder = Base64.getDecoder();

    static @NonNull Result<String> evaluate(
            @NonNull @lombok.NonNull FlagDto flag,
            @NonNull @lombok.NonNull Subject subject
    ) {
        var overrideValue = flag.overrides().get(subject.id());
        if (overrideValue != null) return Result.success(overrideValue);

        var salt = saltDecoder.decode(flag.saltBase64());
        for (var audience: flag.audiences()) {
            var result = evaluate(salt, audience, subject);
            if (result != null) return Result.success(result);
        }

        return Result.failure("subject not matched");
    }

    private static @Nullable String evaluate(
            byte[] flagSalt,
            @NonNull @lombok.NonNull AudienceDto audience,
            @NonNull @lombok.NonNull Subject subject
    ) {
        var matches = audience.operator() == AudienceDto.LogicalOperator.And
                ? audience.rules().stream().allMatch(rule -> evaluate(rule, subject))
                : audience.rules().stream().anyMatch(rule -> evaluate(rule, subject));

        if (!matches) return null;

        final long hash;
        {
            var hashFunction = new CRC32();
            hashFunction.update(subject.id().getBytes(StandardCharsets.UTF_8));
            hashFunction.update(flagSalt);

            var modulo = audience.buckets().get(audience.buckets().size() - 1).threshold();
            hash = hashFunction.getValue() % modulo;
        }

        return audience.buckets().stream()
                .filter(bucket -> hash < bucket.threshold())
                .findAny()
                .map(BucketDto::variantName)
                .orElse(null);
    }

    private static boolean evaluate(
            @NonNull @lombok.NonNull RuleDto rule,
            @NonNull @lombok.NonNull Subject subject
    ) {
        var attribute = subject.getAttribute(rule.attributeRef());
        return rule.operator().evaluate(attribute) != rule.negated();
    }
}
