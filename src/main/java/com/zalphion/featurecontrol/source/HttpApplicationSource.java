package com.zalphion.featurecontrol.source;

import com.zalphion.featurecontrol.FeatureControl;
import com.zalphion.featurecontrol.dto.ApplicationDto;
import com.zalphion.featurecontrol.lib.Result;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.*;

@RequiredArgsConstructor
public class HttpApplicationSource extends ApplicationSource {
    private final @lombok.NonNull FeatureControl client;
    private final @lombok.NonNull String sdkKey;

    @Override
    protected @NonNull @lombok.NonNull Result<ApplicationDto> getInternal() {
        return client.getBundle(sdkKey);
    }

    @Override
    public void shutdown() {}
}
