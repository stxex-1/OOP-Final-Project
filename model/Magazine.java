package model;

public class Magazine extends LibraryItem {
    private int issueNumber;

    public Magazine(int id, String title, int issueNumber) {
        super(id, title);
        this.issueNumber = issueNumber;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        this.issueNumber = issueNumber;
    }

    @Override
    public void printInfo() {
        System.out.printf("Magazine | ID: %d | %s (Issue #%d)%n",
                id, title, issueNumber);
    }

    @Override
    public String toFileLine() {
        return String.format("MAGAZINE|%d|%s|%d", id, title, issueNumber);
    }

    public static Magazine fromFileLine(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 4 || !parts[0].equals("MAGAZINE")) {
            throw new IllegalArgumentException("Invalid magazine line: " + line);
        }
        int id = Integer.parseInt(parts[1]);
        String title = parts[2];
        int issue = Integer.parseInt(parts[3]);
        return new Magazine(id, title, issue);
    }
}