package atf.speech.tests.suites;

import atf.speech.tests.component.PcmFileComponentTest;
import atf.speech.tests.component.CanonicalPreparationComponentTest;
import atf.speech.tests.component.SpeechBootstrapComponentTest;
import atf.testkit.AtfIntegrationTest;
import org.junit.platform.suite.api.*;

@AtfIntegrationTest
@Suite
@SelectClasses({PcmFileComponentTest.class, SpeechBootstrapComponentTest.class, CanonicalPreparationComponentTest.class})
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class SpeechFileComponentSuite { }

