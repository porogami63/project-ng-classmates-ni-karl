import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Represents a comment that a user leaves on an item
public class ItemComment implements Serializable {
    private final long itemId;
    private final String commenterUsername;
    private final String commenterName;
    private final String message;
    private final String timestamp; // stored as formatted string for simplicity
    private final String imagePath; // optional path to an image attached to the comment

    // New constructor with optional image path
    public ItemComment(long itemId, String commenterUsername, String commenterName, String message, String imagePath) {
        this.itemId = itemId;
        this.commenterUsername = commenterUsername;
        this.commenterName = commenterName;
        this.message = message;
        this.imagePath = imagePath;
        this.timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    // Backwards-compatible constructor for comments without image
    public ItemComment(long itemId, String commenterUsername, String commenterName, String message) {
        this(itemId, commenterUsername, commenterName, message, null);
    }

    public long getItemId() {
        return itemId;
    }

    public String getCommenterUsername() {
        return commenterUsername;
    }

    public String getCommenterName() {
        return commenterName;
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getImagePath() {
        return imagePath;
    }
}

