import models.Assignment;
import models.GroupMember;
import models.Project;
import models.RubricScore;
import models.User;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBHelper {
    private static final String USER_FILE = "data/users.ser";
    private static final String PROJECT_FILE = "data/projects.ser";
    private static final String ASSIGN_FILE = "data/assignments.ser";

    private Map<String, User> users = new HashMap<>();
    private Map<String, Project> projects = new HashMap<>();
    private List<Assignment> assignments = new ArrayList<>();
    private final List<Runnable> changeListeners = new ArrayList<>();

    public DBHelper() {
        loadAll();
    }

    public void addChangeListener(Runnable listener) {
        if (listener != null) changeListeners.add(listener);
    }

    private void notifyChangeListeners() {
        for (Runnable listener : changeListeners) {
            try {
                listener.run();
            } catch (Exception ignored) {
            }
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T readObject(String path, T defaultValue) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            return (T) ois.readObject();
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private void writeObject(String path, Object value) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save data to " + path, e);
        }
    }

    private void loadAll() {
        users = readObject(USER_FILE, new HashMap<>());
        projects = readObject(PROJECT_FILE, new HashMap<>());
        assignments = readObject(ASSIGN_FILE, new ArrayList<>());
    }

    private void saveUsers() {
        writeObject(USER_FILE, users);
    }

    private void saveProjects() {
        writeObject(PROJECT_FILE, projects);
    }

    private void saveAssignments() {
        writeObject(ASSIGN_FILE, assignments);
    }

    public boolean addUser(String username, String password, String role, String department) {
        loadAll();
        if (users.containsKey(username)) return false;
        users.put(username, new User(username, hash(password), role, department));
        saveUsers();
        notifyChangeListeners();
        return true;
    }

    public boolean updateUserProfile(String username, String prn, String phone, String division, String email, String groupId) {
        loadAll();
        User user = users.get(username);
        if (user == null) return false;
        user.setPrn(prn);
        user.setPhone(phone);
        user.setDivision(division);
        user.setEmail(email);
        user.setGroupId(groupId);
        saveUsers();
        notifyChangeListeners();
        return true;
    }

    public boolean assignMarks(String projectId, String studentUsername, Integer marks) {
        loadAll();
        for (Assignment assignment : assignments) {
            if (assignment.getProjectId().equals(projectId) && assignment.getStudentUsername().equalsIgnoreCase(studentUsername)) {
                assignment.setMarks(marks, LocalDate.now());
                saveAssignments();
                notifyChangeListeners();
                return true;
            }
        }
        return false;
    }

    public boolean assignRubricMarks(String projectId, String studentUsername, List<RubricScore> rubricScores) {
        loadAll();
        for (Assignment assignment : assignments) {
            if (assignment.getProjectId().equals(projectId) && assignment.getStudentUsername().equalsIgnoreCase(studentUsername)) {
                int total = 0;
                if (rubricScores != null) {
                    for (RubricScore score : rubricScores) total += score.getAwardedMarks();
                }
                assignment.setRubricScores(rubricScores);
                assignment.setMarks(total, LocalDate.now());
                saveAssignments();
                notifyChangeListeners();
                return true;
            }
        }
        return false;
    }

    public boolean assignFinalMarks(String projectId, String studentUsername, Integer finalMarks) {
        loadAll();
        for (Assignment assignment : assignments) {
            if (assignment.getProjectId().equals(projectId) && assignment.getStudentUsername().equalsIgnoreCase(studentUsername)) {
                assignment.setFinalMarks(finalMarks, LocalDate.now());
                saveAssignments();
                notifyChangeListeners();
                return true;
            }
        }
        return false;
    }

    public List<User> getStudentsByDeptAndDiv(String department, String division) {
        loadAll();
        List<User> out = new ArrayList<>();
        for (User user : users.values()) {
            if (user.getRole() != null
                    && user.getRole().equalsIgnoreCase("student")
                    && user.getDepartment() != null
                    && user.getDepartment().equalsIgnoreCase(department)) {
                if (division == null || division.trim().isEmpty() || division.equalsIgnoreCase(user.getDivision())) out.add(user);
            }
        }
        return out;
    }

    public User getUser(String username) {
        loadAll();
        return users.get(username);
    }

    public boolean setUserGroup(String username, String groupId) {
        loadAll();
        User user = users.get(username);
        if (user == null) return false;
        user.setGroupId(groupId);
        saveUsers();
        notifyChangeListeners();
        return true;
    }

    public boolean validateLogin(String username, String password) {
        loadAll();
        User user = users.get(username);
        if (user == null) return false;
        return user.getPasswordHash().equals(hash(password));
    }

    public void addProject(Project project) {
        loadAll();
        projects.put(project.getId(), project);
        saveProjects();
        notifyChangeListeners();
    }

    public boolean setProjectGroupSize(String projectId, int groupSize) {
        loadAll();
        Project project = projects.get(projectId);
        if (project == null) return false;
        project.setGroupSize(groupSize);
        saveProjects();
        notifyChangeListeners();
        return true;
    }

    public Collection<Project> getProjects() {
        loadAll();
        return new ArrayList<>(projects.values());
    }

    public Project getProject(String id) {
        loadAll();
        return projects.get(id);
    }

    public void assignProject(String projectId, String studentUsername) {
        loadAll();
        for (Assignment assignment : assignments) {
            if (assignment.getProjectId().equals(projectId) && assignment.getStudentUsername().equalsIgnoreCase(studentUsername)) {
                return;
            }
        }
        assignments.add(new Assignment(projectId, studentUsername, LocalDate.now()));
        saveAssignments();
        notifyChangeListeners();
    }

    public boolean removeAssignment(String projectId, String studentUsername) {
        loadAll();
        boolean removed = assignments.removeIf(assignment ->
                assignment.getProjectId().equals(projectId) && assignment.getStudentUsername().equalsIgnoreCase(studentUsername));
        if (removed) {
            saveAssignments();
            notifyChangeListeners();
        }
        return removed;
    }

    public boolean removeGuideFromProject(String projectId) {
        loadAll();
        Project project = projects.get(projectId);
        if (project == null) return false;
        project.setGuideTeacher(null);
        saveProjects();
        notifyChangeListeners();
        return true;
    }

    public boolean removeProject(String projectId) {
        loadAll();
        Project removedProject = projects.remove(projectId);
        boolean removedAssignments = assignments.removeIf(assignment -> assignment.getProjectId().equals(projectId));
        if (removedProject != null || removedAssignments) {
            saveProjects();
            saveAssignments();
            notifyChangeListeners();
            return true;
        }
        return false;
    }

    public boolean updateProject(String projectId, String newTitle, String newDesc, LocalDate newDue) {
        loadAll();
        Project project = projects.get(projectId);
        if (project == null) return false;
        if (newTitle != null) project.setTitle(newTitle);
        if (newDesc != null) project.setDescription(newDesc);
        project.setDueDate(newDue);
        saveProjects();
        notifyChangeListeners();
        return true;
    }

    public List<Assignment> getAssignments() {
        loadAll();
        return new ArrayList<>(assignments);
    }

    public boolean submitAssignment(String projectId, String studentUsername, String link) {
        loadAll();
        for (Assignment assignment : assignments) {
            if (assignment.getProjectId().equals(projectId) && assignment.getStudentUsername().equalsIgnoreCase(studentUsername)) {
                assignment.setSubmission(link, LocalDate.now());
                saveAssignments();
                notifyChangeListeners();
                return true;
            }
        }
        return false;
    }

    public boolean submitAssignment(String projectId, String studentUsername, String link, String groupId, List<GroupMember> members) {
        loadAll();
        for (Assignment assignment : assignments) {
            if (assignment.getProjectId().equals(projectId) && assignment.getStudentUsername().equalsIgnoreCase(studentUsername)) {
                assignment.setSubmission(link, LocalDate.now());
                assignment.setGroupId(groupId);
                assignment.setGroupMembers(members);
                saveAssignments();
                notifyChangeListeners();
                return true;
            }
        }
        return false;
    }

    public List<User> getUsersByGroupId(String groupId) {
        loadAll();
        List<User> out = new ArrayList<>();
        if (groupId == null) return out;
        for (User user : users.values()) {
            if (groupId.equals(user.getGroupId())) out.add(user);
        }
        return out;
    }

    public boolean unsubmitAssignment(String projectId, String studentUsername) {
        loadAll();
        for (Assignment assignment : assignments) {
            if (assignment.getProjectId().equals(projectId) && assignment.getStudentUsername().equalsIgnoreCase(studentUsername)) {
                assignment.setSubmission(null, null);
                saveAssignments();
                notifyChangeListeners();
                return true;
            }
        }
        return false;
    }

    public List<Assignment> getAssignmentsForStudent(String username) {
        loadAll();
        List<Assignment> out = new ArrayList<>();
        for (Assignment assignment : assignments) {
            if (assignment.getStudentUsername().equalsIgnoreCase(username)) out.add(assignment);
        }
        return out;
    }

    private String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte value : bytes) sb.append(String.format("%02x", value));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
