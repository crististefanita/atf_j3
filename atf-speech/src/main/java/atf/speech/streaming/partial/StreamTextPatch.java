package atf.speech.streaming.partial;

/** Prefix length in UTF-16 and a replacement for everything after that prefix. */
public record StreamTextPatch(int keep, String tail) {
    public static StreamTextPatch between(String before, String after) {
        int end = Math.min(before.length(), after.length());
        int keep = 0;
        while (keep < end && before.charAt(keep) == after.charAt(keep)) keep++;
        if (keep > 0 && Character.isHighSurrogate(before.charAt(keep - 1))) keep--;
        return new StreamTextPatch(keep, after.substring(keep));
    }
}
