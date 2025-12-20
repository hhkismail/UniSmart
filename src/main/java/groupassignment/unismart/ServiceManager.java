package groupassignment.unismart;

/**
 * Service manager to provide services to FXML controllers
 * This allows controllers to access services without direct injection
 */
public class ServiceManager {
    
    private static ServiceManager instance;
    
    private FileDataStore dataStore;
    private AuthService authService;
    private DocumentService documentService;
    private BlogService blogService;
    private ChatService chatService;
    private DashboardService dashboardService;
    private Student currentStudent;
    private Admin currentAdmin;
    
    private ServiceManager() {
        // Private constructor for singleton
    }
    
    public static ServiceManager getInstance() {
        if (instance == null) {
            instance = new ServiceManager();
        }
        return instance;
    }
    
    public void initialize(FileDataStore dataStore,
                          AuthService authService,
                          DocumentService documentService,
                          BlogService blogService,
                          ChatService chatService,
                          DashboardService dashboardService) {
        this.dataStore = dataStore;
        this.authService = authService;
        this.documentService = documentService;
        this.blogService = blogService;
        this.chatService = chatService;
        this.dashboardService = dashboardService;
    }
    
    public FileDataStore getDataStore() {
        return dataStore;
    }
    
    public AuthService getAuthService() {
        return authService;
    }
    
    public DocumentService getDocumentService() {
        return documentService;
    }
    
    public BlogService getBlogService() {
        return blogService;
    }
    
    public ChatService getChatService() {
        return chatService;
    }
    
    public DashboardService getDashboardService() {
        return dashboardService;
    }
    
    public Student getCurrentStudent() {
        return currentStudent;
    }
    
    public void setCurrentStudent(Student student) {
        this.currentStudent = student;
    }
    
    public Admin getCurrentAdmin() {
        return currentAdmin;
    }
    
    public void setCurrentAdmin(Admin admin) {
        this.currentAdmin = admin;
    }
}

