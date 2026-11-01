package atf.speech.operation;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class SpeechOutputPlanTest {
    @TempDir Path directory;
    @Test void defaultTextLivesBesideSourceAndPreservesUnicodeAndSpaces() {
        assertEquals(directory.resolve("audio cu spații 音声.txt"),SpeechOutputPlan.defaultTranscript(directory.resolve("audio cu spații 音声.mp4")));
    }
    @Test void existingOutputOrInputCannotBeOverwrittenEvenOnSecondPublication() throws Exception {
        Path input=Files.writeString(directory.resolve("input.wav"),"original"),output=directory.resolve("input.txt");
        var plan=new SpeechOutputPlan(output,Optional.empty(),Optional.empty());plan.verify(input);
        SpeechOutputPlan.publish(output,"first");
        assertThrows(java.io.IOException.class,()->plan.verify(input));
        assertThrows(java.io.IOException.class,()->SpeechOutputPlan.publish(output,"second"));assertEquals("first",Files.readString(output));
        assertThrows(java.io.IOException.class,()->new SpeechOutputPlan(input,Optional.empty(),Optional.empty()).verify(input));
    }
    @Test void collisionsAndMissingParentsFailBeforeRecognition() {
        Path output=directory.resolve("result.txt");
        assertThrows(java.io.IOException.class,()->new SpeechOutputPlan(output,Optional.of(output),Optional.empty()).verify(directory.resolve("source.wav")));
        assertThrows(java.io.IOException.class,()->new SpeechOutputPlan(directory.resolve("missing/result.txt"),Optional.empty(),Optional.empty()).verify(directory.resolve("source.wav")));
    }
    @Test void optionsRejectUnknownDuplicateMissingOrEmptyValues() {
        assertThrows(IllegalArgumentException.class,()->SpeechTranscriptionCommand.options(new String[]{"--input"}));
        assertThrows(IllegalArgumentException.class,()->SpeechTranscriptionCommand.options(new String[]{"--cloud","on"}));
        assertThrows(IllegalArgumentException.class,()->SpeechTranscriptionCommand.options(new String[]{"--input","a","--input","b"}));
        assertThrows(IllegalArgumentException.class,()->SpeechTranscriptionCommand.options(new String[]{"--input",""}));
    }
    @Test void utf8RequestPreservesUnicodeIndependentlyOfTheWindowsLauncherCodePage() throws Exception {
        String input=directory.resolve("audio cu spații 音声.mp4").toString();
        Path file=directory.resolve("request.json");
        var mapper=new com.fasterxml.jackson.databind.ObjectMapper();
        Files.writeString(file,mapper.writeValueAsString(Map.of("schemaVersion",1,"options",Map.of("--input",input))));
        assertEquals(input,SpeechTranscriptionCommand.loadOptions(new String[]{"--request",file.toString()}).get("--input"));
        var tree=(com.fasterxml.jackson.databind.node.ObjectNode)mapper.readTree(file.toFile());
        tree.put("unknown",true);Files.writeString(file,tree.toString());
        assertThrows(java.io.IOException.class,()->SpeechTranscriptionCommand.loadOptions(new String[]{"--request",file.toString()}));
        Files.writeString(file,"");
        assertThrows(java.io.IOException.class,()->SpeechTranscriptionCommand.loadOptions(new String[]{"--request",file.toString()}));
    }
    @Test void standaloneConsoleEmitsUtf8EvenWithALegacyDefaultCharset() throws Exception {
        Path request=directory.resolve("console-request.json");
        Files.writeString(request,new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(
                Map.of("schemaVersion",1,"options",Map.of("--opțiune-音声","unsupported"))));
        Path javaExecutable=Path.of(System.getProperty("java.home"),"bin",System.getProperty("os.name").startsWith("Windows")?"java.exe":"java");
        var result=new atf.speech.process.BoundedProcess().run(List.of(javaExecutable.toString(),"-Xmx64m","-XX:+UseSerialGC","-XX:ActiveProcessorCount=1","-Dfile.encoding=windows-1252",
                "-cp",System.getProperty("java.class.path"),SpeechTranscriptionCommand.class.getName(),"--request",request.toString()),
                directory,java.time.Duration.ofSeconds(10),65536);
        assertEquals(2,result.exit());
        assertTrue(result.stderr().contains("--opțiune-音声"),result.stderr());
    }
}
