package atf.speech.tests.support;

import atf.testkit.AtfE2eTest;
import atf.testkit.reporting.AtfReportPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.annotation.*;

@AtfE2eTest
@AtfReportPath
@Tag("speech-sherpa")
@EnabledIfSystemProperty(named = "atf.speech.sherpa", matches = "true")
@ExtendWith(SpeechComponentExtension.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface SherpaNativeTest { }
