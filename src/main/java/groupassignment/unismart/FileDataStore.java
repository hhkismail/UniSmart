package groupassignment.unismart;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.time.LocalDateTime;

public class FileDataStore {

    private String dataFolder;

    public FileDataStore(String dataFolder) {
        this.dataFolder = dataFolder;
        createFolderIfNeeded(dataFolder);
    }

    private void createFolderIfNeeded(String path) {
        File f = new File(path);
        if (!f.exists()) {
            f.mkdirs();
        }
    }

    private String safe(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\n", "\\n").replace("\r", "");
    }

    private String unsafe(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\n", "\n");
    }

    // ================= ACCOUNTS =================
    public ArrayList<UserAccount> loadAccounts() {

        ArrayList<UserAccount> result = new ArrayList<>();
        File file = new File(dataFolder + "/accounts.txt");

        if (!file.exists()) {
            return result;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                String userId = parts[0];
                Role role = Role.valueOf(parts[1]);
                String name = unsafe(parts[2]);
                String email = unsafe(parts[3]);
                String studentId = unsafe(parts[4]);
                String programme = unsafe(parts[5]);
                String staffId = unsafe(parts[6]);
                String password = unsafe(parts[7]);

                String personalEmail = "";
                String phoneNumber = "";
                String address = "";

                if (parts.length >= 9) {
                    personalEmail = unsafe(parts[8]);
                }
                if (parts.length >= 10) {
                    phoneNumber = unsafe(parts[9]);
                }
                if (parts.length >= 11) {
                    address = unsafe(parts[10]);
                }

                User user;

                if (role == Role.STUDENT) {
                    Student s = new Student(userId, name, email, studentId, programme);
                    s.setPersonalEmail(personalEmail);
                    s.setPhoneNumber(phoneNumber);
                    s.setAddress(address);
                    user = s;
                } else {
                    Admin a = new Admin(userId, name, email, staffId);
                    user = a;
                }

                result.add(new UserAccount(user, password));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public void saveAccounts(ArrayList<UserAccount> accounts) {

        File file = new File(dataFolder + "/accounts.txt");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {

            for (int i = 0; i < accounts.size(); i++) {

                UserAccount acc = accounts.get(i);
                User u = acc.getUser();

                String studentId = "";
                String programme = "";
                String staffId = "";

                String personalEmail = "";
                String phoneNumber = "";
                String address = "";

                if (u instanceof Student) {
                    Student s = (Student) u;
                    studentId = s.getStudentID();
                    programme = s.getProgramme();

                    personalEmail = s.getPersonalEmail();
                    phoneNumber = s.getPhoneNumber();
                    address = s.getAddress();
                }

                if (u instanceof Admin) {
                    Admin a = (Admin) u;
                    staffId = a.getStaffID();
                }

                String line =
                        safe(u.getUserID()) + "|" +
                                safe(u.getRole().name()) + "|" +
                                safe(u.getName()) + "|" +
                                safe(u.getEmail()) + "|" +
                                safe(studentId) + "|" +
                                safe(programme) + "|" +
                                safe(staffId) + "|" +
                                safe(acc.getPassword()) + "|" +
                                safe(personalEmail) + "|" +
                                safe(phoneNumber) + "|" +
                                safe(address);

                bw.write(line);
                bw.newLine();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateStudentProfile(Student updated, ArrayList<UserAccount> allAccounts) {

        if (updated == null || updated.getUserID() == null) {
            return;
        }

        for (int i = 0; i < allAccounts.size(); i++) {

            UserAccount acc = allAccounts.get(i);
            User u = acc.getUser();

            if (u instanceof Student) {
                Student s = (Student) u;

                if (updated.getUserID().equals(s.getUserID())) {
                    s.setPhoneNumber(updated.getPhoneNumber());
                    s.setAddress(updated.getAddress());
                    break;
                }
            }
        }

        saveAccounts(allAccounts);
    }

    // ================= DOCUMENTS =================
    public ArrayList<Document> loadDocuments() {

        ArrayList<Document> result = new ArrayList<>();
        File file = new File(dataFolder + "/documents.txt");

        if (!file.exists()) {
            return result;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                if (parts.length < 6) {
                    continue;
                }

                String documentId = unsafe(parts[0]);
                String title = unsafe(parts[1]);
                String category = unsafe(parts[2]);
                String description = unsafe(parts[3]);
                String contentPath = unsafe(parts[4]);
                String authorUserId = unsafe(parts[5]);

                Document doc = new Document(
                        documentId,
                        title,
                        category,
                        description,
                        contentPath,
                        authorUserId,
                        LocalDateTime.now()
                );

                result.add(doc);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public void saveDocuments(ArrayList<Document> documents) {

        File file = new File(dataFolder + "/documents.txt");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {

            for (int i = 0; i < documents.size(); i++) {

                Document d = documents.get(i);

                String line =
                        safe(d.getDocumentId()) + "|" +
                                safe(d.getTitle()) + "|" +
                                safe(d.getCategory()) + "|" +
                                safe(d.getDescription()) + "|" +
                                safe(d.getContentPath()) + "|" +
                                safe(d.getAuthorUserId());

                bw.write(line);
                bw.newLine();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= BLOGS =================
    // Updated Line format:
    // postId|authorUserId|authorName|title|content|status
    public ArrayList<BlogPost> loadBlogs() {

        ArrayList<BlogPost> result = new ArrayList<>();
        File file = new File(dataFolder + "/blogs.txt");

        if (!file.exists()) {
            return result;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                if (parts.length < 5) {
                    continue;
                }

                String postId = unsafe(parts[0]);
                String authorId = unsafe(parts[1]);

                // Handle backward compatibility or new format
                String authorName = "Unknown";
                String title;
                String content;
                String statusStr;

                // If old format (5 parts), map accordingly, else use new format (6 parts)
                int offset = 0;
                if (parts.length >= 6) {
                    authorName = unsafe(parts[2]);
                    offset = 1;
                }

                title = unsafe(parts[2 + offset]);
                content = unsafe(parts[3 + offset]);

                if (parts.length > 4 + offset) {
                    statusStr = parts[4 + offset];
                } else {
                    statusStr = "APPROVED";
                }

                BlogStatus status;
                try {
                    status = BlogStatus.valueOf(statusStr);
                } catch (Exception ex) {
                    status = BlogStatus.APPROVED;
                }

                BlogPost post = new BlogPost(
                        postId,
                        authorId,
                        authorName, // ✅ FIXED: now passing authorName
                        title,
                        content,
                        status,
                        LocalDateTime.now()
                );

                result.add(post);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public void saveBlogs(ArrayList<BlogPost> posts) {

        File file = new File(dataFolder + "/blogs.txt");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {

            for (int i = 0; i < posts.size(); i++) {

                BlogPost p = posts.get(i);

                if (p.getStatus() == null) {
                    p.setStatus(BlogStatus.APPROVED);
                }

                // ✅ FIXED: Saving authorName
                String line =
                        safe(p.getPostId()) + "|" +
                                safe(p.getAuthorUserId()) + "|" +
                                safe(p.getAuthorName()) + "|" +
                                safe(p.getTitle()) + "|" +
                                safe(p.getContent()) + "|" +
                                safe(p.getStatus().name());

                bw.write(line);
                bw.newLine();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}