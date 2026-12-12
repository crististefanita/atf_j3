package atf.speech.tests.suites;

import atf.speech.tests.component.corpus.LibriSpeechCorpusComponentTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({LibriSpeechCorpusComponentTest.class})
public class LibriSpeechComponentSuite { }
