package atf.speech.tests.suites.capture;

import atf.speech.tests.component.capture.LiveMicrophoneFlowComponentTest;
import atf.speech.tests.component.capture.LongLiveCaptureComponentTest;
import atf.speech.tests.component.capture.DeviceCaptureComponentTest;
import atf.speech.tests.component.capture.LiveCaptureContractComponentTest;
import atf.speech.tests.component.*;
import atf.speech.tests.e2e.capture.LiveCaptureE2eTest;
import atf.speech.tests.e2e.capture.LoopbackSpeechE2eTest;
import atf.speech.tests.e2e.capture.MicrophoneSpeechE2eTest;
import org.junit.platform.suite.api.*;

@Suite
@SelectClasses({LiveCaptureContractComponentTest.class, LiveMicrophoneFlowComponentTest.class, LongLiveCaptureComponentTest.class,
        DeviceCaptureComponentTest.class, LiveCaptureE2eTest.class, LoopbackSpeechE2eTest.class, MicrophoneSpeechE2eTest.class})
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class LiveCaptureSuite { }
