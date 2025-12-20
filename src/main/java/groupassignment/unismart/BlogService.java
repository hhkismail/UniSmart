package groupassignment.unismart;

import java.util.ArrayList;

public class BlogService {

    private FileDataStore dataStore;
    private ArrayList<BlogPost> posts;

    public BlogService(FileDataStore dataStore, ArrayList<BlogPost> posts) {
        this.dataStore = dataStore;

        if (posts == null) {
            this.posts = new ArrayList<>();
        } else {
            this.posts = posts;
        }
    }

    public ArrayList<BlogPost> getAllPosts() {
        return posts;
    }

    // ✅ FIXED: Added the missing method required by DashboardService
    public ArrayList<BlogPost> getPostsByStatus(BlogStatus status) {
        ArrayList<BlogPost> result = new ArrayList<>();

        if (status == null) {
            return result;
        }

        for (int i = 0; i < posts.size(); i++) {
            BlogPost p = posts.get(i);
            if (p.getStatus() == status) {
                result.add(p);
            }
        }
        return result;
    }

    public void addPost(BlogPost post) {

        if (post == null) {
            return;
        }

        // ✅ no approval workflow now
        post.setStatus(BlogStatus.APPROVED);

        posts.add(post);
    }

    public BlogPost getById(String blogId) {

        if (blogId == null) {
            return null;
        }

        for (int i = 0; i < posts.size(); i++) {
            BlogPost p = posts.get(i);

            // ✅ FIXED: Using getPostId()
            if (blogId.equals(p.getPostId())) {
                return p;
            }
        }

        return null;
    }

    public void saveToFile() {
        dataStore.saveBlogs(posts);
    }

    public void reloadFromFile() {
        posts = dataStore.loadBlogs();
    }
}