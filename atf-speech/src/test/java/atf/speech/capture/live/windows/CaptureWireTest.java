package atf.speech.capture.live.windows;

import atf.speech.capture.live.CaptureEndpoint;
import atf.speech.capture.live.CaptureEvidence;
import atf.speech.capture.live.CaptureFailure;
import atf.speech.capture.live.CaptureSettings;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class CaptureWireTest {
    @TempDir Path directory;
    private CaptureSettings settings() { return new CaptureSettings(CaptureSettings.Source.MICROPHONE, "endpoint-音声-é", CaptureSettings.Role.CONSOLE, directory, 2560, 32000, 100, 10000, 10000, 5000); }
    private CaptureEvidence.Device device() { return new CaptureEvidence.Device(new CaptureEndpoint("endpoint-音声-é", "Quoted \"name\" / no device", CaptureSettings.Source.MICROPHONE), "mix", "PCM_S16LE / 16000 Hz / mono", "fixture", 1600, "native", "fixture"); }
    private void protocol(org.junit.jupiter.api.function.Executable action) { assertEquals(CaptureFailure.Kind.PROTOCOL, assertThrows(CaptureFailure.class, action).kind()); }
    @Test void requestRoundTripPreservesExactUnicodeAndBudgets() throws Exception {
        Path file = directory.resolve("request.wire"); CaptureWire.writeRequest(file, settings());
        assertArrayEquals(new byte[]{65,84,70,67,1,1}, Arrays.copyOf(Files.readAllBytes(file),6));
        assertEquals(settings(), CaptureWire.readRequest(file));
    }
    @Test void processSelectorSurvivesProfileAndWireWithoutOpeningADevice() throws Exception {
        var settings = new CaptureSettings(CaptureSettings.Source.SYSTEM_LOOPBACK, "process:1234",
                CaptureSettings.Role.CONSOLE, directory, 2560, 32000, 100, 10000, 10000, 5000);
        Path profile = directory.resolve("process.json");
        new ObjectMapper().writeValue(profile.toFile(), settings);
        var loaded = CaptureSettings.load(profile);
        Path request = directory.resolve("capture-request.wire");
        CaptureWire.writeRequest(request, loaded);
        assertEquals(settings, CaptureWire.readRequest(request));
        assertEquals(1234, loaded.renderProcessId());
    }
    @Test void readyConsumesOnlyItsHeaderAndLeavesEveryPcmByte() throws Exception {
        var expected = new CaptureWorkerMessages.Ready(1, device()); var bytes = new ByteArrayOutputStream();
        bytes.write(CaptureWire.ready(expected)); byte[] tail = {0,65,84,70,67,-1,0}; bytes.write(tail);
        var input = new ByteArrayInputStream(bytes.toByteArray()); assertEquals(expected, CaptureWire.readReady(input)); assertArrayEquals(tail,input.readAllBytes());
    }
    @Test void terminalFactsAndExplicitMissingDeviceRemainDistinct() throws Exception {
        var stats = new CaptureEvidence.Statistics(2,161,161,true,0,160,1,2,161,0,0,0,100);
        var complete = new CaptureWorkerMessages.Receipt(1,"STOPPED",null,"",device(),stats,161,"a".repeat(64),100,10,20);
        Path file=directory.resolve("receipt.wire");CaptureWire.writeReceipt(file,complete);assertEquals(complete,CaptureWire.readReceipt(file));
        var failed=new CaptureWorkerMessages.Receipt(1,"FAILED",CaptureFailure.Kind.PERMISSION,"HRESULT / not started",null,null,0,"",0,0,0);
        CaptureWire.writeReceipt(file,failed);assertEquals(failed,CaptureWire.readReceipt(file));
    }
    @Test void everyTruncationAndTrailingByteRejectsTheRequest() throws Exception {
        Path file=directory.resolve("request.wire");CaptureWire.writeRequest(file,settings());byte[] original=Files.readAllBytes(file);
        for(int length=0;length<original.length;length++){Files.write(file,Arrays.copyOf(original,length));protocol(()->CaptureWire.readRequest(file));}
        Files.write(file,Arrays.copyOf(original,original.length+1));protocol(()->CaptureWire.readRequest(file));
    }
    @Test void foreignMagicVersionAndMessageTypeCannotBecomeReadiness() throws Exception {
        byte[] original=CaptureWire.ready(new CaptureWorkerMessages.Ready(1,device()));
        for(int offset:new int[]{0,4,5}){byte[] bad=original.clone();bad[offset]=99;protocol(()->CaptureWire.readReady(new ByteArrayInputStream(bad)));}
    }
    @Test void oversizedLengthAndMalformedUtf8AreRejectedBeforeBinding() throws Exception {
        for(int length:new int[]{-1,16385,Integer.MAX_VALUE}){
            var bytes=new ByteArrayOutputStream();var out=new DataOutputStream(bytes);out.write(new byte[]{65,84,70,67,1,2});out.writeInt(1);out.writeInt(length);
            protocol(()->CaptureWire.readReady(new ByteArrayInputStream(bytes.toByteArray())));
        }
        var bytes=new ByteArrayOutputStream();var out=new DataOutputStream(bytes);out.write(new byte[]{65,84,70,67,1,2});out.writeInt(1);out.writeInt(1);out.writeByte(255);
        protocol(()->CaptureWire.readReady(new ByteArrayInputStream(bytes.toByteArray())));
    }
    @Test void nonBooleanPresenceAndInvalidUnicodeAreNotCoerced() throws Exception {
        var bytes=new ByteArrayOutputStream();var out=new DataOutputStream(bytes);out.write(new byte[]{65,84,70,67,1,3});out.writeInt(1);
        for(String value:new String[]{"FAILED","DEVICE","fixture"}){byte[] text=value.getBytes(StandardCharsets.UTF_8);out.writeInt(text.length);out.write(text);}
        out.writeByte(2);Path file=directory.resolve("receipt.wire");Files.write(file,bytes.toByteArray());protocol(()->CaptureWire.readReceipt(file));
        var invalid=new CaptureSettings(CaptureSettings.Source.MICROPHONE,"bad-\uD800",CaptureSettings.Role.CONSOLE,directory,160,320,100,1000,1000,1000);
        protocol(()->CaptureWire.writeRequest(directory.resolve("invalid.wire"),invalid));
    }
    @Test void endpointListingKeepsItsJsonContractWithoutLoadingJsonInTheWorker() throws Exception {
        var endpoint = new CaptureEndpoint("id-音声", "quote\" slash\\ tab\t line\n face\uD83D\uDE00", CaptureSettings.Source.MICROPHONE);
        var parsed = CaptureProtocol.mapper().readTree(CaptureWire.endpointListing(java.util.List.of(endpoint)));
        assertEquals(1,parsed.size()); assertEquals(endpoint.id(),parsed.get(0).path("id").asText());
        assertEquals(endpoint.name(),parsed.get(0).path("name").asText()); assertEquals("MICROPHONE",parsed.get(0).path("source").asText());
        assertEquals(0,CaptureProtocol.mapper().readTree(CaptureWire.endpointListing(java.util.List.of())).size());
    }
}
