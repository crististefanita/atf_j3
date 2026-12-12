package atf.speech.tests.suites;

import atf.speech.tests.component.corpus.FilmDialogueCorpusComponentTest;
import atf.speech.tests.component.corpus.CosmosDialogueCorpusComponentTest;
import atf.speech.tests.component.corpus.ElephantsDreamDialogueCorpusComponentTest;
import atf.speech.tests.component.corpus.SintelFullDialogueCorpusComponentTest;
import atf.speech.tests.component.corpus.SpriteFrightDialogueCorpusComponentTest;
import atf.testkit.AtfIntegrationTest;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@AtfIntegrationTest
@Suite
@SelectClasses({FilmDialogueCorpusComponentTest.class, CosmosDialogueCorpusComponentTest.class,
        ElephantsDreamDialogueCorpusComponentTest.class, SintelFullDialogueCorpusComponentTest.class,
        SpriteFrightDialogueCorpusComponentTest.class})
@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")
@ConfigurationParameter(key = "junit.jupiter.execution.parallel.enabled", value = "false")
public class FilmDialogueComponentSuite { }
