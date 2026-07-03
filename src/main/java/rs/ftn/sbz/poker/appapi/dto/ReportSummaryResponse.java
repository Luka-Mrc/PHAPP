package rs.ftn.sbz.poker.appapi.dto;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class ReportSummaryResponse {
    public String sessionId;
    public long totalRuns;
    public long adviceRuns;
    public long profileRuns;
    public long alertRuns;
    public Instant lastRunAt;
    public Map<String, Long> recommendations = new LinkedHashMap<>();
    public Map<String, Long> alerts = new LinkedHashMap<>();
    public Set<String> players = new TreeSet<>();
}
