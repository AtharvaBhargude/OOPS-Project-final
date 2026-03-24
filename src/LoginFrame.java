import javax.swing.*;
import java.awt.*;
import models.User;

public class LoginFrame extends JFrame {
    private static final Color PAGE_BG = new Color(239, 246, 255);
    private static final Color CARD_BG = new Color(255, 255, 255);
    private static final Color HEADER_BG = new Color(37, 99, 235);
    private static final Color HEADER_TEXT = Color.WHITE;
    private static final Color ACCENT = new Color(16, 185, 129);
    private static final Color ACCENT_ALT = new Color(245, 158, 11);

    private final DBHelper db;

    public LoginFrame(DBHelper db) {
        super("Project Management");
        this.db = db;
        init();
    }

    private void init() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(580, 420);
        setMinimumSize(new Dimension(540, 380));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.setBackground(PAGE_BG);

        JLabel title = new JLabel("Project Management System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setForeground(HEADER_TEXT);

        JLabel subtitle = new JLabel("Sign in or create an account to continue.");
        subtitle.setForeground(new Color(219, 234, 254));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 64, 175)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Login", buildLoginPanel());
        tabs.addTab("Sign Up", buildSignupPanel());

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_BG);
        card.setPreferredSize(new Dimension(460, 300));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(147, 197, 253)),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        card.add(header, BorderLayout.NORTH);
        card.add(tabs, BorderLayout.CENTER);

        JPanel centered = new JPanel(new GridBagLayout());
        centered.setBackground(PAGE_BG);
        centered.add(card);

        root.add(centered, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));
        panel.setBackground(CARD_BG);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.LINE_END;

        JLabel userLbl = new JLabel("Username:");
        JTextField userField = new JTextField(18);
        JLabel passLbl = new JLabel("Password:");
        JPasswordField passField = new JPasswordField(18);

        form.add(userLbl, c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(userField, c);

        c.gridx = 0;
        c.gridy = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.LINE_END;
        form.add(passLbl, c);

        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(passField, c);

        JButton loginBtn = new JButton("Login");
        styleButton(loginBtn, ACCENT);
        loginBtn.setPreferredSize(new Dimension(140, 34));
        loginBtn.addActionListener(e -> {
            String u = userField.getText().trim();
            String pw = new String(passField.getPassword());
            if (u.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password.");
                return;
            }
            if (db.validateLogin(u, pw)) {
                User user = db.getUser(u);
                SwingUtilities.invokeLater(() -> new DashboardFrame(db, user).setVisible(true));
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.");
            }
        });
        getRootPane().setDefaultButton(loginBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actions.setBackground(CARD_BG);
        actions.add(loginBtn);

        panel.add(form, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildSignupPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));
        panel.setBackground(CARD_BG);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.LINE_END;

        JTextField userField = new JTextField(18);
        JPasswordField passField = new JPasswordField(18);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"student", "teacher", "admin"});
        JTextField deptField = new JTextField(18);

        form.add(new JLabel("Username:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(userField, c);

        c.gridx = 0;
        c.gridy = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.LINE_END;
        form.add(new JLabel("Password:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(passField, c);

        c.gridx = 0;
        c.gridy = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.LINE_END;
        form.add(new JLabel("Role:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(roleBox, c);

        c.gridx = 0;
        c.gridy = 3;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.LINE_END;
        form.add(new JLabel("Department:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(deptField, c);

        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        c.weightx = 0;
        c.weighty = 1;
        c.fill = GridBagConstraints.VERTICAL;
        form.add(Box.createVerticalStrut(10), c);

        JButton signupBtn = new JButton("Create Account");
        styleButton(signupBtn, ACCENT_ALT);
        signupBtn.setPreferredSize(new Dimension(160, 34));
        signupBtn.addActionListener(e -> {
            String u = userField.getText().trim();
            String pw = new String(passField.getPassword());
            String role = (String) roleBox.getSelectedItem();
            String dept = deptField.getText().trim();
            if (u.isEmpty() || pw.isEmpty() || dept.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }
            boolean ok = db.addUser(u, pw, role, dept);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Sign up successful. You can now log in.");
            } else {
                JOptionPane.showMessageDialog(this, "Username already exists.");
            }
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        actions.setBackground(CARD_BG);
        actions.add(signupBtn);

        panel.add(form, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
    }
}
