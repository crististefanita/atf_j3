package atf.speech.governance;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

/** Script fixtures never enable ETW, read a host log, open a device or change execution policy. */
@AtfUnitTest
@EnabledOnOs(OS.WINDOWS)
class SpeechDiagnosticScriptsTest {
    @TempDir Path temporary;
    private static Path root() {
        Path path=Path.of("").toAbsolutePath();
        while (path!=null && !Files.exists(path.resolve("atf-speech/pom.xml"))) path=path.getParent();
        return Objects.requireNonNull(path,"J3 workspace root");
    }
    private void execute(List<String> command, String label) throws Exception {
        Path log=temporary.resolve(label+".log");
        var process=new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            assertTrue(process.waitFor(60,TimeUnit.SECONDS),"Owned script check timed out: "+log);
            assertEquals(0,process.exitValue(),()-> {
                try { return Files.readString(log); } catch (Exception failure) { return failure.toString(); }
            });
        } finally {
            if (process.isAlive()) { process.descendants().forEach(ProcessHandle::destroyForcibly); process.destroyForcibly(); process.waitFor(5,TimeUnit.SECONDS); }
        }
    }
    @Test void windowsPowerShell51ParsesScriptsWithoutExecutingThem() throws Exception {
        Path executable=Path.of(System.getenv("WINDIR"),"System32/WindowsPowerShell/v1.0/powershell.exe");
        String path=root().resolve("tools/speech/diagnostics").toString().replace("'","''");
        String command="$ErrorActionPreference='Stop'; $files=@(Get-ChildItem -LiteralPath '"+path+"' -File | Where-Object {$_.Extension -in @('.ps1','.psm1')}); "
                +"if ($files.Count -ne 4) {throw 'Missing diagnostic scripts'}; foreach ($file in $files) {$tokens=$null;$errors=$null; "
                +"$null=[System.Management.Automation.Language.Parser]::ParseFile($file.FullName,[ref]$tokens,[ref]$errors); if ($errors.Count) {throw ($errors | Out-String)}}";
        execute(List.of(executable.toString(),"-NoProfile","-NonInteractive","-Command",command),"parser-51");
    }
    @Test
    @EnabledIfSystemProperty(named="atf.speech.diagnostics.powershell",matches=".+")
    void explicitAllowedPowerShellExecutesOnlyControlledHostAndGuestFixtures() throws Exception {
        Path executable=Path.of(System.getProperty("atf.speech.diagnostics.powershell")).toAbsolutePath();
        assertTrue(Files.isRegularFile(executable),"Explicit installed PowerShell executable");
        execute(List.of(executable.toString(),"-NoProfile","-NonInteractive","-File",root().resolve("atf-tests/src/test/powershell/SpeechDiagnostics.Contract.Tests.ps1").toString(),
                "-RepositoryRoot",root().toString(),"-WorkDirectory",temporary.toString()),"contracts");
        String output=Files.readString(temporary.resolve("contracts.log"));
        assertTrue(output.contains("ATF_DIAGNOSTIC_CONTRACT_CHECKS="));
        output.lines().filter(line->line.startsWith("ATF_DIAGNOSTIC_CONTRACT_CHECKS=")).forEach(System.out::println);
    }
}
