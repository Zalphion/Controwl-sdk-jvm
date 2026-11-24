package com.zalphion.featurecontrol;

import com.zalphion.featurecontrol.dto.ApplicationDto;
import com.zalphion.featurecontrol.dto.JsonAdapters;
import com.zalphion.featurecontrol.lib.Result;
import com.zalphion.featurecontrol.source.ApplicationSource;
import com.zalphion.featurecontrol.source.HttpApplicationSource;
import okhttp3.*;
import org.jspecify.annotations.NonNull;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.*;
import java.util.Objects;
import java.util.function.Function;

public class FeatureControl {
    private final @NonNull URI baseUri;
    private final @NonNull OkHttpClient client;

    public FeatureControl(@NonNull @lombok.NonNull URI baseUri) {
        this.baseUri = baseUri;
        client = new OkHttpClient.Builder().followRedirects(false).build();
    }

    public static @NonNull FeatureControl cloud() {
        return new FeatureControl(URI.create("https://cloud.featurecontrol.app"));
    }

    public static @NonNull FeatureControl custom(@NonNull @lombok.NonNull URI baseUri) {
        return new FeatureControl(baseUri);
    }

    public static @NonNull FeatureControl custom(@NonNull @lombok.NonNull String baseUri) throws URISyntaxException {
        return new FeatureControl(new URI(baseUri));
    }

    private @NonNull <T> Result<T> exchange(@NonNull Request request, @NonNull Function<Response, Result<T>> block) {
        try (var response = client.newCall(request).execute()) {
            return block.apply(response);
        } catch (ConnectException e) {
            return Result.failure("Connection Refused");
        } catch (UnknownHostException | NoRouteToHostException e) {
            return Result.failure("Unknown Host");
        } catch (InterruptedIOException e) {
            return Result.failure("Client Timeout");
        } catch (IOException e) {
            return Result.failure("Service Unavailable");
        }
    }

    public @NonNull Result<ApplicationDto> getBundle(@NonNull @lombok.NonNull String sdkKey) {
        Request request;
        try {
            request = new Request.Builder()
                    .get()
                    .url(baseUri.resolve("/sdkapi/v1/bundle").toURL())
                    .header("Authorization", "Bearer " + sdkKey)
                    .build();
        } catch (MalformedURLException e) {
            return Result.failure(e.toString());
        }

        return exchange(request, response -> switch(response.code()) {
            case 200 -> {
                try {
                    var body = response.body();
                    if (body == null) {
                        yield Result.failure("Unexpected null response body");
                    }
                    yield Result.success(Objects.requireNonNull(JsonAdapters.applicationBundle.fromJson(body.source())));
                } catch (IOException e) {
                    yield Result.failure("Failed to parse response body: " + e.getMessage());
                }
            }
            case 401 -> Result.failure("Invalid SDK key");
            case 403 -> Result.failure("Application has been banned for abuse");
            case 429 -> Result.failure("Rate limit temporarily exceeded");
            default -> unexpectedError(response);
        });
    }

    public @NonNull ApplicationSource toFeatureSource(@NonNull @lombok.NonNull String sdkKey) {
        return new HttpApplicationSource(this, sdkKey);
    }

    private <T> Result<T> unexpectedError(Response response) {
        return Result.failure("Unexpected status code " + response.code() + ": " + response.message());
    }
}