package objects;

import java.util.List;

/**
 * Proposal class representing a drone show proposal.
 * This class contains all the details needed for a drone show proposal including
 * identifiers, show details, payment information, and technical specifications.
 */
public class Proposal {
    /**
     * The internal identifier for the proposal
     */
    public int id;
    /**
     * The system-generated proposal identifier
     */
    public Long proposalId;
    /**
     * The unique identifier for the show proposal
     */
    public String showProposalIdentifier;
    /**
     * The title of the proposed show
     */
    public String title;
    /**
     * The location where the show will take place
     */
    public String location;
    /**
     * The planned date for the show
     */
    public String date;
    /**
     * The payment amount for the show
     */
    public double payment;
    /**
     * The duration of the show in minutes
     */
    public double duration;
    /**
     * URL or reference to the video demonstration
     */
    public String video;
    /**
     * The detailed report of the proposal
     */
    public String report;
    /**
     * The number of drones required for the show
     */
    public String numberDrones;
    /**
     * List of drone models to be used in the show
     */
    public List<String> dronesModels;
    /**
     * List of figures to be performed in the show
     */
    public List<String> figures;
    /**
     * The proposal information (Template)
     */
    public String proposalText;

    /**
     * Constructs a new Proposal instance with all necessary details.
     *
     * @param id           The internal identifier
     * @param sID          The system-generated proposal ID
     * @param spIdentifier The show proposal identifier
     * @param title        The title of the show
     * @param location     The location of the show
     * @param date         The planned date
     * @param payment      The payment amount
     * @param duration     The show duration
     * @param video        The video demonstration reference
     * @param report       The detailed report
     * @param nod          The number of drones
     * @param drones       List of drone models
     * @param figures      List of figures to be performed
     */
    public Proposal(int id, Long sID, String spIdentifier, String title, String location, String date, double payment, double duration, String video, String report, int nod, List<String> drones, List<String> figures, String proposalText) {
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
        this.proposalText = proposalText;
    }
}