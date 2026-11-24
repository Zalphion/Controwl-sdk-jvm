package com.zalphion.featurecontrol.dto.audience;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public record AudienceDto(
    @NonNull @lombok.NonNull List<@NonNull RuleDto> rules,
    @NonNull @lombok.NonNull List<@NonNull BucketDto> buckets,
    @lombok.NonNull LogicalOperator operator
) {
    public enum LogicalOperator { And, Or }

    public static @NonNull Builder builder(@NonNull @lombok.NonNull LogicalOperator operator) {
        return new Builder(operator);
    }

    public static class Builder {
        private final LogicalOperator operator;
        private final List<RuleDto> rules = new ArrayList<>();
        private final List<BucketDto> buckets = new ArrayList<>();

        private Builder(@NonNull @lombok.NonNull LogicalOperator operator) {
            this.operator = operator;
        }

        public Builder bucket(@NonNull @lombok.NonNull BucketDto bucket) {
            this.buckets.add(bucket);
            return this;
        }

        public Builder buckets(@NonNull @lombok.NonNull Collection<@NonNull BucketDto> buckets) {
            this.buckets.addAll(buckets);
            return this;
        }

        public Builder rule(@NonNull @lombok.NonNull RuleDto rule) {
            this.rules.add(rule);
            return this;
        }

        public Builder rules(@NonNull @lombok.NonNull Collection<@NonNull RuleDto> rules) {
            this.rules.addAll(rules);
            return this;
        }

        public AudienceDto build() {
            return new AudienceDto(rules, buckets, operator);
        }
    }
}
