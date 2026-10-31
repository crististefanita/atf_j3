package atf.speech.operation;

import atf.speech.*;
import atf.speech.audio.PcmWaveFile;
import atf.speech.media.*;
import atf.speech.whisper.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.nio.file.*;
import java.time.*;
import java.util.*;

/** Plain Java application composition. No JUnit runner, model download or microphone capture. */
public final class SpeechTranscriptionCommand {
    private SpeechTranscriptionCommand() { }
    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out),true,java.nio.charset.StandardCharsets.UTF_8));
        System.setErr(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.err),true,java.nio.charset.StandardCharsets.UTF_8));
        try {execute(args);}
        catch(Exception failure) {System.err.println("TRANSCRIPTION_FAILED="+failure);for(var suppressed:failure.getSuppressed())System.err.println("SECONDARY_FAILURE="+suppressed);System.exit(2);}
    }
    static void execute(String[] args) throws Exception {
        Map<String,String> options=loadOptions(args);
        Path input=Path.of(required(options,"--input")).toAbsolutePath().normalize();
        var plan=new SpeechOutputPlan(options.containsKey("--output")?Path.of(options.get("--output")):SpeechOutputPlan.defaultTranscript(input),
                optionalPath(options,"--metadata"),optionalPath(options,"--report"));
        plan.verify(input);
        SpeechReportPublisher reporting=plan.report().isPresent()?reportPublisher():null;
        var settings=WhisperSettings.load(Path.of(required(options,"--configuration")));
        var media=options.containsKey("--media-configuration")?Optional.of(FfmpegSettings.load(Path.of(options.get("--media-configuration")))):Optional.<FfmpegSettings>empty();
        long executionStarted=System.nanoTime();
        var prepared=new LocalMediaPreparation(settings,media).prepare(input);
        var actual=new WhisperCppTranscriber(settings).transcribe(new AudioFile(prepared.canonical()));
        if(!actual.evidence().orElseThrow().audio().sha256().equals(prepared.canonicalSha256()))throw new SpeechFailure(SpeechFailure.Kind.AUDIO,"Canonical audio changed before recognition");
        Duration execution=Duration.ofNanos(System.nanoTime()-executionStarted);
        var mapper=new ObjectMapper().registerModule(new SimpleModule().addSerializer(Duration.class,ToStringSerializer.instance));
        var receipt=new LinkedHashMap<String,Object>();
        receipt.put("schemaVersion",1);receipt.put("createdAtUtc",Instant.now().toString());receipt.put("runKind","operational / no quality oracle");
        receipt.put("input",prepared);receipt.put("engine",actual.engine());receipt.put("language","en");receipt.put("task","transcribe");
        receipt.put("transcript",actual.text());receipt.put("evidence",actual.evidence().orElseThrow());
        receipt.put("preparationAndRecognitionWall",execution.toString());
        String json=mapper.writerWithDefaultPrettyPrinter().writeValueAsString(receipt);
        // Artifacts are published only after successful conversion and native protocol validation.
        SpeechOutputPlan.publish(plan.transcript(),actual.text());
        if(plan.metadata().isPresent())SpeechOutputPlan.publish(plan.metadata().orElseThrow(),json);
        if(reporting!=null)reporting.publish(plan.report().orElseThrow(),plan.transcript(),plan.metadata(),prepared,actual,json,execution);
        System.out.println("TRANSCRIPT_PATH="+plan.transcript());
        plan.metadata().ifPresent(file->System.out.println("METADATA_PATH="+file));
        plan.report().ifPresent(file->System.out.println("ATF_REPORT_PATH="+file));
        System.out.println("RESULT_TEXT="+actual.text());
        System.out.println("OBSERVED_PROBLEMS=Quality is not evaluated without an independent reference; an empty result is not proof that all speech was recovered.");
        System.out.println("UX_TECHNICAL=Local English transcription; conversion and recognition provenance are retained in external artifacts.");
        System.out.println("PRIORITY=Review critical words, names and numbers before relying on the transcript.");
    }
    private static SpeechReportPublisher reportPublisher() throws java.io.IOException {
        var providers=ServiceLoader.load(SpeechReportPublisher.class).stream().toList();
        if(providers.size()!=1)throw new java.io.IOException("Exactly one optional speech report publisher is required when a report is requested");
        return providers.getFirst().get();
    }
    static Map<String,String> loadOptions(String[] args) throws java.io.IOException {
        if(args.length!=2 || !args[0].equals("--request"))return options(args);
        Path file=Path.of(args[1]);
        if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||Files.size(file)>65536)throw new java.io.IOException("Missing or oversized command request");
        var mapper=new ObjectMapper().enable(com.fasterxml.jackson.core.JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        var request=mapper.readTree(file.toFile());
        if(request==null || !request.isObject() || request.size()!=2 || !request.path("schemaVersion").isInt()
                || request.path("schemaVersion").intValue()!=1 || !request.path("options").isObject())throw new java.io.IOException("Invalid command request schema");
        var pairs=new ArrayList<String>();
        var fields=request.path("options").fields();
        while(fields.hasNext()) {
            var entry=fields.next();
            if(!entry.getValue().isTextual())throw new java.io.IOException("Command request values must be text");
            pairs.add(entry.getKey());pairs.add(entry.getValue().textValue());
        }
        return options(pairs.toArray(String[]::new));
    }
    static Map<String,String> options(String[] args) {
        if(args.length%2!=0)throw new IllegalArgumentException("Arguments must be named pairs");
        var result=new LinkedHashMap<String,String>();
        for(int index=0;index<args.length;index+=2) {
            String key=args[index],value=args[index+1];
            if(!List.of("--input","--output","--configuration","--media-configuration","--metadata","--report").contains(key)
                    || value.isBlank() || result.putIfAbsent(key,value)!=null)throw new IllegalArgumentException("Unknown, duplicate or empty option: "+key);
        }
        return result;
    }
    private static String required(Map<String,String> options,String key) {
        return Objects.requireNonNull(options.get(key),"Missing option "+key);
    }
    private static Optional<Path> optionalPath(Map<String,String> options,String key) {
        return Optional.ofNullable(options.get(key)).map(Path::of);
    }
}
