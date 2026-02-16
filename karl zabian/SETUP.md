## Lost and Found System – Setup Guide

This guide explains how another student can run the **Rizal High School Lost and Found System** on their own Windows device.

---

### 1. Requirements

- **Operating System**: Windows 10 or later  
- **Java Development Kit (JDK)**: 8 or newer (recommended: 17 or 21)  
- **Disk space**: A few hundred MB (for JDK + images)  

---

### 2. Install Java (JDK)

1. Download a JDK:
   - Go to `https://adoptium.net`  
   - Choose **Temurin JDK 17 (Windows x64, MSI installer)**.
   PAG MAY JDK KA NA N
2. Run the installer and **check**:
   - “Add to PATH”
   - “Set JAVA_HOME” (if available).
3. Close and reopen any terminals/editors after install.

To verify, open **PowerShell** and run:

```powershell
java -version
javac -version
```

Both commands should print a version number.

---

### 3. Get the Project Files

Copy the entire project folder (for example `karl zabian`) to your machine.  
You should see files like:

- `LostAndFoundSystem.java`
- `LoginPanel.java`, `RegisterPanel.java`, `UserPanel.java`, `AdminPanel.java`
- `User.java`, `Item.java`, `DataStore.java`, `ItemComment.java`
- `images` folder (may be empty at first)
- `lost_and_found_data.ser` (created after first run)

Place the folder somewhere simple, e.g.:

```text
C:\RHS-LostAndFound
```

---

### 4. First Run (command line)

1. Open **PowerShell**.
2. Change directory to the project folder:

```powershell
cd "C:\RHS-LostAndFound"
```

3. Compile all `.java` files:

```powershell
javac *.java
```

4. Run the program:

```powershell
java LostAndFoundSystem
```

The main window **“Rizal High School - Lost and Found System”** should appear.

> Default admin account: **username** `admin`, **password** `admin123`

---

### 5. Data Storage and Persistence

- All users, items and comments are stored in `lost_and_found_data.ser` in the project folder.
- All uploaded **item images** and **comment images** are saved into the `images` subfolder.
- When you close and reopen the program, it automatically reloads this data.

If you ever change the code in a way that breaks old data (for example, new fields in `User` or `Item`), you may need to **delete `lost_and_found_data.ser`** to start fresh.

---

### 6. Optional: Using an IDE (Cursor / VS Code / IntelliJ)

You can also open the folder in an IDE:

1. Open the IDE.
2. Choose **File → Open Folder...** and select the project folder.
3. Make sure the IDE is using the same JDK you installed.
4. Use the terminal inside the IDE to run the same commands:

```powershell
javac *.java
java LostAndFoundSystem
```

---

### 7. Resetting the System for a New School Year

If you want to clear all data and start fresh:

1. Close the program.
2. Delete these in the project folder:
   - `lost_and_found_data.ser`
   - Optionally, everything inside the `images` folder (careful – this deletes all stored images).
3. Run the program again and log in as admin (`admin` / `admin123`).

The system will recreate a clean database file and ensure that the default admin account exists.

