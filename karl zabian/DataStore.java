import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

// Simple file-based persistence using Java serialization
public class DataStore {
    private static final String DATA_FILE = "lost_and_found_data.ser";
    private static final String IMAGE_DIR = "images";

    private static List<User> users = new ArrayList<>();
    private static List<Item> items = new ArrayList<>();
    private static List<ItemComment> comments = new ArrayList<>();

    @SuppressWarnings("unchecked")
    public static void init() {
        ensureImageDirectory();
        File f = new File(DATA_FILE);
        if (!f.exists()) {
            users = new ArrayList<>();
            items = new ArrayList<>();
            comments = new ArrayList<>();
            save();
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            users = (List<User>) ois.readObject();
            items = (List<Item>) ois.readObject();
            // Older data files may not have comments saved yet
            try {
                Object third = ois.readObject();
                if (third instanceof List) {
                    comments = (List<ItemComment>) third;
                } else {
                    comments = new ArrayList<>();
                }
            } catch (EOFException eof) {
                comments = new ArrayList<>();
            }
            long maxId = items.stream().mapToLong(Item::getId).max().orElse(0L);
            Item.setNextId(maxId + 1);
        } catch (Exception e) {
            e.printStackTrace();
            users = new ArrayList<>();
            items = new ArrayList<>();
            comments = new ArrayList<>();
        }
    }

    private static void ensureImageDirectory() {
        File imgDir = new File(IMAGE_DIR);
        if (!imgDir.exists()) {
            imgDir.mkdirs();
        }
    }

    public static void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(users);
            oos.writeObject(items);
            oos.writeObject(comments);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Ensure there is at least one admin
    public static void ensureDefaultAdmin() {
        boolean hasAdmin = users.stream().anyMatch(u -> u.getRole() == Role.ADMIN);
        if (!hasAdmin) {
            users.add(new User("admin", "admin123", "System Administrator", Role.ADMIN));
            save();
        }
    }

    public static List<User> getUsers() {
        return users;
    }

    public static List<Item> getItems() {
        return items;
    }

    public static List<ItemComment> getComments() {
        return comments;
    }

    public static void addUser(User u) {
        users.add(u);
        save();
    }

    public static void addItem(Item i) {
        items.add(i);
        save();
    }

    public static void addComment(ItemComment c) {
        comments.add(c);
        save();
    }

    public static void removeItem(Item i) {
        items.remove(i);
        save();
    }

    public static User findUserByUsername(String username) {
        return users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }

    public static List<ItemComment> getCommentsForItem(long itemId) {
        List<ItemComment> result = new ArrayList<>();
        for (ItemComment c : comments) {
            if (c.getItemId() == itemId) {
                result.add(c);
            }
        }
        return result;
    }

    public static String copyImageToLocal(File chosenFile) {
        try {
            if (chosenFile == null) return null;
            ensureImageDirectory();
            Path source = chosenFile.toPath();
            String fileName = System.currentTimeMillis() + "_" + chosenFile.getName();
            Path target = Paths.get(IMAGE_DIR, fileName);
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ----- Export helpers -----

    private static void writeCsvLine(PrintWriter pw, String... cols) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) sb.append(',');
            String value = cols[i] == null ? "" : cols[i];
            // escape quotes by doubling them, and wrap with quotes
            value = value.replace("\"", "\"\"");
            sb.append('"').append(value).append('"');
        }
        pw.println(sb);
    }

    public static boolean exportItemsToCsv(File target) {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(target), "UTF-8"))) {
            writeCsvLine(pw,
                    "ID", "Title", "Status", "Category", "Description",
                    "Location", "Date", "ReporterUsername", "ReporterName",
                    "ContactInfo", "ImagePath", "ResolutionDetails");
            for (Item i : items) {
                writeCsvLine(pw,
                        String.valueOf(i.getId()),
                        i.getTitle(),
                        String.valueOf(i.getStatus()),
                        i.getCategory(),
                        i.getDescription(),
                        i.getLocation(),
                        // prefix with apostrophe so Excel treats as text
                        i.getDate() == null ? "" : "'" + i.getDate(),
                        i.getReporterUsername(),
                        i.getReporterName(),
                        i.getContactInfo(),
                        i.getImagePath(),
                        i.getResolutionDetails());
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportUsersToCsv(File target) {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(target), "UTF-8"))) {
            writeCsvLine(pw,
                    "Username", "FullName", "Role",
                    "Address", "StudentNumber", "Grade",
                    "Section", "Strand", "ProfileImagePath");
            for (User u : users) {
                writeCsvLine(pw,
                        u.getUsername(),
                        u.getFullName(),
                        String.valueOf(u.getRole()),
                        u.getAddress(),
                        u.getStudentNumber(),
                        u.getGrade(),
                        u.getSection(),
                        u.getStrand(),
                        u.getProfileImagePath());
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportCommentsToCsv(File target) {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(target), "UTF-8"))) {
            writeCsvLine(pw, "ItemId", "CommenterUsername", "CommenterName", "Message", "Timestamp", "ImagePath");
            for (ItemComment c : comments) {
                writeCsvLine(pw,
                        String.valueOf(c.getItemId()),
                        c.getCommenterUsername(),
                        c.getCommenterName(),
                        c.getMessage(),
                        c.getTimestamp(),
                        c.getImagePath());
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}

