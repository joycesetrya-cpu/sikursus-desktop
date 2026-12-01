package app;

import util.UserSeeder;
import view.LoginFrame;

import javax.swing.*;

/** Titik masuk aplikasi SIKURSUS Desktop: siapkan database lalu tampilkan login. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UserSeeder.jalankan();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Tidak dapat terhubung ke database db_sikursus.\n"
                        + "Pastikan MySQL (XAMPP) sudah aktif dan database db_sikursus ada.\n\n"
                        + e.getMessage(),
                        "Koneksi Database Gagal", JOptionPane.ERROR_MESSAGE);
            }
            new LoginFrame().setVisible(true);
        });
    }
}
