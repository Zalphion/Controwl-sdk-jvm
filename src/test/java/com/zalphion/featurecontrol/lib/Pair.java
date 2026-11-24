package com.zalphion.featurecontrol.lib;


import org.jspecify.annotations.NonNull;

public record Pair<K, V>(
        @NonNull K key,
        @NonNull V value
) {}