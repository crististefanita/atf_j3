package atf.speech.tests.support;

import atf.testkit.AtfComponentTest;
import atf.testkit.reporting.AtfReportPath;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.annotation.*;

@AtfComponentTest
@AtfReportPath
@ExtendWith(SpeechComponentExtension.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface SpeechComponentTest {
    String source() default "TEST_FIXTURE / pure Java evaluation; no ASR model executed";
}
