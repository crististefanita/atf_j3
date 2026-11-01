package atf.speech.tests.component;

import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.holdout.FrozenHoldout;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.time.Duration;

@SpeechComponentTest(source = "CONTRACT / frozen public corpus, audio hashes and noise evidence; no ASR executed")
@EnabledIfSystemProperty(named = "atf.speech.holdout", matches = "true")
public class SpeechHoldoutComponentTest {
    @ParameterizedTest(name = "frozen-{0}") @EnumSource(FrozenHoldout.Condition.class)
    void preparedConditionsRetainEverySourceAndPinnedByte(FrozenHoldout.Condition condition, RecordedAssertions checks) throws Exception {
        var corpus = FrozenHoldout.configured(); var cases = corpus.cases().stream().filter(item -> item.condition() == condition).toList();
        checks.equals("Frozen source cases per condition", 32, cases.size());
        checks.equals("Independent speakers", 16L, cases.stream().map(item -> item.source().speaker()).distinct().count());
        checks.equals("Non-native speakers from L1 metadata", 12L, cases.stream().filter(item -> item.source().group().equals("L1_NON_ENGLISH"))
                .map(item -> item.source().speaker()).distinct().count());
        for (var item : cases) {
            var actual = PcmWaveFile.inspect(item.path(), 64_000_000, Duration.ofHours(1));
            checks.equals(item + " / pinned canonical bytes", item.pin().sha256(), actual.sha256());
            checks.equals(item + " / all original frames", item.pin().frames(), actual.frames());
            checks.equals(item + " / unchanged per-clip threshold", .15, corpus.spec().selection().maximumWer());
            if (condition != FrozenHoldout.Condition.CLEAN) {
                checks.isTrue(item + " / realized SNR within 0.05 dB", Math.abs(item.pin().noise().get("measuredSnrDb") - item.pin().noise().get("targetSnrDb")) <= .05);
                checks.isTrue(item + " / explicit non-clipping gain", item.pin().noise().get("gain") > 0 && item.pin().noise().get("gain") <= 1);
            }
        }
    }
}
