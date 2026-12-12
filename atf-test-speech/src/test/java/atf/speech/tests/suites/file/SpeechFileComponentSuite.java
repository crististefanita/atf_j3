package atf.speech.tests.suites.file;

import atf.speech.tests.component.media.PcmFileComponentTest;
import atf.speech.tests.component.media.CanonicalPreparationComponentTest;
import atf.speech.tests.component.SpeechBootstrapComponentTest;
import atf.testkit.AtfIntegrationTest;
import org.junit.platform.suite.api.*;

@AtfIntegrationTest
@Suite
@SelectClasses({PcmFileComponentTest.class, SpeechBootstrapComponentTest.class, CanonicalPreparationComponentTest.class})
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class SpeechFileComponentSuite { }

