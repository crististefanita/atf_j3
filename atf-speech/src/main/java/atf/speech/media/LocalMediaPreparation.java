package atf.speech.media;

import atf.speech.*;
import atf.speech.audio.PcmWaveFile;
import atf.speech.process.BoundedProcess;
import atf.speech.whisper.WhisperSettings;
import java.nio.file.*;
import java.io.IOException;
import java.time.Duration;
import java.util.*;

/** File-only conversion, no implicit clipping or network media; first audio track is explicit. */
public final class LocalMediaPreparation {
    private final WhisperSettings speech;
    private final Optional<FfmpegSettings> media;
    public LocalMediaPreparation(WhisperSettings speech, Optional<FfmpegSettings> media) {
        this.speech=Objects.requireNonNull(speech); this.media=Objects.requireNonNull(media);
    }
    public PreparedAudio prepare(Path file) throws IOException {
        Path input=file.toAbsolutePath().normalize();
        if(!Files.isRegularFile(input,LinkOption.NOFOLLOW_LINKS)) throw new SpeechFailure(SpeechFailure.Kind.AUDIO,"Local input file is missing");
        String extension=input.getFileName().toString().toLowerCase(Locale.ROOT);
        String format=extension.endsWith(".mp4")?"mov":extension.endsWith(".mp3")?"mp3":extension.endsWith(".wav")?"wav":"";
        if(format.isEmpty()) throw new SpeechFailure(SpeechFailure.Kind.AUDIO,"Supported input extensions: WAV, MP3, MP4");
        if(format.equals("wav")) {
            try { var audio=PcmWaveFile.inspect(input,speech.maxAudioBytes(),Duration.ofSeconds(speech.maxAudioSeconds()));
                return new PreparedAudio(input,audio.sha256(),input,audio.sha256(),Map.of("mode","canonical WAV / no transformation")); }
            catch(SpeechFailure unsupported) { if(media.isEmpty()) throw unsupported; }
        }
        FfmpegSettings profile=media.orElseThrow(()->new SpeechFailure(SpeechFailure.Kind.CONFIGURATION,"MP3/MP4 or non-canonical WAV requires an explicit media profile"));
        if(Files.size(input)>profile.maximumInputBytes()) throw new SpeechFailure(SpeechFailure.Kind.AUDIO,"Media input exceeds byte budget");
        if(!Files.isRegularFile(profile.executable(),LinkOption.NOFOLLOW_LINKS)
                || !PcmWaveFile.sha256(profile.executable()).equalsIgnoreCase(profile.sha256())) throw new SpeechFailure(SpeechFailure.Kind.PROVENANCE,"FFmpeg executable hash mismatch");
        Files.createDirectories(speech.workDirectory());
        Path run=Files.createTempDirectory(speech.workDirectory(),"media-");
        try { return convert(input,format,profile,run); }
        catch(IOException failure) {
            try {Files.writeString(run.resolve("failure.txt"),failure.toString());}catch(IOException diagnostic){failure.addSuppressed(diagnostic);}
            throw new SpeechFailure(failure instanceof SpeechFailure typed?typed.kind():SpeechFailure.Kind.IO,
                    "Media preparation failed; artifacts: "+run,failure,run);
        }
    }
    private PreparedAudio convert(Path input,String format,FfmpegSettings profile,Path run) throws IOException {
        long start=System.nanoTime(),deadline=start+Duration.ofSeconds(profile.timeoutSeconds()).toNanos();
        String originalHash=PcmWaveFile.sha256(input);
        Path captured=run.resolve("source."+(format.equals("mov")?"mp4":format));
        try(var in=Files.newInputStream(input);var out=Files.newOutputStream(captured)) {
            long copied=0;byte[] buffer=new byte[65536];
            for(int count;(count=in.read(buffer))>=0;){copied+=count;if(copied>profile.maximumInputBytes())throw new SpeechFailure(SpeechFailure.Kind.AUDIO,"Media input grew beyond byte budget");out.write(buffer,0,count);}
        }
        if(!PcmWaveFile.sha256(captured).equals(originalHash)) throw new SpeechFailure(SpeechFailure.Kind.AUDIO,"Source changed during capture");
        var process=new BoundedProcess();
        var version=process.run(List.of(profile.executable().toString(),"-version"),profile.executable().getParent(),remaining(deadline),65536);
        if(version.exit()!=0 || !version.stdout().startsWith("ffmpeg version "+profile.version()+"-"))throw new SpeechFailure(SpeechFailure.Kind.PROVENANCE,"FFmpeg version does not match the media profile");
        Path output=run.resolve("canonical.wav");
        List<String> command=List.of(profile.executable().toString(),"-nostdin","-hide_banner","-loglevel","error",
                "-protocol_whitelist","file,pipe","-f",format,"-i",captured.toString(),"-map","0:a:0","-vn","-sn","-dn",
                "-ac","1","-ar","16000","-c:a","pcm_s16le","-map_metadata","-1","-f","wav",output.toString());
        Files.writeString(run.resolve("arguments.json"),new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(command));
        var converted=process.run(command,profile.executable().getParent(),remaining(deadline),1048576,output,speech.maxAudioBytes());
        Files.writeString(run.resolve("conversion.stderr.log"),converted.stderr());
        Files.writeString(run.resolve("version.stdout.log"),version.stdout());
        if(converted.exit()!=0)throw new SpeechFailure(SpeechFailure.Kind.PROCESS_EXIT,"FFmpeg failed or the input has no usable first audio track");
        var canonical=PcmWaveFile.inspect(output,speech.maxAudioBytes(),Duration.ofSeconds(speech.maxAudioSeconds()));
        var evidence=new LinkedHashMap<String,String>();
        evidence.put("mode","FFmpeg / first audio track / PCM16 mono 16000 Hz / no clipping");
        evidence.put("source format",format);evidence.put("ffmpeg version",profile.version());evidence.put("ffmpeg SHA-256",profile.sha256());
        evidence.put("source SHA-256",originalHash);evidence.put("canonical SHA-256",canonical.sha256());
        evidence.put("conversion process wall",converted.elapsed().toString());evidence.put("preparation total wall",Duration.ofNanos(System.nanoTime()-start).toString());
        evidence.put("artifacts",run.toString());
        Files.writeString(run.resolve("conversion.json"),new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(
                Map.of("schemaVersion",1,"original",input.toString(),"canonical",output.toString(),"evidence",evidence,"arguments",command)));
        remaining(deadline);
        return new PreparedAudio(input,originalHash,output,canonical.sha256(),evidence);
    }
    private static Duration remaining(long deadline) throws SpeechFailure {
        long value=deadline-System.nanoTime();if(value<=0)throw new SpeechFailure(SpeechFailure.Kind.TIMEOUT,"Media preparation deadline expired");return Duration.ofNanos(value);
    }
}
