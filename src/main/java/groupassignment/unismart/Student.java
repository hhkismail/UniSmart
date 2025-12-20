package groupassignment.unismart;

public class Student extends User {

    private String studentID;
    private String programme;

    private String personalEmail;
    private String phoneNumber;
    private String address;

    public Student(String userId,
                   String name,
                   String email,
                   String studentID,
                   String programme) {

        super(userId, name, email, Role.STUDENT);
        this.studentID = studentID;
        this.programme = programme;

        this.personalEmail = "";
        this.phoneNumber = "";
        this.address = "";
    }

    public String getStudentID() {
        return studentID;
    }

    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }

    public String getProgramme() {
        return programme;
    }

    public void setProgramme(String programme) {
        this.programme = programme;
    }

    public String getPersonalEmail() {
        return personalEmail;
    }

    public void setPersonalEmail(String personalEmail) {
        this.personalEmail = personalEmail;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
