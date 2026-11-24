package com.zalphion.featurecontrol.source;

import com.zalphion.featurecontrol.dto.ApplicationDto;
import com.zalphion.featurecontrol.dto.JsonAdapters;
import com.zalphion.featurecontrol.lib.Pair;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.NonNull;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class FakeServer {

    private final List<Pair<String, HttpStatus>> responses = new CopyOnWriteArrayList<>();
    private final Map<String, ApplicationDto> bundles = new ConcurrentHashMap<>();
    private final @NonNull Duration maxAge;

    public FakeServer(@NonNull Duration maxAge) {
        this.maxAge = maxAge;
    }

    private final @NonNull Javalin app = Javalin.create(config -> {

        config.routes.get("/sdkapi/v1/bundle", this::getBundle);

        config.routes.after(ctx -> {
            var sdkKey = getSdkKey(ctx.req()).orElse("");
            responses.add(new Pair<>(sdkKey, ctx.status()));
        });

        config.startup.showJavalinBanner = false;
    });



    public FakeServer withBundle(String sdkKey, ApplicationDto bundle) {
        bundles.put(sdkKey, bundle);
        return this;
    }

    public @NonNull List<@NonNull Pair<@NonNull String, @NonNull HttpStatus>> getResponses() {
        return Collections.unmodifiableList(responses);
    }

    public int start() {
        return app.start().port();
    }

    public void stop() {
        app.stop();
    }

    private void getBundle(@NonNull Context ctx) {
        ctx.header("Cache-Control", "max-age=" + maxAge.getSeconds());

        var sdkKey = getSdkKey(ctx.req()).orElse("");
        var bundle = bundles.entrySet().stream()
                .filter(entry -> entry.getKey().equals(sdkKey))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);

        if (bundle == null) {
            ctx.status(401);
            return;
        }

        var eTag = "W/\"" + bundle.hashCode() + "\"";
        ctx.header("ETag", eTag);
        if (eTag.equals(ctx.header("If-None-Match"))) {
            ctx.status(304);
            return;
        }

        ctx.result(JsonAdapters.applicationBundle.toJson(bundle));
    }

    private static @NonNull Optional<String> getSdkKey(@NonNull HttpServletRequest request) {
        return Optional.ofNullable(request.getHeader("Authorization"))
                .map(value -> value.substring(value.indexOf(' ') + 1));
    }
}