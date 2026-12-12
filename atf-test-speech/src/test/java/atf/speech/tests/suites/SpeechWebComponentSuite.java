package atf.speech.tests.suites;

import atf.speech.web.SpeechWebComponentTest;
import atf.speech.tests.component.evidence.CaptionReferenceComponentTest;
import atf.testkit.AtfIntegrationTest;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@AtfIntegrationTest
@Suite
@SelectClasses({SpeechWebComponentTest.class, CaptionReferenceComponentTest.class})
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class SpeechWebComponentSuite { }
