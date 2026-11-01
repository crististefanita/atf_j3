package atf.speech.sherpa;

import java.io.IOException;
import java.time.Duration;

/** Narrow process seam; test doubles cannot imply acoustic recognition. */
interface WorkerChannel extends AutoCloseable {
    WorkerProtocol.Reply exchange(String type, String sessionId, long firstSample, String pcm) throws IOException;
    Duration readyWall();
    void abort();
    @Override void close() throws IOException;
}
