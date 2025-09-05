import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class OnlineQuizApp {
    static Connection conn;

    public static void main(String[] args) {
        try {
            // use absolute path if needed
            conn = DriverManager.getConnection("jdbc:sqlite:quiz_app.db");
            setupDatabase();
            SwingUtilities.invokeLater(() -> new LoginFrame());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void setupDatabase() throws SQLException {
        Statement st = conn.createStatement();

        st.execute("CREATE TABLE IF NOT EXISTS users(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT UNIQUE," +
                "password TEXT," +
                "is_admin INTEGER DEFAULT 0)");

        st.execute("CREATE TABLE IF NOT EXISTS quizzes(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT," +
                "topic TEXT)");

        st.execute("CREATE TABLE IF NOT EXISTS questions(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "quiz_id INTEGER," +
                "title TEXT," +
                "options TEXT," +          // pipe | separated
                "correct_indices TEXT," +  // comma separated
                "FOREIGN KEY(quiz_id) REFERENCES quizzes(id))");

        st.execute("CREATE TABLE IF NOT EXISTS results(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER," +
                "quiz_id INTEGER," +
                "score INTEGER," +
                "total INTEGER," +
                "taken_at DATETIME DEFAULT CURRENT_TIMESTAMP)");
    }
}

// ================= LOGIN FRAME =================
class LoginFrame extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;

    LoginFrame() {
        setTitle("Login");
        setSize(300, 180);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        JButton loginBtn = new JButton("Login");
        JButton signUpBtn = new JButton("Sign Up");
        panel.add(loginBtn);
        panel.add(signUpBtn);

        add(panel);

        loginBtn.addActionListener(e -> login());
        signUpBtn.addActionListener(e -> {
            dispose();
            new SignUpFrame();
        });

        setVisible(true);
    }

    void login() {
        String uname = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();
        try {
            PreparedStatement ps = OnlineQuizApp.conn.prepareStatement(
                    "SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, uname);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("id");
                boolean isAdmin = rs.getInt("is_admin") == 1;
                JOptionPane.showMessageDialog(this, "Login successful!");
                dispose();
                new DashboardFrame(userId, uname, isAdmin);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}

// ================= SIGNUP FRAME =================
class SignUpFrame extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;

    SignUpFrame() {
        setTitle("Sign Up");
        setSize(300, 180);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        JButton signUpBtn = new JButton("Sign Up");
        JButton backBtn = new JButton("Back");
        panel.add(signUpBtn);
        panel.add(backBtn);

        add(panel);

        signUpBtn.addActionListener(e -> signup());
        backBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }

    void signup() {
        String uname = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        if (uname.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password");
            return;
        }

        try (PreparedStatement insert = OnlineQuizApp.conn.prepareStatement(
                "INSERT INTO users(username,password,is_admin) VALUES(?,?,0)")) {
            insert.setString(1, uname);
            insert.setString(2, pass);
            insert.executeUpdate();

            JOptionPane.showMessageDialog(this, "Signup successful! Please log in.");
            dispose();
            new LoginFrame();

        } catch (SQLException ex) {
            if (ex.getMessage().contains("UNIQUE")) {
                JOptionPane.showMessageDialog(this, "Username already exists. Choose another.");
            } else {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
}

// ================= DASHBOARD =================
class DashboardFrame extends JFrame {
    int userId;
    String username;
    boolean isAdmin;

    DashboardFrame(int userId, String username, boolean isAdmin) {
        this.userId = userId;
        this.username = username;
        this.isAdmin = isAdmin;

        setTitle("Dashboard - " + username);
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 1, 5, 5));
        JLabel welcome = new JLabel("Welcome, " + username, SwingConstants.CENTER);
        panel.add(welcome);

        JButton takeQuizBtn = new JButton("Take Quiz");
        JButton viewResultsBtn = new JButton("View Results");
        JButton leaderboardBtn = new JButton("Leaderboard");
        JButton manageQuizBtn = new JButton("Manage Quizzes");

        panel.add(takeQuizBtn);
        panel.add(viewResultsBtn);
        panel.add(leaderboardBtn);

        if (isAdmin) panel.add(manageQuizBtn);

        add(panel);

        takeQuizBtn.addActionListener(e -> new QuizPanel(userId));
        viewResultsBtn.addActionListener(e -> new ResultsPanel(userId));
        leaderboardBtn.addActionListener(e -> new LeaderboardPanel());
        manageQuizBtn.addActionListener(e -> new ManageQuizPanel());

        setVisible(true);
    }
}

// ================= PANELS =================
class QuizPanel extends JFrame {
    QuizPanel(int userId) {
        setTitle("Take Quiz");
        setSize(400, 300);
        setLocationRelativeTo(null);
        add(new JLabel("Quiz Taking Module (to implement)", SwingConstants.CENTER));
        setVisible(true);
    }
}

class ResultsPanel extends JFrame {
    ResultsPanel(int userId) {
        setTitle("View Results");
        setSize(400, 300);
        setLocationRelativeTo(null);
        add(new JLabel("Results Module (to implement)", SwingConstants.CENTER));
        setVisible(true);
    }
}

class LeaderboardPanel extends JFrame {
    LeaderboardPanel() {
        setTitle("Leaderboard");
        setSize(400, 300);
        setLocationRelativeTo(null);
        add(new JLabel("Leaderboard Module (to implement)", SwingConstants.CENTER));
        setVisible(true);
    }
}

class ManageQuizPanel extends JFrame {
    ManageQuizPanel() {
        setTitle("Manage Quizzes");
        setSize(400, 300);
        setLocationRelativeTo(null);
        add(new JLabel("Quiz Management Module (to implement)", SwingConstants.CENTER));
        setVisible(true);
    }
}
