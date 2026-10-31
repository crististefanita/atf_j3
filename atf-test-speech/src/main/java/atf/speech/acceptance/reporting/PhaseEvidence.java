package atf.speech.acceptance.reporting;

import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.model.timing.ReportPhaseTiming;
import java.util.List;

/** Renderer-facing checks that have already been evaluated by Test Kit. */
public record PhaseEvidence(String name, List<AtfAssertion> checks, AtfReportStatus status,
                            String diagnostic, ReportPhaseTiming timing) {
    public PhaseEvidence { checks = List.copyOf(checks); }
}
