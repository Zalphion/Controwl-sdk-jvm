package com.zalphion.featurecontrol.source;

import com.zalphion.featurecontrol.dto.ApplicationDto;
import com.zalphion.featurecontrol.dto.JsonAdapters;
import com.zalphion.featurecontrol.lib.Result;
import org.jspecify.annotations.NonNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.function.Supplier;

public class StaticApplicationSource extends ApplicationSource {
    private final Supplier<Result<ApplicationDto>> supplier;

    public StaticApplicationSource(Supplier<Result<ApplicationDto>> supplier) {
        this.supplier = supplier;
    }

    public StaticApplicationSource(@NonNull Result<@NonNull ApplicationDto> result) {
        this(() -> result);
    }

    public StaticApplicationSource(@NonNull ApplicationDto bundle) {
        this(() -> Result.success(bundle));
    }

    private static final int CHUNK_SIZE = 4096;

    public static @NonNull ApplicationSource fromString(@NonNull String json) {
        try {
            var result = Optional.ofNullable(JsonAdapters.applicationBundle.fromJson(json))
                    .map(Result::success)
                    .orElse(Result.failure("failed to parse json"));
            return new StaticApplicationSource(result);
        } catch (Exception e) {
            return new StaticApplicationSource(Result.failure("failed to parse json: " + e));
        }
    }

    public static @NonNull ApplicationSource fromClasspath(
            @NonNull String absolutePath,
            @NonNull ClassLoader classLoader
    ) {
        try (var stream = classLoader.getResourceAsStream(absolutePath)) {
            if (stream == null) throw new IllegalArgumentException("Could not find bundle at " + absolutePath);
            try (var outputStream = new ByteArrayOutputStream()) {
                byte[] chunk = new byte[CHUNK_SIZE];

                int bytesRead;
                while ((bytesRead = stream.read(chunk)) != -1) {
                    outputStream.write(chunk, 0, bytesRead);
                }

                var json = outputStream.toString(StandardCharsets.UTF_8);
                if (json == null) {
                    return new StaticApplicationSource(Result.failure("Error loading application: JSON is null"));
                }

                return fromString(json);
            }
        } catch(Exception e) {
            return new StaticApplicationSource(Result.failure("Error loading application: " + e));
        }
    }

    public static @NonNull ApplicationSource fromClasspath(
            @NonNull String absolutePath
    ) throws IOException {
        return fromClasspath(absolutePath, Thread.currentThread().getContextClassLoader());
    }

    @Override
    protected @NonNull Result<ApplicationDto> getInternal() {
        return supplier.get();
    }

    @Override public void shutdown() {}
}
