package com.zalphion.featurecontrol.lib;


import org.jspecify.annotations.NonNull;

public record Pair<K, V>(
        @NonNull @lombok.NonNull K key,
        @NonNull@lombok.NonNull V value
) {}