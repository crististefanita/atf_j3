package atf.speech.tests.suites;

import atf.speech.tests.component.SpeechBootstrapComponentTest;
import atf.testkit.AtfIntegrationTest;
import org.junit.platform.suite.api.*;

@AtfIntegrationTest
@Suite
@SelectClasses(SpeechBootstrapComponentTest.class)
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class SpeechBootstrapComponentSuite { }
