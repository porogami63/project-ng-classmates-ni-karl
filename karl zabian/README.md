## Rizal High School – Lost and Found System

Swing-based desktop application to manage lost and found items for students and administrators at Rizal High School.

---

### Main Features

- **Student accounts**
  - Registration with profile details (address, student number, grade, section, strand, optional profile picture).
  - Login screen with school logo and clear prompts.
- **Lost / Found item reporting**
  - Students can submit items with:
    - Title, description, category, location, date (via date picker), contact info, LOST/FOUND status, optional image.
  - Each student can see **“My Reported Items”** with search + date sorting.
- **Admin dashboard**
  - View all items with filters:
    - Status filter (ALL / LOST / FOUND / CLAIMED).
    - Search box and date order (Newest first / Oldest first).
  - Color-coded rows:
    - LOST: light red, FOUND: light green, CLAIMED: light blue.
  - Actions per item:
    - Mark as **Found** (with prompt for finder details).
    - Mark as **Claimed** (with prompt for claimer details).
    - Delete item.
    - Open detailed item window.
    - Export item image.
  - Registered users list.
  - Export buttons:
    - Items (CSV, including resolution details).
    - Users (CSV, including profile data).
    - Comments (CSV, including image paths).
- **Comments with images**
  - Students can browse all non-claimed items and:
    - Add comments (with optional attached image).
    - See existing comments and attached images.
  - Admins see the same comments and images in the detailed item view.
- **Persistence**
  - All data is stored in `lost_and_found_data.ser`.
  - All images live in the `images` folder.
  - Data is automatically loaded on startup (`DataStore.init()`).

---

### Key Classes and Responsibilities

- `LostAndFoundSystem`  
  Main `JFrame`. Sets up the `CardLayout` and switches between:
  - `LoginPanel` (login),
  - `RegisterPanel` (student registration),
  - `UserPanel` (student dashboard),
  - `AdminPanel` (admin dashboard).

- `LoginPanel`  
  - Simple login form plus a **“Create Student Account”** button leading to `RegisterPanel`.
  - Validates credentials using `DataStore.findUserByUsername(...)`.

- `RegisterPanel`  
  - Full student registration form: username, password, full name, address, student number, grade, section, strand, profile picture.
  - Creates a `User` with extended profile fields and saves it via `DataStore.addUser(...)`.

- `UserPanel`  
  - Left side: form to report a lost/found item (with date picker and image upload).
  - Right side: **My Reported Items** table with search and date sort.
  - Uses `DataStore.addItem(...)` and `DataStore.getItems()` filtered by current user.

- `StudentItemViewFrame`  
  - Standalone window to browse all non-claimed items.
  - Shows:
    - Items table with search + date sort.
    - Selected item details + item image.
    - Comments list for the item.
    - Comment image preview for the selected comment.
  - Creates `ItemComment` objects for each comment and saves via `DataStore.addComment(...)`.

- `AdminPanel`  
  - Central place for admins to:
    - Filter, search, sort and manage items.
    - See item details and quick image preview.
    - Mark items as FOUND or CLAIMED with additional resolution details.
    - Manage users and export CSV reports.

- `AdminItemDetailsFrame`  
  - Shows full item details (including reporter profile and resolution details).
  - Displays item image and a list of all comments plus comment image preview.

- `DataStore`  
  - Handles all persistence:
    - Loads and saves `users`, `items`, `comments` using Java serialization.
    - Ensures the image directory exists and copies uploaded images there.
    - Ensures a default admin user.
    - Provides CSV export helpers for items, users and comments.

- `User`  
  - Holds login and profile details:
    - Username, password, full name, role (ADMIN / USER).
    - Address, student number, grade, section, strand.
    - Profile image path.

- `Item`  
  - Represents a lost/found record:
    - ID, title, description, category, location, date.
    - Reporter username/name, contact info.
    - Status (`ItemStatus`), main item image path.
    - `resolutionDetails` (who found or claimed it, recorded by admin).

- `ItemComment`  
  - Represents a comment on an item:
    - Item ID, commenter username/name, message, timestamp.
    - Optional `imagePath` for comment image.

---

### Example Code Snippets (Explained)

#### 1. Persisting all data to disk

The `DataStore.save()` method writes all users, items and comments to `lost_and_found_data.ser`:

```java
public static void save() {
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
        oos.writeObject(users);
        oos.writeObject(items);
        oos.writeObject(comments);
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

- Uses Java serialization (`ObjectOutputStream`).
- Keeps everything in a single file so setup is simple (no external database).

#### 2. Attaching and storing images

Whenever a user picks an image (for an item or a comment), `DataStore.copyImageToLocal(...)` is used:

```java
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
```

- Ensures images are stored inside the `images` folder with unique names.
- Returns the relative path, which is saved into `Item` or `ItemComment` and later used to reload the image.

#### 3. Admin’s “Found / Claimed” resolution flow

When an admin marks an item as claimed, extra details are requested and stored:

```java
String details = JOptionPane.showInputDialog(this,
    "Enter details of the person CLAIMING this item\n(Name, ID, contact):",
    "Claim details",
    JOptionPane.QUESTION_MESSAGE);

if (details == null || details.trim().isEmpty()) {
    JOptionPane.showMessageDialog(this, "Claim details are required.");
    return;
}

item.setStatus(ItemStatus.CLAIMED);
item.setResolutionDetails("CLAIMED: " + details.trim());
DataStore.save();
```

- Forces admins to record **who claimed or found** an item.
- The `resolutionDetails` field is visible in the admin details window and exported in `items.csv`.

#### 4. Color-coding rows by status

The admin items table uses a custom renderer so status is visible at a glance:

```java
TableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
            Object statusObj = table.getModel().getValueAt(row, 2);
            String statusStr = statusObj == null ? "" : statusObj.toString();
            if ("LOST".equals(statusStr)) {
                c.setBackground(new Color(255, 230, 230));   // light red
            } else if ("FOUND".equals(statusStr)) {
                c.setBackground(new Color(225, 255, 225));   // light green
            } else if ("CLAIMED".equals(statusStr)) {
                c.setBackground(new Color(220, 235, 255));   // light blue
            } else {
                c.setBackground(Color.WHITE);
            }
        }
        return c;
    }
};
```

- Makes it easy for admins to scan the table and see the status without reading text.

---

### Exported Data for Auditing

- **Items CSV** (`exportItemsToCsv`) includes:
  - ID, title, status, category, description, location, date (as text), reporter info, contact, image path, resolution details.
- **Users CSV** (`exportUsersToCsv`) includes:
  - Username, full name, role, address, student number, grade, section, strand, profile image path.
- **Comments CSV** (`exportCommentsToCsv`) includes:
  - Item ID, commenter username/name, message, timestamp, **image path** (if any).
- Physical image files for items and comments are stored in `images/`, so audits can cross-reference CSV rows with the actual images.

---

### Possible Future Improvements

These are ideas that can be added later if desired:

- Role-based permissions for different admin levels (e.g. guard, registrar, principal).
- Simple analytics dashboard (e.g. most common items, busiest months).
- Backup/restore utility for `lost_and_found_data.ser` and the `images` folder.
- Migration to a relational database (MySQL/PostgreSQL) if the data grows very large.

