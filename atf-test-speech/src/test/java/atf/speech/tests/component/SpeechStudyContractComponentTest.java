package atf.speech.tests.component;

import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.holdout.study.FrozenStudy;
import atf.speech.tests.support.SpeechComponentTest;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.nio.file.Path;
import java.time.Duration;

@SpeechComponentTest(source = "CONTRACT / disjoint sources and original STM intervals; no ASR or acoustic approval")
@EnabledIfSystemProperty(named = "atf.speech.study", matches = "true")
public class SpeechStudyContractComponentTest {
    @ParameterizedTest(name = "study-{0}") @EnumSource(FrozenStudy.Purpose.class)
    void pinnedPartitionRetainsIndependentSource(FrozenStudy.Purpose purpose, RecordedAssertions checks) throws Exception {
        var spec = FrozenStudy.specification(); var cases = FrozenStudy.load(Path.of(System.getProperty("atf.speech.study.directory")), purpose);
        var partition = spec.partitions().stream().filter(p -> p.purpose() == purpose).findFirst().orElseThrow();
        checks.equals("Complete declared condition matrix", partition.clips().size() * 3, cases.size());
        checks.equals("Strict quality threshold is unchanged", .15, spec.maximumWer());
        for (var item : cases) {
            var audio = PcmWaveFile.inspect(item.path(), 64_000_000, Duration.ofHours(1));
            checks.equals(item + " / canonical bytes", item.pin().sha256(), audio.sha256());
            checks.equals(item + " / unchanged source samples", item.pin().frames(), audio.frames());
            checks.isTrue(item + " / original STM interval within one resampled sample", Math.abs(audio.frames() - item.clip().intervalSamples()) <= 1);
            if (!item.pin().condition().equals("CLEAN")) checks.isTrue(item + " / realized SNR within 0.05 dB",
                    Math.abs(item.pin().noise().get("measuredSnrDb") - item.pin().noise().get("targetSnrDb")) <= .05);
        }
    }
}
