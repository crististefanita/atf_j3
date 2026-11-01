package atf.speech.tests.suites;

import atf.speech.tests.component.SpeechReferenceAuditComponentTest;
import atf.speech.tests.component.SpeechStudyContractComponentTest;
import atf.testkit.AtfIntegrationTest;
import org.junit.platform.suite.api.*;

@AtfIntegrationTest
@Suite
@SelectClasses({SpeechReferenceAuditComponentTest.class, SpeechStudyContractComponentTest.class})
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class SpeechStudyAuditSuite { }
