package atf.speech.tests.component.corpus;

import atf.speech.audio.PcmWaveFile;
import atf.speech.tests.support.SpeechComponentTest;
import atf.speech.tests.support.corpora.LibriSpeechCorpus;
import atf.speech.tests.support.corpora.LibriSpeechCorpus.Sample;
import atf.testkit.assertions.RecordedAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.time.Duration;
import java.util.stream.Stream;

@SpeechComponentTest(source = "PUBLIC_REFERENCE / pinned LibriSpeech development audio and transcripts; fixture integrity only")
public class LibriSpeechCorpusComponentTest {
    static Stream<Sample> samples() throws IOException {
        return LibriSpeechCorpus.load().samples().stream();
    }

    @ParameterizedTest(name = "{0}: source transcript and PCM fixture are pinned")
    @MethodSource("samples")
    void pinsOnePublishedUtteranceAndItsExactPcm(Sample sample, RecordedAssertions checks) throws Exception {
        var dataset = LibriSpeechCorpus.load();
        var pcm = PcmWaveFile.inspect(dataset.audio(sample), 1_000_000, Duration.ofSeconds(30));

        checks.equals("Report label is concise and source-bound", sample.id(), sample.toString());
        checks.equals("Fixture filename is bound to source utterance ID", sample.id() + ".wav", sample.audioFile());
        checks.isTrue("Source split is a development partition", sample.split().endsWith("/validation"));
        checks.isTrue("Original FLAC SHA-256 is pinned", sample.sourceFlacSha256().matches("[a-f0-9]{64}"));
        checks.equals("Whitespace-delimited reference word count", sample.wordCount(),
                sample.reference().trim().split("\\s+").length);
        checks.equals("PCM16 mono 16 kHz frame count", sample.frameCount(), pcm.frames());
        checks.equals("Fixture byte count", sample.audioBytes(), pcm.bytes());
        checks.equals("PCM fixture SHA-256", sample.audioSha256(), pcm.sha256());
        checks.equals("The unchanged per-utterance WER ceiling", 0.15, sample.maximumWer());
    }

    @Test
    void selectionStaysDevelopmentOnlyAndUsesDistinctPublishedSpeakers(RecordedAssertions checks) throws Exception {
        var dataset = LibriSpeechCorpus.load();
        checks.equals("Original source is OpenSLR SLR12", "https://www.openslr.org/12/",
                dataset.manifest().path("datasetUrl").asText());
        checks.equals("The mirror revision remains pinned", "71cacbfb7e2354c4226d01e70d77d5fca3d04ba1",
                dataset.manifest().path("mirrorRevision").asText());
        checks.equals("The published license remains CC BY 4.0", "CC BY 4.0",
                dataset.manifest().path("license").asText());
        checks.equals("Six preselected source speakers", 6L,
                dataset.samples().stream().map(Sample::speakerId).distinct().count());
        checks.isTrue("Clean and other conditions are both present",
                dataset.samples().stream().anyMatch(item -> item.split().startsWith("clean/"))
                        && dataset.samples().stream().anyMatch(item -> item.split().startsWith("other/")));
        checks.isTrue("No blind-holdout claim is made",
                dataset.manifest().path("classification").asText().contains("not blind holdout"));
    }
}
