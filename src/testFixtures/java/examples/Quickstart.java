package examples;

import com.zalphion.controwl.Controwl;
import com.zalphion.controwl.FeatureFlag;

public class Quickstart {

    public static void main(String[] args) {
        // Build a client
        final Controwl features = Controwl.cloud(System.getenv("CONTROWL_SDK_KEY"));

        // Make a reference to a particular flag and inject it into your application
        final FeatureFlag myFeature = features.flag("my-feature", "default-variant");

        // evaluate it for a particular subject at any time
        final String currentVariant = myFeature.getVariant("user1");
    }
}
