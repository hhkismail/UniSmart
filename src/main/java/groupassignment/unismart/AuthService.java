package groupassignment.unismart;

import java.util.ArrayList;

public class AuthService {

    private ArrayList<UserAccount> accounts;

    public AuthService(ArrayList<UserAccount> accounts) {
        if (accounts == null) {
            this.accounts = new ArrayList<>();
        } else {
            this.accounts = accounts;
        }
    }

    public void loadUsersFromFile(String dataFolder) {
        FileStoreData fileStore = new FileStoreData(dataFolder);
        this.accounts = fileStore.loadAccounts();
    }

    public ArrayList<UserAccount> getAllAccounts() {
        return accounts;
    }

    // ✅ new (for Settings saving)
    public ArrayList<UserAccount> getAccounts() {
        return accounts;
    }

    public void addAccount(UserAccount account) {
        if (account != null) {
            accounts.add(account);
        }
    }

    public UserAccount login(String identifier, String password) {

        if (identifier == null || password == null) {
            return null;
        }

        String input = identifier.trim();

        for (int i = 0; i < accounts.size(); i++) {

            UserAccount acc = accounts.get(i);
            User user = acc.getUser();

            boolean idMatch = false;

            if (user.getEmail() != null &&
                    user.getEmail().equalsIgnoreCase(input)) {
                idMatch = true;
            }

            if (user instanceof Student) {
                Student s = (Student) user;
                if (s.getStudentID() != null &&
                        s.getStudentID().equalsIgnoreCase(input)) {
                    idMatch = true;
                }
            }

            if (user instanceof Admin) {
                Admin a = (Admin) user;
                if (a.getStaffID() != null &&
                        a.getStaffID().equalsIgnoreCase(input)) {
                    idMatch = true;
                }
            }

            if (idMatch && acc.getPassword().equals(password)) {
                return acc;
            }
        }

        return null;
    }

    // ✅ required by StudentSettingsView
    public boolean changePassword(String userId, String oldPw, String newPw) {

        if (userId == null || oldPw == null || newPw == null) {
            return false;
        }

        for (int i = 0; i < accounts.size(); i++) {

            UserAccount acc = accounts.get(i);
            User u = acc.getUser();

            if (u != null && userId.equals(u.getUserID())) {

                if (!acc.getPassword().equals(oldPw)) {
                    return false;
                }

                acc.setPassword(newPw);
                return true;
            }
        }

        return false;
    }
}
