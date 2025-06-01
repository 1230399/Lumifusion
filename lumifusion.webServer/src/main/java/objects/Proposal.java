package objects;

public class Proposal {
    public int id;
    public String pID;
    public String title;
    public String location;
    public String date;
    public double payment;
    public double duration;
    public String video;
    public String report;

    public Proposal(int id, String pID, String title, String location, String date, double payment, double duration, String video, String report) {
        this.id = id;
        this.pID = pID;
        this.title = title;
        this.location = location;
        this.date = date;
        this.payment = payment;
        this.duration = duration;
        this.video = video;
        this.report = report;
    }
}