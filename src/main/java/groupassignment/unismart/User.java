package groupassignment.unismart;

public class User {
    private String userID;
    private String name;
    private String email;
    private Role role;

    public  User(String userID, String name, String email, Role role) {
        this.userID = userID;
        this.name = name;
        this.email = email;
        this.role = role;
    }
    public String getUserID() {
        return userID;
    }
    public void setUserID(String userID) {
        this.userID = userID;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public Role getRole() {
        return role;
    }
    public void setRole(Role role) {
        this.role = role;
    }
    @Override
    public String toString() {
        return "User[id=" + userID + ", name=" + name + ", email=" + email + '}';
    }
}
