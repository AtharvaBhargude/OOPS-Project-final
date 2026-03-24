import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.net.URI;
import models.User;
import models.Project;
import models.Assignment;
import models.Rubric;
import models.RubricScore;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class DashboardFrame extends JFrame {
    private static final String CARD_OVERVIEW = "overview";
    private static final String CARD_ADD = "add";
    private static final String CARD_ASSIGN = "assign";
    private static final String CARD_GUIDES = "guides";
    private static final String CARD_PROJECTS = "projects";
    private static final String CARD_SUBMITTED = "submitted";
    private static final Color PAGE_BG = new Color(236, 242, 248);
    private static final Color PANEL_BG = new Color(255, 255, 255);
    private static final Color SIDEBAR_BG = new Color(223, 235, 247);
    private static final Color HEADER_BG = new Color(43, 108, 176);
    private static final Color HEADER_TEXT = Color.WHITE;
    private static final Color ACCENT = new Color(16, 185, 129);
    private static final Color ACCENT_ALT = new Color(245, 158, 11);
    private static final Color TEXT_MUTED = new Color(86, 101, 115);

    private final DBHelper db;
    private final User user;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel sectionTitle = new JLabel("Overview");

    public DashboardFrame(DBHelper db, User user) {
        super("Dashboard - " + user.getUsername());
        this.db = db;
        this.user = user;
        init();
    }

    private void init() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.setBackground(PAGE_BG);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(28, 78, 128)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        top.setBackground(HEADER_BG);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Welcome, " + user.getUsername());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setForeground(HEADER_TEXT);
        JLabel info = new JLabel("Role: " + user.getRole() + "    Department: " + user.getDepartment());
        info.setForeground(new Color(226, 232, 240));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(info);

        JButton profileBtn = new JButton("Profile");
        profileBtn.addActionListener(e -> new ProfileDialog(this, db, user).setVisible(true));
        styleButton(profileBtn, ACCENT_ALT);

        JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        profilePanel.setOpaque(false);
        profilePanel.add(profileBtn);

        top.add(titlePanel, BorderLayout.CENTER);
        top.add(profilePanel, BorderLayout.EAST);

        JPanel actionsPanel = new JPanel(new GridBagLayout());
        actionsPanel.setBackground(SIDEBAR_BG);
        actionsPanel.setBorder(createSectionBorder("Options"));
        actionsPanel.setPreferredSize(new Dimension(240, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = GridBagConstraints.RELATIVE;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);

        JButton overviewBtn = new JButton("Overview");
        JButton addProj = new JButton("Add Project");
        JButton assignProj = new JButton("Assign Project");
        JButton viewGuide = new JButton("View Guide Teacher");
        String projectButtonLabel = "teacher".equalsIgnoreCase(user.getRole()) ? "Assigned Groups" : "View Project Details";
        JButton viewProj = new JButton(projectButtonLabel);
        JButton submitProj = new JButton("Submitted Projects");
        styleNavButton(overviewBtn, new Color(219, 234, 254));
        styleNavButton(addProj, new Color(209, 250, 229));
        styleNavButton(assignProj, new Color(224, 242, 254));
        styleNavButton(viewGuide, new Color(224, 231, 255));
        styleNavButton(viewProj, new Color(252, 231, 243));
        styleNavButton(submitProj, new Color(254, 243, 199));

        if (user.getRole() == null || !user.getRole().equalsIgnoreCase("admin")) {
            addProj.setEnabled(false);
            assignProj.setEnabled(false);
            addProj.setToolTipText("Only admins can add projects");
            assignProj.setToolTipText("Only admins can assign projects");
        }

        overviewBtn.setPreferredSize(new Dimension(220, 34));
        addProj.setPreferredSize(new Dimension(220, 34));
        assignProj.setPreferredSize(new Dimension(220, 34));
        viewGuide.setPreferredSize(new Dimension(220, 34));
        viewProj.setPreferredSize(new Dimension(220, 34));
        submitProj.setPreferredSize(new Dimension(220, 34));

        actionsPanel.add(overviewBtn, c);
        actionsPanel.add(addProj, c);
        actionsPanel.add(assignProj, c);
        actionsPanel.add(viewGuide, c);
        actionsPanel.add(viewProj, c);
        c.insets = new Insets(0, 0, 0, 0);
        actionsPanel.add(submitProj, c);

        JPanel workspace = new JPanel(new BorderLayout(0, 12));
        workspace.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        workspace.setBackground(PANEL_BG);
        sectionTitle.setFont(sectionTitle.getFont().deriveFont(Font.BOLD, 18f));
        sectionTitle.setForeground(new Color(30, 64, 175));
        workspace.add(sectionTitle, BorderLayout.NORTH);

        contentPanel.add(buildOverviewPanel(), CARD_OVERVIEW);
        contentPanel.add(buildAddProjectPanel(), CARD_ADD);
        contentPanel.add(buildAssignProjectPanel(), CARD_ASSIGN);
        contentPanel.add(buildGuidePanel(), CARD_GUIDES);
        contentPanel.add(buildProjectPanel(), CARD_PROJECTS);
        contentPanel.add(buildSubmittedPanel(), CARD_SUBMITTED);
        workspace.add(contentPanel, BorderLayout.CENTER);

        overviewBtn.addActionListener(e -> showCard(CARD_OVERVIEW, "Overview"));
        addProj.addActionListener(e -> showCard(CARD_ADD, "Add Project"));
        assignProj.addActionListener(e -> showCard(CARD_ASSIGN, "Assign Project"));
        viewGuide.addActionListener(e -> showCard(CARD_GUIDES, "Guide Teachers"));
        viewProj.addActionListener(e -> showCard(CARD_PROJECTS, projectButtonLabel));
        submitProj.addActionListener(e -> showCard(CARD_SUBMITTED, "Submitted Projects"));

        root.add(top, BorderLayout.NORTH);
        root.add(actionsPanel, BorderLayout.WEST);
        root.add(workspace, BorderLayout.CENTER);
        setContentPane(root);
        db.addChangeListener(() -> SwingUtilities.invokeLater(this::reloadCards));
        showCard(CARD_OVERVIEW, "Overview");
    }

    private void showCard(String cardName, String title) {
        sectionTitle.setText(title);
        cardLayout.show(contentPanel, cardName);
    }

    private void reloadCards() {
        String currentTitle = sectionTitle.getText();
        String currentCard = CARD_OVERVIEW;
        if ("Add Project".equals(currentTitle)) currentCard = CARD_ADD;
        if ("Assign Project".equals(currentTitle)) currentCard = CARD_ASSIGN;
        if ("Guide Teachers".equals(currentTitle)) currentCard = CARD_GUIDES;
        if ("Project Details".equals(currentTitle) || "Assigned Groups".equals(currentTitle)) currentCard = CARD_PROJECTS;
        if ("Submitted Projects".equals(currentTitle)) currentCard = CARD_SUBMITTED;

        contentPanel.removeAll();
        contentPanel.add(buildOverviewPanel(), CARD_OVERVIEW);
        contentPanel.add(buildAddProjectPanel(), CARD_ADD);
        contentPanel.add(buildAssignProjectPanel(), CARD_ASSIGN);
        contentPanel.add(buildGuidePanel(), CARD_GUIDES);
        contentPanel.add(buildProjectPanel(), CARD_PROJECTS);
        contentPanel.add(buildSubmittedPanel(), CARD_SUBMITTED);
        contentPanel.revalidate();
        contentPanel.repaint();
        showCard(currentCard, currentTitle);
    }

    private JPanel buildOverviewPanel() {
        JTextArea summary = new JTextArea();
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        summary.setBackground(PANEL_BG);
        summary.setForeground(new Color(30, 41, 59));
        summary.setFont(summary.getFont().deriveFont(14f));
        summary.setText(
                "App Usage Overview\n\n" +
                "1. Use Profile to update your personal details like PRN, division, contact number, email, and group ID.\n\n" +
                "2. Admin users can open Add Project to create new projects and Assign Project to assign them to students or groups.\n\n" +
                "3. View Guide Teacher shows the guide teacher assigned to each visible project.\n\n" +
                "4. View Project Details lets you read the full project description. Students can also paste and submit their GitHub repository link there for assigned projects.\n\n" +
                "5. Submitted Projects helps teachers and admins filter submissions by title, division, department, and submission status.\n\n" +
                "6. Use Logout from the Profile dialog whenever you want to return to the login screen safely."
        );
        summary.setBorder(createSectionBorder("Overview"));
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_BG);
        panel.add(new JScrollPane(summary), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAddProjectPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(PANEL_BG);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PANEL_BG);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.LINE_END;
        c.gridx = 0;
        c.gridy = 0;

        JTextField idF = new JTextField(24);
        JTextField titleF = new JTextField(24);
        JTextField descF = new JTextField(24);
        JTextField deptF = new JTextField(user.getDepartment(), 24);
        JTextField guideF = new JTextField(user.getUsername(), 24);
        JTextField dueF = new JTextField(24);
        JTextField maxMarksF = new JTextField(24);
        JTextArea rubricsArea = new JTextArea(5, 24);
        rubricsArea.setLineWrap(true);
        rubricsArea.setWrapStyleWord(true);

        form.add(new JLabel("ID:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.anchor = GridBagConstraints.LINE_START; form.add(idF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Title:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; form.add(titleF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Description:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; form.add(descF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Department:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; form.add(deptF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Guide Teacher:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; form.add(guideF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Due Date (YYYY-MM-DD):"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; form.add(dueF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Max Marks:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; form.add(maxMarksF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.NORTHEAST; form.add(new JLabel("Rubrics (Name = Marks):"), c);
        c.gridx = 1; c.fill = GridBagConstraints.BOTH; c.weightx = 1; c.weighty = 1; form.add(new JScrollPane(rubricsArea), c);

        JButton save = new JButton("Add Project");
        save.setEnabled("admin".equalsIgnoreCase(user.getRole()));
        styleButton(save, ACCENT);
        save.addActionListener(e -> {
            String id = idF.getText().trim();
            String title = titleF.getText().trim();
            if (id.isEmpty() || title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please provide ID and title.");
                return;
            }
            java.time.LocalDate due = null;
            int maxMarks = 0;
            try {
                String d = dueF.getText().trim();
                if (!d.isEmpty()) due = java.time.LocalDate.parse(d);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
                return;
            }
            try {
                maxMarks = Integer.parseInt(maxMarksF.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid max marks value.");
                return;
            }
            List<Rubric> rubrics = parseRubrics(rubricsArea.getText());
            if (rubrics.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please add at least one rubric using 'Rubric Name = Marks'.");
                return;
            }
            int rubricTotal = 0;
            for (Rubric rubric : rubrics) rubricTotal += rubric.getMaxMarks();
            if (rubricTotal != maxMarks) {
                JOptionPane.showMessageDialog(this, "Rubric total must exactly match max marks.");
                return;
            }
            db.addProject(new Project(id, title, descF.getText().trim(), deptF.getText().trim(), guideF.getText().trim(), due, maxMarks, rubrics));
            JOptionPane.showMessageDialog(this, "Project added.");
            idF.setText("");
            titleF.setText("");
            descF.setText("");
            dueF.setText("");
            maxMarksF.setText("");
            rubricsArea.setText("");
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setBackground(PANEL_BG);
        actions.add(save);

        panel.add(form, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAssignProjectPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(PANEL_BG);
        List<Project> list = new ArrayList<>();
        for (Project p : db.getProjects()) if (p.getDepartment() != null && p.getDepartment().equalsIgnoreCase(user.getDepartment())) list.add(p);

        JComboBox<String> projBox = new JComboBox<>(list.stream().map(p -> p.getId() + " - " + p.getTitle()).toArray(String[]::new));
        JTextField studentF = new JTextField(22);
        JTextField deptF = new JTextField(user.getDepartment(), 22);
        JTextField divF = new JTextField(22);
        JSpinner groupSizeSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PANEL_BG);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.LINE_END;
        c.gridx = 0;
        c.gridy = 0;

        form.add(new JLabel("Project:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.anchor = GridBagConstraints.LINE_START; form.add(projBox, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Student username:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; form.add(studentF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Department:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; form.add(deptF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Division:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; form.add(divF, c);
        c.gridx = 0; c.gridy++; c.fill = GridBagConstraints.NONE; c.weightx = 0; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Group size:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.NONE; c.weightx = 0; form.add(groupSizeSpinner, c);

        JButton assign = new JButton("Assign Project");
        assign.setEnabled("admin".equalsIgnoreCase(user.getRole()));
        styleButton(assign, new Color(14, 165, 233));
        assign.addActionListener(e -> {
            String pick = (String) projBox.getSelectedItem();
            if (pick == null) {
                JOptionPane.showMessageDialog(this, "No project available.");
                return;
            }
            String projId = pick.split(" - ")[0];
            String student = studentF.getText().trim();
            if (!student.isEmpty()) {
                db.assignProject(projId, student);
                JOptionPane.showMessageDialog(this, "Assigned to " + student + ".");
                return;
            }
            List<User> students = db.getStudentsByDeptAndDiv(deptF.getText().trim(), divF.getText().trim());
            if (students.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No matching students found.");
                return;
            }
            int groupSize = (int) groupSizeSpinner.getValue();
            db.setProjectGroupSize(projId, groupSize);
            int groupIndex = 0;
            for (int i = 0; i < students.size(); i++) {
                if (i % groupSize == 0) groupIndex++;
                String gid = projId + "_G" + groupIndex;
                User studentUser = students.get(i);
                db.setUserGroup(studentUser.getUsername(), gid);
                db.assignProject(projId, studentUser.getUsername());
            }
            JOptionPane.showMessageDialog(this, "Assigned to " + students.size() + " students.");
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setBackground(PANEL_BG);
        actions.add(assign);

        panel.add(form, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildGuidePanel() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Project", "Guide Teacher", "Department"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (Project p : db.getProjects()) {
            if (isProjectVisible(p)) model.addRow(new Object[]{valueOrDash(p.getTitle()), valueOrDash(p.getGuideTeacher()), valueOrDash(p.getDepartment())});
        }
        JTable table = new JTable(model);
        styleTable(table);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_BG);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        if ("admin".equalsIgnoreCase(user.getRole())) {
            JButton removeGuideButton = new JButton("Delete Guide Teacher");
            styleButton(removeGuideButton, new Color(251, 191, 36));
            removeGuideButton.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Select a project first.");
                    return;
                }
                String projectTitle = String.valueOf(table.getValueAt(row, 0));
                Project project = findProjectByTitle(projectTitle);
                if (project == null) {
                    JOptionPane.showMessageDialog(this, "Project not found.");
                    return;
                }
                if (db.removeGuideFromProject(project.getId())) {
                    JOptionPane.showMessageDialog(this, "Guide teacher removed.");
                    reloadCards();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update project.");
                }
            });
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            actions.setBackground(PANEL_BG);
            actions.add(removeGuideButton);
            panel.add(actions, BorderLayout.SOUTH);
        }
        return panel;
    }

    private JPanel buildProjectPanel() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Title", "Student", "Group", "Description", "Guide", "Department", "Due Date", "Teacher Marks", "Final Marks"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(320);
        table.getColumnModel().getColumn(5).setPreferredWidth(140);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        table.getColumnModel().getColumn(7).setPreferredWidth(110);
        table.getColumnModel().getColumn(8).setPreferredWidth(100);
        table.getColumnModel().getColumn(9).setPreferredWidth(100);

        JTextArea detailsArea = new JTextArea("Select a project to view full details.");
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setBackground(new Color(248, 250, 252));
        detailsArea.setBorder(createSectionBorder("Project Description"));

        JLabel submissionLabel = new JLabel("GitHub Link:");
        JTextField githubField = new JTextField(30);
        JButton submitButton = new JButton("Submit GitHub Link");
        JButton openButton = new JButton("Open Submitted Link");
        JButton removeProjectButton = new JButton("Delete Project");
        JButton removeGuideButton = new JButton("Remove Guide Teacher");
        styleButton(submitButton, ACCENT);
        styleButton(openButton, new Color(59, 130, 246));
        styleButton(removeProjectButton, new Color(248, 113, 113));
        styleButton(removeGuideButton, new Color(251, 191, 36));
        boolean isStudent = "student".equalsIgnoreCase(user.getRole());
        boolean isAdmin = "admin".equalsIgnoreCase(user.getRole());
        githubField.setEnabled(isStudent);
        submitButton.setEnabled(isStudent);
        removeProjectButton.setVisible(isAdmin);
        removeGuideButton.setVisible(isAdmin);

        JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All", "Submitted", "Not Submitted"});
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.setBackground(PANEL_BG);
        filterPanel.setBorder(createSectionBorder("Filter"));
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilter);

        Runnable reloadProjects = () -> {
            String selectedStatus = (String) statusFilter.getSelectedItem();
            model.setRowCount(0);
            if ("teacher".equalsIgnoreCase(user.getRole())) {
                for (Assignment assignment : db.getAssignments()) {
                    Project p = db.getProject(assignment.getProjectId());
                    if (p == null || !isTeacherAssignedProject(p)) continue;
                    boolean submitted = assignment.getSubmissionLink() != null && !assignment.getSubmissionLink().trim().isEmpty();
                    if ("Submitted".equals(selectedStatus) && !submitted) continue;
                    if ("Not Submitted".equals(selectedStatus) && submitted) continue;
                    model.addRow(new Object[]{
                            valueOrDash(p.getId()),
                            valueOrDash(p.getTitle()),
                            assignment.getStudentUsername(),
                            valueOrDash(assignment.getGroupId()),
                            valueOrDash(p.getDescription()),
                            valueOrDash(p.getGuideTeacher()),
                            valueOrDash(p.getDepartment()),
                            p.getDueDate() == null ? "-" : p.getDueDate().toString(),
                            assignment.getMarks() == null ? "-" : String.valueOf(assignment.getMarks()),
                            assignment.getFinalMarks() == null ? "-" : String.valueOf(assignment.getFinalMarks())
                    });
                }
            } else if ("admin".equalsIgnoreCase(user.getRole())) {
                for (Project p : db.getProjects()) {
                    if (!isProjectVisible(p)) continue;
                    List<Assignment> projectAssignments = new ArrayList<>();
                    for (Assignment assignment : db.getAssignments()) {
                        if (p.getId().equals(assignment.getProjectId())) {
                            projectAssignments.add(assignment);
                        }
                    }
                    if (projectAssignments.isEmpty()) {
                        if (!"All".equals(selectedStatus)) continue;
                        model.addRow(new Object[]{
                                valueOrDash(p.getId()),
                                valueOrDash(p.getTitle()),
                                "-",
                                "-",
                                valueOrDash(p.getDescription()),
                                valueOrDash(p.getGuideTeacher()),
                                valueOrDash(p.getDepartment()),
                                p.getDueDate() == null ? "-" : p.getDueDate().toString(),
                                "-",
                                "-"
                        });
                        continue;
                    }
                    for (Assignment assignment : projectAssignments) {
                        boolean submitted = assignment.getSubmissionLink() != null && !assignment.getSubmissionLink().trim().isEmpty();
                        if ("Submitted".equals(selectedStatus) && !submitted) continue;
                        if ("Not Submitted".equals(selectedStatus) && submitted) continue;
                        model.addRow(new Object[]{
                                valueOrDash(p.getId()),
                                valueOrDash(p.getTitle()),
                                assignment.getStudentUsername(),
                                valueOrDash(assignment.getGroupId()),
                                valueOrDash(p.getDescription()),
                                valueOrDash(p.getGuideTeacher()),
                                valueOrDash(p.getDepartment()),
                                p.getDueDate() == null ? "-" : p.getDueDate().toString(),
                                assignment.getMarks() == null ? "-" : String.valueOf(assignment.getMarks()),
                                assignment.getFinalMarks() == null ? "-" : String.valueOf(assignment.getFinalMarks())
                        });
                    }
                }
            } else {
                for (Project p : db.getProjects()) {
                    if (!isProjectVisible(p)) continue;
                    Assignment mine = findAssignmentByProjectId(p.getId(), user.getUsername());
                    boolean submitted = mine != null && mine.getSubmissionLink() != null && !mine.getSubmissionLink().trim().isEmpty();
                    if ("Submitted".equals(selectedStatus) && !submitted) continue;
                    if ("Not Submitted".equals(selectedStatus) && submitted) continue;
                    model.addRow(new Object[]{
                            valueOrDash(p.getId()),
                            valueOrDash(p.getTitle()),
                            user.getUsername(),
                            mine == null ? "-" : valueOrDash(mine.getGroupId()),
                            valueOrDash(p.getDescription()),
                            valueOrDash(p.getGuideTeacher()),
                            valueOrDash(p.getDepartment()),
                            p.getDueDate() == null ? "-" : p.getDueDate().toString(),
                            mine == null || mine.getMarks() == null ? "-" : String.valueOf(mine.getMarks()),
                            mine == null || mine.getFinalMarks() == null ? "-" : String.valueOf(mine.getFinalMarks())
                    });
                }
            }
        };
        reloadProjects.run();
        statusFilter.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                reloadProjects.run();
                detailsArea.setText("Select a project to view full details.");
                githubField.setText("");
            }
        });

        JPanel submitPanel = new JPanel(new GridBagLayout());
        submitPanel.setBackground(PANEL_BG);
        submitPanel.setBorder(createSectionBorder("Project Submission"));
        GridBagConstraints s = new GridBagConstraints();
        s.insets = new Insets(6, 6, 6, 6);
        s.gridx = 0;
        s.gridy = 0;
        s.anchor = GridBagConstraints.LINE_END;
        submitPanel.add(submissionLabel, s);
        s.gridx = 1;
        s.weightx = 1;
        s.fill = GridBagConstraints.HORIZONTAL;
        s.anchor = GridBagConstraints.LINE_START;
        submitPanel.add(githubField, s);
        s.gridx = 1;
        s.gridy = 1;
        s.weightx = 0;
        s.fill = GridBagConstraints.NONE;
        s.anchor = GridBagConstraints.LINE_START;
        submitPanel.add(submitButton, s);
        s.gridx = 2;
        submitPanel.add(openButton, s);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                detailsArea.setText("Select a project to view full details.");
                githubField.setText("");
                return;
            }
            String projectId = String.valueOf(table.getValueAt(row, 0));
            Project project = db.getProject(projectId);
            if (project == null) {
                detailsArea.setText("Project details are unavailable.");
                githubField.setText("");
                return;
            }
            String selectedStudent = String.valueOf(table.getValueAt(row, 2));
            Assignment mine = findAssignmentByProjectId(projectId, selectedStudent);
            String rubricText = buildRubricSummary(mine, project);
            detailsArea.setText(
                    "Title: " + valueOrDash(project.getTitle()) + "\n\n" +
                    "Description:\n" + valueOrDash(project.getDescription()) + "\n\n" +
                    "Guide Teacher: " + valueOrDash(project.getGuideTeacher()) + "\n" +
                    "Department: " + valueOrDash(project.getDepartment()) + "\n" +
                    "Due Date: " + (project.getDueDate() == null ? "-" : project.getDueDate().toString()) + "\n" +
                    "Max Marks: " + project.getMaxMarks() + "\n" +
                    "Submission Status: " + ((mine != null && mine.getSubmissionLink() != null && !mine.getSubmissionLink().trim().isEmpty()) ? "Submitted" : "Not submitted") + "\n" +
                    "Teacher Marks: " + (mine == null || mine.getMarks() == null ? "-" : mine.getMarks()) + "\n" +
                    "Final Marks: " + (mine == null || mine.getFinalMarks() == null ? "-" : mine.getFinalMarks()) + "\n\n" +
                    rubricText
            );
            githubField.setText(mine != null && mine.getSubmissionLink() != null ? mine.getSubmissionLink() : "");
            detailsArea.setCaretPosition(0);
        });

        submitButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a project first.");
                return;
            }
            String projectId = String.valueOf(table.getValueAt(row, 0));
            Assignment mine = findAssignmentByProjectId(projectId, user.getUsername());
            if (mine == null) {
                JOptionPane.showMessageDialog(this, "This project is not assigned to your account yet.");
                return;
            }
            String link = githubField.getText().trim();
            if (link.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter your GitHub repository link first.");
                return;
            }
            if (!link.startsWith("http://") && !link.startsWith("https://")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid GitHub URL starting with http:// or https://");
                return;
            }
            boolean ok = db.submitAssignment(projectId, user.getUsername(), link);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Project link submitted successfully.");
                reloadCards();
            } else {
                JOptionPane.showMessageDialog(this, "Submission failed.");
            }
        });

        openButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a project first.");
                return;
            }
            String projectId = String.valueOf(table.getValueAt(row, 0));
            String selectedStudent = String.valueOf(table.getValueAt(row, 2));
            Assignment mine = findAssignmentByProjectId(projectId, selectedStudent);
            if (mine == null || mine.getSubmissionLink() == null || mine.getSubmissionLink().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "No submitted link found for this project.");
                return;
            }
            try {
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(new URI(mine.getSubmissionLink()));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to open link.");
            }
        });

        removeProjectButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a project row first.");
                return;
            }
            String projectId = String.valueOf(table.getValueAt(row, 0));
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this project and all of its assignments?", "Delete Project", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (db.removeProject(projectId)) {
                    JOptionPane.showMessageDialog(this, "Project deleted.");
                    reloadCards();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete project.");
                }
            }
        });

        removeGuideButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a project row first.");
                return;
            }
            String projectId = String.valueOf(table.getValueAt(row, 0));
            int confirm = JOptionPane.showConfirmDialog(this, "Remove the guide teacher from this project?", "Remove Guide Teacher", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (db.removeGuideFromProject(projectId)) {
                    JOptionPane.showMessageDialog(this, "Guide teacher removed.");
                    reloadCards();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to remove guide teacher.");
                }
            }
        });

        JPanel lowerPanel = new JPanel(new BorderLayout(0, 10));
        lowerPanel.setBackground(PANEL_BG);
        lowerPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        JPanel lowerActions = new JPanel(new BorderLayout(0, 8));
        lowerActions.setBackground(PANEL_BG);
        lowerActions.add(submitPanel, BorderLayout.CENTER);
        if (isAdmin) {
            JPanel adminActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            adminActions.setBackground(PANEL_BG);
            adminActions.add(removeProjectButton);
            adminActions.add(removeGuideButton);
            lowerActions.add(adminActions, BorderLayout.SOUTH);
        }
        lowerPanel.add(lowerActions, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), lowerPanel);
        splitPane.setResizeWeight(0.58);
        splitPane.setBorder(null);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_BG);
        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSubmittedPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(PANEL_BG);
        JComboBox<String> titleBox = new JComboBox<>();
        JComboBox<String> divBox = new JComboBox<>();
        JComboBox<String> deptBox = new JComboBox<>();
        JCheckBox onlySubmitted = new JCheckBox("Submitted only");
        onlySubmitted.setBackground(PANEL_BG);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setBackground(PANEL_BG);
        filters.setBorder(createSectionBorder("Filters"));
        filters.add(new JLabel("Title:"));
        filters.add(titleBox);
        filters.add(new JLabel("Division:"));
        filters.add(divBox);
        filters.add(new JLabel("Department:"));
        filters.add(deptBox);
        filters.add(onlySubmitted);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Project", "Student", "Group", "Division", "Department", "Status", "Submitted Date", "Teacher Marks", "Final Marks", "Rubric Breakdown"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        JTextArea detailsArea = new JTextArea("Select a submitted project to view description and rubric marks.");
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setBackground(new Color(248, 250, 252));
        detailsArea.setBorder(createSectionBorder("Submission Details"));

        Runnable prepareFilters = () -> {
            Set<String> titles = new TreeSet<>();
            Set<String> divs = new TreeSet<>();
            Set<String> depts = new TreeSet<>();
            titles.add("All");
            divs.add("All");
            depts.add("All");
            for (Assignment a : db.getAssignments()) {
                Project p = db.getProject(a.getProjectId());
                if (p == null || !canReviewSubmittedAssignment(p, a)) continue;
                titles.add(valueOrDash(p.getTitle()));
                User student = db.getUser(a.getStudentUsername());
                divs.add(student == null ? "-" : valueOrDash(student.getDivision()));
                depts.add(student == null ? "-" : valueOrDash(student.getDepartment()));
            }
            refillCombo(titleBox, titles);
            refillCombo(divBox, divs);
            refillCombo(deptBox, depts);
        };

        Runnable reload = () -> {
            model.setRowCount(0);
            String selectedTitle = (String) titleBox.getSelectedItem();
            String selectedDiv = (String) divBox.getSelectedItem();
            String selectedDept = (String) deptBox.getSelectedItem();
            for (Assignment a : db.getAssignments()) {
                Project p = db.getProject(a.getProjectId());
                if (p == null || !canReviewSubmittedAssignment(p, a)) continue;
                User student = db.getUser(a.getStudentUsername());
                String title = valueOrDash(p.getTitle());
                String div = student == null ? "-" : valueOrDash(student.getDivision());
                String dept = student == null ? "-" : valueOrDash(student.getDepartment());
                boolean submitted = a.getSubmissionLink() != null && !a.getSubmissionLink().trim().isEmpty();
                if (selectedTitle != null && !"All".equals(selectedTitle) && !selectedTitle.equals(title)) continue;
                if (selectedDiv != null && !"All".equals(selectedDiv) && !selectedDiv.equals(div)) continue;
                if (selectedDept != null && !"All".equals(selectedDept) && !selectedDept.equals(dept)) continue;
                if (onlySubmitted.isSelected() && !submitted) continue;
                model.addRow(new Object[]{
                        title,
                        a.getStudentUsername(),
                        valueOrDash(a.getGroupId()),
                        div,
                        dept,
                        submitted ? "Submitted" : "Pending",
                        a.getSubmissionDate() == null ? "-" : a.getSubmissionDate().toString(),
                        a.getMarks() == null ? "-" : String.valueOf(a.getMarks()),
                        a.getFinalMarks() == null ? "-" : String.valueOf(a.getFinalMarks()),
                        compactRubricSummary(a)
                });
            }
            detailsArea.setText("Select a submitted project to view description and rubric marks.");
            detailsArea.setCaretPosition(0);
        };

        prepareFilters.run();
        reload.run();

        titleBox.addItemListener(e -> { if (e.getStateChange() == ItemEvent.SELECTED) reload.run(); });
        divBox.addItemListener(e -> { if (e.getStateChange() == ItemEvent.SELECTED) reload.run(); });
        deptBox.addItemListener(e -> { if (e.getStateChange() == ItemEvent.SELECTED) reload.run(); });
        onlySubmitted.addItemListener(e -> reload.run());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                detailsArea.setText("Select a submitted project to view description and rubric marks.");
                detailsArea.setCaretPosition(0);
                return;
            }
            String projectTitle = String.valueOf(table.getValueAt(row, 0));
            String studentName = String.valueOf(table.getValueAt(row, 1));
            Assignment assignment = findAssignment(projectTitle, studentName);
            if (assignment == null) {
                detailsArea.setText("Assignment details are unavailable.");
                detailsArea.setCaretPosition(0);
                return;
            }
            Project project = db.getProject(assignment.getProjectId());
            if (project == null) {
                detailsArea.setText("Project details are unavailable.");
                detailsArea.setCaretPosition(0);
                return;
            }
            boolean submitted = assignment.getSubmissionLink() != null && !assignment.getSubmissionLink().trim().isEmpty();
            detailsArea.setText(
                    "Title: " + valueOrDash(project.getTitle()) + "\n\n" +
                    "Description:\n" + valueOrDash(project.getDescription()) + "\n\n" +
                    "Student: " + assignment.getStudentUsername() + "\n" +
                    "Group: " + valueOrDash(assignment.getGroupId()) + "\n" +
                    "Guide Teacher: " + valueOrDash(project.getGuideTeacher()) + "\n" +
                    "Department: " + valueOrDash(project.getDepartment()) + "\n" +
                    "Due Date: " + (project.getDueDate() == null ? "-" : project.getDueDate().toString()) + "\n" +
                    "Submission Status: " + (submitted ? "Submitted" : "Pending") + "\n" +
                    "Submitted Date: " + (assignment.getSubmissionDate() == null ? "-" : assignment.getSubmissionDate().toString()) + "\n" +
                    "Teacher Marks: " + (assignment.getMarks() == null ? "-" : assignment.getMarks()) + "\n" +
                    "Final Marks: " + (assignment.getFinalMarks() == null ? "-" : assignment.getFinalMarks()) + "\n\n" +
                    buildRubricSummary(assignment, project)
            );
            detailsArea.setCaretPosition(0);
        });

        JButton openLink = new JButton("Open Submission Link");
        JButton marksButton = new JButton("teacher".equalsIgnoreCase(user.getRole()) ? "Enter Rubric Marks" : "Set Final Marks");
        marksButton.setVisible("teacher".equalsIgnoreCase(user.getRole()) || "admin".equalsIgnoreCase(user.getRole()));
        openLink.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a row first.");
                return;
            }
            Assignment assignment = findAssignment((String) table.getValueAt(row, 0), (String) table.getValueAt(row, 1));
            if (assignment == null || assignment.getSubmissionLink() == null || assignment.getSubmissionLink().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "No submission link available.");
                return;
            }
            try {
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(new URI(assignment.getSubmissionLink()));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to open link.");
            }
        });
        marksButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a row first.");
                return;
            }
            Assignment assignment = findAssignment((String) table.getValueAt(row, 0), (String) table.getValueAt(row, 1));
            if (assignment == null) {
                JOptionPane.showMessageDialog(this, "Assignment not found.");
                return;
            }
            Project project = db.getProject(assignment.getProjectId());
            if (project == null) {
                JOptionPane.showMessageDialog(this, "Project not found.");
                return;
            }
            if ("teacher".equalsIgnoreCase(user.getRole())) {
                showTeacherRubricDialog(project, assignment);
            } else if ("admin".equalsIgnoreCase(user.getRole())) {
                showAdminFinalMarksDialog(project, assignment);
            }
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setBackground(PANEL_BG);
        styleButton(openLink, new Color(59, 130, 246));
        styleButton(marksButton, ACCENT);
        actions.add(marksButton);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(openLink);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(table),
                new JScrollPane(detailsArea)
        );
        splitPane.setResizeWeight(0.62);
        splitPane.setBorder(null);

        panel.add(filters, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void refillCombo(JComboBox<String> box, Set<String> values) {
        Object previous = box.getSelectedItem();
        box.removeAllItems();
        for (String value : values) box.addItem(value);
        if (previous != null) box.setSelectedItem(previous);
        if (box.getSelectedIndex() < 0 && box.getItemCount() > 0) box.setSelectedIndex(0);
    }

    private Assignment findAssignmentByProjectId(String projectId, String studentName) {
        for (Assignment a : db.getAssignments()) {
            if (a.getProjectId().equals(projectId) && a.getStudentUsername().equalsIgnoreCase(studentName)) return a;
        }
        return null;
    }

    private Assignment findAssignment(String projectTitle, String studentName) {
        for (Assignment a : db.getAssignments()) {
            Project p = db.getProject(a.getProjectId());
            if (p != null && projectTitle.equals(valueOrDash(p.getTitle())) && studentName.equalsIgnoreCase(a.getStudentUsername())) return a;
        }
        return null;
    }

    private Project findProjectByTitle(String projectTitle) {
        for (Project project : db.getProjects()) {
            if (projectTitle.equals(valueOrDash(project.getTitle()))) return project;
        }
        return null;
    }

    private List<Rubric> parseRubrics(String text) {
        List<Rubric> rubrics = new ArrayList<>();
        if (text == null) return rubrics;
        String[] lines = text.split("\\r?\\n");
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("=");
            if (parts.length != 2) continue;
            String name = parts[0].trim();
            int marks;
            try {
                marks = Integer.parseInt(parts[1].trim());
            } catch (NumberFormatException ex) {
                continue;
            }
            if (!name.isEmpty() && marks >= 0) rubrics.add(new Rubric(name, marks));
        }
        return rubrics;
    }

    private String buildRubricSummary(Assignment assignment, Project project) {
        StringBuilder sb = new StringBuilder("Rubrics:\n");
        List<Rubric> rubrics = project.getRubrics();
        List<RubricScore> scores = assignment == null ? new ArrayList<>() : assignment.getRubricScores();
        if (rubrics.isEmpty()) return sb.append("No rubrics configured.").toString();
        for (Rubric rubric : rubrics) {
            RubricScore matched = null;
            for (RubricScore score : scores) {
                if (rubric.getName().equalsIgnoreCase(score.getRubricName())) {
                    matched = score;
                    break;
                }
            }
            sb.append("- ").append(rubric.getName())
                    .append(" (").append(rubric.getMaxMarks()).append(")");
            if (matched != null) sb.append(": ").append(matched.getAwardedMarks());
            sb.append("\n");
        }
        return sb.toString();
    }

    private String compactRubricSummary(Assignment assignment) {
        List<RubricScore> scores = assignment == null ? new ArrayList<>() : assignment.getRubricScores();
        if (scores.isEmpty()) return "-";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < scores.size(); i++) {
            RubricScore score = scores.get(i);
            if (i > 0) sb.append(" | ");
            sb.append(score.getRubricName())
                    .append(": ")
                    .append(score.getAwardedMarks())
                    .append("/")
                    .append(score.getRubricMaxMarks());
        }
        return sb.toString();
    }

    private boolean isTeacherAssignedProject(Project p) {
        return "teacher".equalsIgnoreCase(user.getRole())
                && user.getUsername() != null
                && user.getUsername().equalsIgnoreCase(p.getGuideTeacher() == null ? "" : p.getGuideTeacher());
    }

    private boolean canReviewSubmittedAssignment(Project p, Assignment a) {
        if ("admin".equalsIgnoreCase(user.getRole())) {
            return a.getSubmissionLink() != null && !a.getSubmissionLink().trim().isEmpty();
        }
        if ("teacher".equalsIgnoreCase(user.getRole())) {
            return isTeacherAssignedProject(p) && a.getSubmissionLink() != null && !a.getSubmissionLink().trim().isEmpty();
        }
        return canViewAssignment(p);
    }

    private void showTeacherRubricDialog(Project project, Assignment assignment) {
        List<Rubric> rubrics = project.getRubrics();
        if (rubrics.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No rubrics configured for this project.");
            return;
        }
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.LINE_END;

        List<JTextField> fields = new ArrayList<>();
        for (Rubric rubric : rubrics) {
            panel.add(new JLabel(rubric.getName() + " (" + rubric.getMaxMarks() + "):"), c);
            JTextField field = new JTextField(8);
            for (RubricScore score : assignment.getRubricScores()) {
                if (rubric.getName().equalsIgnoreCase(score.getRubricName())) field.setText(String.valueOf(score.getAwardedMarks()));
            }
            c.gridx = 1;
            c.anchor = GridBagConstraints.LINE_START;
            panel.add(field, c);
            fields.add(field);
            c.gridx = 0;
            c.gridy++;
            c.anchor = GridBagConstraints.LINE_END;
        }
        int ok = JOptionPane.showConfirmDialog(this, panel, "Enter Rubric Marks", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        List<RubricScore> rubricScores = new ArrayList<>();
        for (int i = 0; i < rubrics.size(); i++) {
            Rubric rubric = rubrics.get(i);
            int awarded;
            try {
                awarded = Integer.parseInt(fields.get(i).getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Enter valid marks for all rubrics.");
                return;
            }
            if (awarded < 0 || awarded > rubric.getMaxMarks()) {
                JOptionPane.showMessageDialog(this, "Marks for " + rubric.getName() + " must be between 0 and " + rubric.getMaxMarks() + ".");
                return;
            }
            rubricScores.add(new RubricScore(rubric.getName(), rubric.getMaxMarks(), awarded));
        }
        db.assignRubricMarks(project.getId(), assignment.getStudentUsername(), rubricScores);
        JOptionPane.showMessageDialog(this, "Teacher marks saved.");
    }

    private void showAdminFinalMarksDialog(Project project, Assignment assignment) {
        JTextField finalMarksField = new JTextField(10);
        if (assignment.getFinalMarks() != null) finalMarksField.setText(String.valueOf(assignment.getFinalMarks()));
        JTextArea info = new JTextArea(buildRubricSummary(assignment, project) +
                "\nTeacher Total: " + (assignment.getMarks() == null ? "-" : assignment.getMarks()));
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.add(new JScrollPane(info), BorderLayout.CENTER);
        JPanel fieldPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fieldPanel.add(new JLabel("Final Marks:"));
        fieldPanel.add(finalMarksField);
        panel.add(fieldPanel, BorderLayout.SOUTH);
        int ok = JOptionPane.showConfirmDialog(this, panel, "Set Final Marks", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        int finalMarks;
        try {
            finalMarks = Integer.parseInt(finalMarksField.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid final marks value.");
            return;
        }
        if (finalMarks < 0 || finalMarks > project.getMaxMarks()) {
            JOptionPane.showMessageDialog(this, "Final marks must be between 0 and " + project.getMaxMarks() + ".");
            return;
        }
        db.assignFinalMarks(project.getId(), assignment.getStudentUsername(), finalMarks);
        JOptionPane.showMessageDialog(this, "Final marks saved.");
    }

    private boolean isProjectVisible(Project p) {
        if (p == null) return false;
        if ("admin".equalsIgnoreCase(user.getRole())) return true;
        return p.getDepartment() != null && p.getDepartment().equalsIgnoreCase(user.getDepartment());
    }

    private boolean canViewAssignment(Project p) {
        if ("admin".equalsIgnoreCase(user.getRole())) return true;
        if ("teacher".equalsIgnoreCase(user.getRole())) {
            return isTeacherAssignedProject(p);
        }
        return p.getDepartment() != null && p.getDepartment().equalsIgnoreCase(user.getDepartment());
    }

    private String valueOrDash(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }

    private Border createSectionBorder(String title) {
        javax.swing.border.TitledBorder titled = BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8),
                title
        );
        titled.setTitleColor(new Color(30, 41, 59));
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254)),
                titled
        );
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    private void styleNavButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(new Color(30, 41, 59));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(148, 163, 184)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        button.setHorizontalAlignment(SwingConstants.LEFT);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(new Color(191, 219, 254));
        table.setSelectionForeground(new Color(15, 23, 42));
        table.getTableHeader().setBackground(new Color(219, 234, 254));
        table.getTableHeader().setForeground(new Color(30, 64, 175));
    }
}
