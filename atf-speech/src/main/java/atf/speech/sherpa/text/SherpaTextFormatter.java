package atf.speech.sherpa.text;

import atf.speech.sherpa.SherpaSettings;
import atf.speech.SpeechFailure;
import com.k2fsa.sherpa.onnx.*;
import java.util.Locale;
import java.util.Objects;
import java.util.function.UnaryOperator;

/** Model capability selects one finalization policy; neither policy receives a reference or changes lexical boundaries. */
public final class SherpaTextFormatter implements AutoCloseable {
    private final UnaryOperator<String> format;
    private final Runnable release;
    private SherpaTextFormatter(UnaryOperator<String> format, Runnable release) {
        this.format = Objects.requireNonNull(format); this.release = Objects.requireNonNull(release);
    }
    public static SherpaTextFormatter create(SherpaSettings settings) {
        if (settings.finalTextMode() == SherpaSettings.FinalTextMode.RECOGNIZER_NATIVE) return nativeText();
        var config = OnlinePunctuationConfig.builder().setModel(OnlinePunctuationModelConfig.builder()
                .setCnnBilstm(settings.file(SherpaSettings.Artifact.PUNCTUATION)).setBpeVocab(settings.file(SherpaSettings.Artifact.PUNCTUATION_VOCAB))
                .setNumThreads(settings.threads()).setProvider("cpu").build()).build();
        var punctuation = new OnlinePunctuation(config);
        return restoring(punctuation::addPunctuation, punctuation::release);
    }
    static SherpaTextFormatter nativeText() { return new SherpaTextFormatter(UnaryOperator.identity(), () -> { }); }
    static SherpaTextFormatter restoring(UnaryOperator<String> restore, Runnable release) {
        return new SherpaTextFormatter(raw -> restore.apply(raw.toLowerCase(Locale.ROOT)), release);
    }
    public String finish(String raw) throws SpeechFailure { return raw.isBlank() ? "" : FinalTextIntegrity.finish(raw, format.apply(raw)); }
    @Override public void close() { release.run(); }
}
