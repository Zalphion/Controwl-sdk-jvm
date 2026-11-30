import com.zalphion.controwl.Controwl

fun main() {
    // Build a client
    val features = Controwl.cloud(System.getenv("CONTROWL_SDK_KEY"))

    // Make a reference to a particular flag and inject it into your application
    val myFeature = features.flag("my-feature", "default-variant")

    // evaluate it for a particular subject at any time
    val currentVariant = myFeature.evaluate("user1")
}