import java.io.Serializable;

// Represents a system user (student or admin)
public class User implements Serializable {
    private final String username;
    private final String password;
    private final String fullName;
    private final Role role;

    // Extended profile information for students
    private final String address;
    private final String studentNumber;
    private final String grade;
    private final String section;
    private final String strand;
    private final String profileImagePath;

    // Full constructor including profile information
    public User(String username, String password, String fullName, Role role,
                String address, String studentNumber, String grade,
                String section, String strand, String profileImagePath) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.address = address;
        this.studentNumber = studentNumber;
        this.grade = grade;
        this.section = section;
        this.strand = strand;
        this.profileImagePath = profileImagePath;
    }

    // Backwards-compatible constructor used in existing code (e.g. default admin)
    public User(String username, String password, String fullName, Role role) {
        this(username, password, fullName, role,
                null, null, null, null, null, null);
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() {
        return role;
    }

    public String getAddress() {
        return address;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public String getGrade() {
        return grade;
    }

    public String getSection() {
        return section;
    }

    public String getStrand() {
        return strand;
    }

    public String getProfileImagePath() {
        return profileImagePath;
    }
}


