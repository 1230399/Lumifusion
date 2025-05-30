package objects;

public class Proposal {
    int id;
    public String pID;
    public String title;
    public String location;
    public String date;
    public String payment;
    public String notes;

    public Proposal(int id, String pID, String title, String location, String date, double payment, double notes) {
        this.id = id;
        this.pID = pID;
        this.title = title;
        this.location = location;
        this.date = date;
        this.payment = String.valueOf(payment);
        this.notes = String.valueOf(notes);
    }
}