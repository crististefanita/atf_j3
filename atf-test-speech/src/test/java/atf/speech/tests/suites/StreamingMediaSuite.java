package atf.speech.tests.suites;

import atf.speech.tests.component.media.StreamingMediaComponentTest;
import atf.speech.tests.e2e.StreamingMediaE2eTest;
import org.junit.platform.suite.api.*;

@Suite
@SelectClasses({StreamingMediaComponentTest.class, StreamingMediaE2eTest.class})
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class StreamingMediaSuite { }
