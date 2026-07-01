package rs.ftn.sbz.poker.api.dto;

import java.util.List;

import rs.ftn.sbz.poker.event.CoolerAlert;
import rs.ftn.sbz.poker.event.HeaterAlert;
import rs.ftn.sbz.poker.event.OpponentStyleShift;
import rs.ftn.sbz.poker.event.SuspiciousBehaviorAlert;
import rs.ftn.sbz.poker.event.TiltAlert;
import rs.ftn.sbz.poker.model.BluffFrequencyAnomaly;

public class AlertResponse {
    public List<TiltAlert> tiltAlerts;
    public List<HeaterAlert> heaterAlerts;
    public List<CoolerAlert> coolerAlerts;
    public List<SuspiciousBehaviorAlert> suspiciousBehaviorAlerts;
    public List<OpponentStyleShift> opponentStyleShifts;
    public List<BluffFrequencyAnomaly> bluffFrequencyAnomalies;
}
