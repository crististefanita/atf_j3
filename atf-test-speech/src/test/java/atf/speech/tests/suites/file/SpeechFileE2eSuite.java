package atf.speech.tests.suites.file;

import atf.speech.tests.e2e.SpeechFileE2eTest;
import atf.testkit.AtfIntegrationTest;
import org.junit.platform.suite.api.*;

@AtfIntegrationTest
@Suite
@SelectClasses(SpeechFileE2eTest.class)
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class SpeechFileE2eSuite { }

