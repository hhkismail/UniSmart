package groupassignment.unismart;

public class Admin extends User{
    private String staffID;

    public Admin(String userID, String name, String email, String staffID) {
        super(userID, name, email, Role.ADMIN);
        this.staffID = staffID;
    }
    public String getStaffID() {
        return staffID;
    }
    public void setStaffID(String staffID) {
        this.staffID = staffID;
    }

    @Override
    public String toString() {
        return "Admin[userID= " + getUserID() + ", staffID= " + staffID + ", name= " +getName() + "]";
    }
}
