package com.zalphion.featurecontrol.source;

import com.zalphion.featurecontrol.FeatureControl;
import com.zalphion.featurecontrol.dto.ApplicationDto;
import com.zalphion.featurecontrol.lib.Result;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.*;

public class HttpApplicationSource extends ApplicationSource {
    private final @NonNull FeatureControl client;
    private final @NonNull String sdkKey;

    public HttpApplicationSource(@NonNull FeatureControl client, @NonNull String sdkKey) {
        this.client = client;
        this.sdkKey = sdkKey;
    }

    @Override
    protected @NonNull Result<ApplicationDto> getInternal() {
        return client.getBundle(sdkKey);
    }

    @Override
    public void shutdown() {}
}
