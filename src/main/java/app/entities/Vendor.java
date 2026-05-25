package app.entities;

public class Vendor {
    private int rowNumber;
    private String name;
    private String description;
    private String websiteUrl;
    private String email;

    public Vendor(int rowNumber, String name, String description, String websiteUrl, String email) {
        this.rowNumber = rowNumber;
        this.name = name;
        this.description = description;
        this.websiteUrl = websiteUrl;
        this.email = email;
    }

    public int getRowNumber() { return rowNumber; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getWebsiteUrl() { return websiteUrl; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return "Vendor{rowNumber=" + rowNumber + ", name='" + name + "', email='" + email + "', websiteUrl='" + websiteUrl + "'}";
    }
}