package atf.speech.sherpa.text;

import atf.speech.SpeechFailure;
import java.text.Normalizer;
import java.util.Locale;
import java.util.List;
import java.util.regex.Pattern;

/** Formatting may change case and punctuation, never the word boundaries or lexical characters. */
public final class FinalTextIntegrity {
    private static final Pattern QUANTITY = Pattern.compile("[+\\-−]?\\s*\\p{Sc}?\\s*\\d+(?:[.,:/-]\\d+)*(?:\\s*(?:%|\\p{Sc}))?");
    private FinalTextIntegrity() { }
    static String finish(String raw, String punctuated) throws SpeechFailure {
        String text = requireFormattingOnly(raw, punctuated).strip();
        return text.isBlank() || text.matches("(?s).*[.!?][\\\"')\\]]*$") ? text : text + ".";
    }
    public static String requireFormattingOnly(String raw, String formatted) throws SpeechFailure {
        if (!lexical(raw).equals(lexical(formatted)) || !quantities(raw).equals(quantities(formatted)))
            throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Punctuation stage changed lexical content");
        if (raw.isBlank() && !formatted.isBlank())
            throw new SpeechFailure(SpeechFailure.Kind.INVALID_OUTPUT, "Punctuation stage invented text on silence");
        return formatted;
    }
    private static List<String> quantities(String text) {
        return QUANTITY.matcher(text).results().map(match -> match.group().replaceAll("\\s+", "")).toList();
    }
    private static String lexical(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFC).toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}\\s]", "").strip().replaceAll("\\s+", " ");
    }
}
