package groupassignment.unismart;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;

public class FileStoreData {

    private String dataFolder;

    public FileStoreData(String dataFolder) {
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
    // Line format:
    // userId|role|name|email|studentId|programme|staffId|password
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

                User user;

                if (role == Role.STUDENT) {
                    user = new Student(userId, name, email, studentId, programme);
                } else {
                    user = new Admin(userId, name, email, staffId);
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

                if (u instanceof Student) {
                    Student s = (Student) u;
                    studentId = s.getStudentID();
                    programme = s.getProgramme();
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
                                safe(acc.getPassword());

                bw.write(line);
                bw.newLine();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= DOCUMENTS =================
    // Line format:
    // documentId|title|category|contentPath|authorUserId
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

                // NEW format:
                // documentId|title|category|description|contentPath|authorUserId
                String documentId = parts[0];
                String title = parts[1];
                String category = parts[2];
                String description = parts[3];
                String contentPath = parts[4];
                String authorUserId = parts[5];

                Document doc = new Document(
                        documentId,
                        title,
                        category,
                        description,
                        contentPath,
                        authorUserId,
                        java.time.LocalDateTime.now()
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
    // Line format:
    // postId|authorUserId|title|content|status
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

                if (parts.length < 6) {
                    continue; // Skip invalid lines
                }

                String postId = parts[0];
                String title = unsafe(parts[1]);
                String content = unsafe(parts[2]);
                String authorId = unsafe(parts[3]);
                String authorName = unsafe(parts[4]);
                BlogStatus status = BlogStatus.valueOf(parts[5]);

                BlogPost post = new BlogPost(postId, authorId, authorName, title, content, status, java.time.LocalDateTime.now());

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

                String line =
                        safe(p.getPostId()) + "|" +
                                safe(p.getAuthorUserId()) + "|" +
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

