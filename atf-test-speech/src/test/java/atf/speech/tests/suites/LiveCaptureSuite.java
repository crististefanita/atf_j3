package atf.speech.tests.suites;

import atf.speech.tests.component.*;
import atf.speech.tests.e2e.LiveCaptureE2eTest;
import atf.speech.tests.e2e.LoopbackSpeechE2eTest;
import atf.speech.tests.e2e.MicrophoneSpeechE2eTest;
import org.junit.platform.suite.api.*;

@Suite
@SelectClasses({LiveCaptureContractComponentTest.class, DeviceCaptureComponentTest.class, LiveCaptureE2eTest.class, LoopbackSpeechE2eTest.class, MicrophoneSpeechE2eTest.class})
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class LiveCaptureSuite { }
