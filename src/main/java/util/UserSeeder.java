package util;

import dao.UserDAO;

import java.sql.SQLException;

/**
 * Menyiapkan tabel users dan akun awal.
 * Akun yang sudah ada TIDAK diubah, sehingga data lama tetap aman.
 *   admin    / admin123
 *   operator / operator123
 */
public final class UserSeeder {

    private UserSeeder() {
    }

    public static void jalankan() throws SQLException {
        UserDAO dao = new UserDAO();
        dao.siapkanSkema();

        if (!dao.ada("admin")) {
            dao.insert("admin", "admin123", "ADMIN",
                    "Administrator", "admin@gmail.com", "081234567890");
        }
        if (!dao.ada("operator")) {
            dao.insert("operator", "operator123", "OPERATOR",
                    "Operator SIKURSUS", "operator@gmail.com", "08123456789");
        }
    }
}
