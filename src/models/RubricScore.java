package models;

import java.io.Serializable;

public class RubricScore implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String rubricName;
    private final int rubricMaxMarks;
    private int awardedMarks;

    public RubricScore(String rubricName, int rubricMaxMarks, int awardedMarks) {
        this.rubricName = rubricName;
        this.rubricMaxMarks = rubricMaxMarks;
        this.awardedMarks = awardedMarks;
    }

    public String getRubricName() { return rubricName; }
    public int getRubricMaxMarks() { return rubricMaxMarks; }
    public int getAwardedMarks() { return awardedMarks; }
    public void setAwardedMarks(int awardedMarks) { this.awardedMarks = awardedMarks; }
}
