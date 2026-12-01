package view;

import dao.UserDAO;
import model.User;
import util.UserSession;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Halaman login SIKURSUS Desktop (tampilan sesuai Praktikum 11). */
public class LoginFrame extends JFrame {

    private final Color warnaJudul = new Color(139, 46, 31);
    private final Color warnaLogin = new Color(176, 58, 46);
    private final Color warnaKeluar = new Color(220, 53, 69);

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnKeluar;

    private final UserDAO dao = new UserDAO();

    public LoginFrame() {
        setTitle("Login - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(405, 380);
        setResizable(false);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel p = new JPanel(null);
        p.setBackground(new Color(245, 245, 245));

        JLabel judul = new JLabel("SIKURSUS Desktop", SwingConstants.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 24));
        judul.setForeground(warnaJudul);
        judul.setBounds(0, 30, 405, 36);

        JLabel sub = new JLabel("Sistem Informasi Manajemen Kursus & Pelatihan", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setBounds(0, 70, 405, 20);

        JLabel petunjuk = new JLabel("Masukkan akun SIKURSUS", SwingConstants.CENTER);
        petunjuk.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        petunjuk.setForeground(Color.GRAY);
        petunjuk.setBounds(0, 105, 405, 20);

        JLabel lu = new JLabel("Username");
        lu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lu.setBounds(45, 140, 200, 20);
        txtUsername = new JTextField();
        txtUsername.setBounds(45, 165, 315, 24);

        JLabel lp = new JLabel("Password");
        lp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lp.setBounds(45, 200, 200, 20);
        txtPassword = new JPasswordField();
        JPanel panelPassword = util.EyeToggle.wrap(txtPassword);
        panelPassword.setBounds(45, 225, 315, 24);

        btnLogin = tombol("Login", warnaLogin);
        btnLogin.setBounds(70, 285, 100, 32);
        btnKeluar = tombol("Keluar", warnaKeluar);
        btnKeluar.setBounds(235, 285, 100, 32);

        p.add(judul);
        p.add(sub);
        p.add(petunjuk);
        p.add(lu);
        p.add(txtUsername);
        p.add(lp);
        p.add(panelPassword);
        p.add(btnLogin);
        p.add(btnKeluar);
        setContentPane(p);

        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> prosesLogin());
        btnKeluar.addActionListener(e -> System.exit(0));
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        return b;
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!",
                    "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User u = dao.login(username, password);
            if (u == null) {
                JOptionPane.showMessageDialog(this,
                        "Login gagal! Username/password salah atau akun nonaktif.",
                        "Login", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtPassword.requestFocus();
                return;
            }
            UserSession.login(u);
            new DashboardFrame().setVisible(true);
            dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat terhubung ke database:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
