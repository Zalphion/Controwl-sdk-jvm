package com.zalphion.featurecontrol.dto.audience;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Set;

public sealed interface OperatorDto {

    boolean evaluate(@Nullable String attributeValue);

    record StringEqualTo(@NonNull @lombok.NonNull String operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            return operand.equals(attributeValue);
        }
    }

    record StringEndsWith(@NonNull @lombok.NonNull String operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            return attributeValue != null && attributeValue.endsWith(operand);
        }
    }

    record StringStartsWith(@NonNull @lombok.NonNull String operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            return attributeValue != null && attributeValue.startsWith(operand);
        }
    }

    record StringContains(@NonNull @lombok.NonNull String operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            return attributeValue != null && attributeValue.contains(operand);
        }
    }

    record StringIn(@NonNull @lombok.NonNull Set<String> operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            return attributeValue != null && operand.contains(attributeValue);
        }
    }

    record NumberEqualTo(@NonNull @lombok.NonNull BigDecimal operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            if (attributeValue == null) return false;
            try {
                var num = new BigDecimal(attributeValue.trim());
                return num.compareTo(operand) == 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }
    }

    record NumberLessThan(@NonNull @lombok.NonNull BigDecimal operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            if (attributeValue == null) return false;
            try {
                var num = new BigDecimal(attributeValue.trim());
                return num.compareTo(operand) < 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }
    }

    record NumberGreaterThan(@NonNull @lombok.NonNull BigDecimal operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            if (attributeValue == null) return false;
            try {
                var num = new BigDecimal(attributeValue.trim());
                return num.compareTo(operand) > 0;
            } catch (NumberFormatException e) {
                return false;
            }
        }
    }

    record NumberIn(@NonNull @lombok.NonNull Set<BigDecimal> operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            if (attributeValue == null) return false;
            try {
                var num = new BigDecimal(attributeValue);
                return operand.stream().anyMatch(n -> n.compareTo(num) == 0);
            } catch (NumberFormatException e) {
                return false;
            }
        }
    }

    record BooleanEqualTo(boolean operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            if (attributeValue == null) return false;
            return switch (attributeValue.toLowerCase().trim()) {
                case "true" -> operand;
                case "false" -> !operand;
                default -> false;
            };
        }
    }

    record StringSetContains(@NonNull @lombok.NonNull String operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            if (attributeValue == null) return false;
            return Arrays.stream(attributeValue.split(","))
                    .map(s -> s.replace("\\,", ",").trim())
                    .anyMatch(operand::equals);
        }
    }

    record NumberSetContains(@NonNull @lombok.NonNull BigDecimal operand) implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            if (attributeValue == null) return false;
            return Arrays.stream(attributeValue.split(","))
                    .map(String::trim)
                    .map(s -> { try { return new BigDecimal(s); } catch (NumberFormatException e) { return null; } })
                    .anyMatch(n -> n != null && n.compareTo(operand) == 0);
        }
    }

    record Exists() implements OperatorDto {
        @Override
        public boolean evaluate(@Nullable String attributeValue) {
            return attributeValue != null;
        }
    }
}
