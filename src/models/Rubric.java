package models;

import java.io.Serializable;

public class Rubric implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int maxMarks;

    public Rubric(String name, int maxMarks) {
        this.name = name;
        this.maxMarks = maxMarks;
    }

    public String getName() { return name; }
    public int getMaxMarks() { return maxMarks; }
}
