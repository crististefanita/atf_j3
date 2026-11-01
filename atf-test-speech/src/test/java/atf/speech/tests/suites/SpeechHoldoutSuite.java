package atf.speech.tests.suites;

import atf.speech.tests.component.SpeechHoldoutComponentTest;
import atf.speech.tests.component.SpeechHoldoutPacingComponentTest;
import atf.speech.tests.e2e.SpeechHoldoutE2eTest;
import atf.testkit.AtfIntegrationTest;
import org.junit.platform.suite.api.*;

@AtfIntegrationTest
@Suite
@SelectClasses({SpeechHoldoutComponentTest.class, SpeechHoldoutPacingComponentTest.class, SpeechHoldoutE2eTest.class})
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class SpeechHoldoutSuite { }
