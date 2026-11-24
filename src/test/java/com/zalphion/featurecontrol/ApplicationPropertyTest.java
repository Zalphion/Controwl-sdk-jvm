package com.zalphion.featurecontrol;

import com.zalphion.featurecontrol.lib.Result;
import com.zalphion.featurecontrol.source.ApplicationSource;
import com.zalphion.featurecontrol.source.StaticApplicationSource;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

import java.util.concurrent.atomic.AtomicBoolean;

public class ApplicationPropertyTest {

    private final ApplicationSource source = TestFixtures.getSource();

    @Test
    public void missingProperty() {
        assertThat(source.property("missing", "default").getValue())
                .isEqualTo("default");
    }

    @Test
    public void stringProperty() {
        assertThat(source.property("str", "default").getValue())
                .isEqualTo("prop one");
    }

    @Test
    public void intProperty() {
        assertThat(source.property("num", Integer::parseInt, 1).getValue())
                .isEqualTo(42);
    }

    @Test
    public void propertyWithSupplier() {
        var ref = new AtomicBoolean(false);
        var property = ApplicationProperty.create(ref::get);

        assertThat(property.getValue()).isEqualTo(false);

        ref.set(true);
        assertThat(property.getValue()).isEqualTo(true);
    }

    @Test
    public void getValue_sourceFailure() {
        var source = new StaticApplicationSource(Result.failure("foo"));
        assertThat(source.property("str", "default").getValue())
                .isEqualTo("default");
    }
}
