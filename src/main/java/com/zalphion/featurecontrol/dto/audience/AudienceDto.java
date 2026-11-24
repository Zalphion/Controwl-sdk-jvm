package com.zalphion.featurecontrol.dto.audience;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public record AudienceDto(
    @NonNull List<@NonNull RuleDto> rules,
    @NonNull List<@NonNull BucketDto> buckets,
    LogicalOperator operator
) {
    public enum LogicalOperator { And, Or }

    public static @NonNull Builder builder(@NonNull LogicalOperator operator) {
        return new Builder(operator);
    }

    public static class Builder {
        private final LogicalOperator operator;
        private final List<RuleDto> rules = new ArrayList<>();
        private final List<BucketDto> buckets = new ArrayList<>();

        private Builder(@NonNull LogicalOperator operator) {
            this.operator = operator;
        }

        public Builder bucket(@NonNull BucketDto bucket) {
            this.buckets.add(bucket);
            return this;
        }

        public Builder buckets(@NonNull Collection<@NonNull BucketDto> buckets) {
            this.buckets.addAll(buckets);
            return this;
        }

        public Builder rule(@NonNull RuleDto rule) {
            this.rules.add(rule);
            return this;
        }

        public Builder rules(@NonNull Collection<@NonNull RuleDto> rules) {
            this.rules.addAll(rules);
            return this;
        }

        public AudienceDto build() {
            return new AudienceDto(rules, buckets, operator);
        }
    }
}
