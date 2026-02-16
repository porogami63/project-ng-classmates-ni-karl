import java.io.Serializable;

// Represents a lost or found item
public class Item implements Serializable {
    private static long nextId = 1L;

    private final long id;
    private final String title;
    private final String description;
    private final String category;
    private final String location;
    private final String date;
    private final String reporterUsername;
    private final String reporterName;
    private final String contactInfo;
    private ItemStatus status;
    private final String imagePath; // path to image file, may be null
    private String resolutionDetails; // details of finder/claimer entered by admin

    public Item(String title,
                String description,
                String category,
                String location,
                String date,
                String reporterUsername,
                String reporterName,
                String contactInfo,
                ItemStatus status,
                String imagePath) {
        this.id = nextId++;
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.date = date;
        this.reporterUsername = reporterUsername;
        this.reporterName = reporterName;
        this.contactInfo = contactInfo;
        this.status = status;
        this.imagePath = imagePath;
        this.resolutionDetails = null;
    }

    public static void setNextId(long id) {
        nextId = id;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public String getDate() {
        return date;
    }

    public String getReporterUsername() {
        return reporterUsername;
    }

    public String getReporterName() {
        return reporterName;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getResolutionDetails() {
        return resolutionDetails;
    }

    public void setResolutionDetails(String resolutionDetails) {
        this.resolutionDetails = resolutionDetails;
    }
}

