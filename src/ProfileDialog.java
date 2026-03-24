import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import models.User;

public class ProfileDialog extends JDialog {
    private final DBHelper db;
    private final User user;

    public ProfileDialog(JFrame owner, DBHelper db, User user) {
        super(owner, "Profile - " + user.getUsername(), true);
        this.db = db; this.user = user;
        init();
    }

    private void init() {
        setSize(520, 400);
        setMinimumSize(new Dimension(500, 380));
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(248, 250, 252));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.LINE_END;

        JLabel nameL = new JLabel("Username:");
        JLabel nameV = new JLabel(user.getUsername());
        JLabel deptL = new JLabel("Department:");
        JLabel deptV = new JLabel(user.getDepartment());
        p.add(nameL, c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        p.add(nameV, c);

        c.gridx = 0;
        c.gridy++;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.LINE_END;
        p.add(deptL, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        p.add(deptV, c);

        JTextField prnF = new JTextField(18);
        JTextField divF = new JTextField(18);
        JTextField groupF = new JTextField(18);
        boolean isStudent = user.getRole()!=null && user.getRole().equalsIgnoreCase("student");
        if (isStudent) {
            c.gridx = 0;
            c.gridy++;
            c.anchor = GridBagConstraints.LINE_END;
            c.fill = GridBagConstraints.NONE;
            c.weightx = 0;
            p.add(new JLabel("PRN No:"), c);
            c.gridx = 1;
            c.anchor = GridBagConstraints.LINE_START;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            prnF.setText(user.getPrn()==null?"":user.getPrn());
            p.add(prnF, c);

            c.gridx = 0;
            c.gridy++;
            c.anchor = GridBagConstraints.LINE_END;
            c.fill = GridBagConstraints.NONE;
            c.weightx = 0;
            p.add(new JLabel("Division:"), c);
            c.gridx = 1;
            c.anchor = GridBagConstraints.LINE_START;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            divF.setText(user.getDivision()==null?"":user.getDivision());
            p.add(divF, c);

            c.gridx = 0;
            c.gridy++;
            c.anchor = GridBagConstraints.LINE_END;
            c.fill = GridBagConstraints.NONE;
            c.weightx = 0;
            p.add(new JLabel("Group ID:"), c);
            c.gridx = 1;
            c.anchor = GridBagConstraints.LINE_START;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            groupF.setText(user.getGroupId()==null?"":user.getGroupId());
            p.add(groupF, c);
        }

        c.gridx = 0;
        c.gridy++;
        c.anchor = GridBagConstraints.LINE_END;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        p.add(new JLabel("Phone:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        JTextField phoneF = new JTextField(user.getPhone()==null?"":user.getPhone(), 18);
        p.add(phoneF, c);

        c.gridx = 0;
        c.gridy++;
        c.anchor = GridBagConstraints.LINE_END;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        p.add(new JLabel("Email:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        JTextField emailF = new JTextField(user.getEmail()==null?"":user.getEmail(), 18);
        p.add(emailF, c);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setBackground(new Color(248, 250, 252));
        actions.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);
        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);
        JButton save = new JButton("Save");
        styleButton(save, new Color(16, 185, 129));
        save.addActionListener(e -> {
            // Only update prn/div/group for students
            String prn = isStudent ? prnF.getText().trim() : user.getPrn();
            String div = isStudent ? divF.getText().trim() : user.getDivision();
            String gid = isStudent ? groupF.getText().trim() : user.getGroupId();
            db.updateUserProfile(user.getUsername(), prn, phoneF.getText().trim(), div, emailF.getText().trim(), gid);
            JOptionPane.showMessageDialog(this, "Profile saved.");
            dispose();
        });
        JButton close = new JButton("Close");
        styleButton(close, new Color(59, 130, 246));
        close.addActionListener(e -> dispose());
        JButton logout = new JButton("Logout");
        styleButton(logout, new Color(245, 158, 11));
        logout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Logout now?", "Logout", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                new LoginFrame(db).setVisible(true);
                // close owner (dashboard) as well
                if (getOwner() instanceof JFrame) ((JFrame)getOwner()).dispose();
                dispose();
            }
        });

        leftActions.add(logout);
        rightActions.add(save); rightActions.add(close);
        actions.add(leftActions, BorderLayout.WEST);
        actions.add(rightActions, BorderLayout.EAST);

        add(p, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
    }
}
