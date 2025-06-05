package objects;

import java.util.List;

public class Proposal {
    public int id;
    public Long proposalId;
    public String showProposalIdentifier;
    public String title;
    public String location;
    public String date;
    public double payment;
    public double duration;
    public String video;
    public String report;
    public String numberDrones;
    public List<String> dronesModels;
    public List<String> figures;

    public Proposal(int id, Long sID, String spIdentifier, String title, String location, String date, double payment, double duration, String video, String report, int nod, List<String> drones, List<String> figures) {
        this.id = id;
        this.proposalId = sID;
        this.showProposalIdentifier = spIdentifier;
        this.title = title;
        this.location = location;
        this.date = date;
        this.payment = payment;
        this.duration = duration;
        this.video = video;
        this.report = report;
        this.numberDrones = String.valueOf(nod);
        this.dronesModels = drones;
        this.figures = figures;
    }
}