package atf.speech;

import java.util.Objects;

/** Claimed engine provenance; a real adapter must supply independently verified identifiers. */
public record EngineIdentity(String engine, String version, String model, Origin origin) {
    public enum Origin { TEST_FIXTURE, LOCAL_INFERENCE }
    public EngineIdentity {
        engine = required(engine, "engine");
        version = required(version, "version");
        model = required(model, "model");
        Objects.requireNonNull(origin, "origin");
    }
    private static String required(String value, String name) {
        if (Objects.requireNonNull(value, name).isBlank()) throw new IllegalArgumentException(name + " is blank");
        return value;
    }
}
