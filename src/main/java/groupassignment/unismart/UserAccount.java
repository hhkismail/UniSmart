package groupassignment.unismart;

public class UserAccount {

    private User user;
    private String password;

    public UserAccount(User user, String password) {
        this.user = user;
        this.password = password;
    }

    public User getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    // ✅ FIXED: Added missing setter
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "UserAccount[user=" + user + "]";
    }
}