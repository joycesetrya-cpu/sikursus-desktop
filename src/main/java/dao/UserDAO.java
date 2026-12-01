package dao;

import config.Database;
import model.User;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Akses database untuk tabel users (login, profil, ganti password). */
public class UserDAO {

    private static final String KOLOM =
            "id_user, username, password_hash, role, aktif, "
            + "nama_lengkap, email, no_hp, foto_profil";

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id_user"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        u.setAktif(rs.getInt("aktif") == 1);
        u.setNamaLengkap(rs.getString("nama_lengkap"));
        u.setEmail(rs.getString("email"));
        u.setNoHp(rs.getString("no_hp"));
        u.setFoto(rs.getBytes("foto_profil"));
        return u;
    }

    // ==============================
    // SKEMA: buat tabel / tambah kolom profil jika belum ada
    // ==============================
    public void siapkanSkema() throws SQLException {
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "id_user INT AUTO_INCREMENT PRIMARY KEY, "
                    + "username VARCHAR(50) NOT NULL UNIQUE, "
                    + "password_hash VARCHAR(255) NOT NULL, "
                    + "role VARCHAR(20) NOT NULL, "
                    + "aktif TINYINT(1) NOT NULL DEFAULT 1)");

            tambahKolomJikaBelum(conn, "nama_lengkap", "VARCHAR(100) NULL");
            tambahKolomJikaBelum(conn, "email", "VARCHAR(100) NULL");
            tambahKolomJikaBelum(conn, "no_hp", "VARCHAR(20) NULL");
            tambahKolomJikaBelum(conn, "foto_profil", "MEDIUMBLOB NULL");
        }
    }

    private void tambahKolomJikaBelum(Connection conn, String kolom, String definisi)
            throws SQLException {
        String cek = "SELECT COUNT(*) FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' "
                + "AND COLUMN_NAME = ?";
        try (PreparedStatement ps = conn.prepareStatement(cek)) {
            ps.setString(1, kolom);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
        }
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("ALTER TABLE users ADD COLUMN " + kolom + " " + definisi);
        }
    }

    public int jumlahUser() throws SQLException {
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean ada(String username) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT 1 FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(String username, String passwordPlain, String role,
            String nama, String email, String noHp) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role, aktif, "
                + "nama_lengkap, email, no_hp) VALUES (?, ?, ?, 1, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(passwordPlain));
            ps.setString(3, role);
            ps.setString(4, nama);
            ps.setString(5, email);
            ps.setString(6, noHp);
            return ps.executeUpdate() > 0;
        }
    }

    // ==============================
    // LOGIN
    // ==============================
    public User cariByUsername(String username) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM users WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public User cariById(int id) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM users WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** @return user jika username+password benar dan akun aktif; selain itu null. */
    public User login(String username, String password) throws SQLException {
        User u = cariByUsername(username);
        if (u == null || !u.isAktif()) {
            return null;
        }
        if (!PasswordUtil.verify(password, u.getPasswordHash())) {
            return null;
        }
        if (PasswordUtil.needsRehash(u.getPasswordHash())) {
            simpanHashBaru(u.getId(), PasswordUtil.hash(password));
        }
        return cariById(u.getId());
    }

    // ==============================
    // EDIT PROFIL
    // ==============================
    /**
     * Mengubah nama, email, no HP.
     * @param ubahFoto true jika foto ikut diperbarui (foto boleh null = hapus foto)
     */
    public boolean updateProfil(int idUser, String nama, String email, String noHp,
            boolean ubahFoto, byte[] foto) throws SQLException {

        String sql = ubahFoto
                ? "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, foto_profil=? WHERE id_user=?"
                : "UPDATE users SET nama_lengkap=?, email=?, no_hp=? WHERE id_user=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, email);
            ps.setString(3, noHp);
            if (ubahFoto) {
                if (foto == null) {
                    ps.setNull(4, java.sql.Types.BLOB);
                } else {
                    ps.setBytes(4, foto);
                }
                ps.setInt(5, idUser);
            } else {
                ps.setInt(4, idUser);
            }
            return ps.executeUpdate() > 0;
        }
    }

    // ==============================
    // GANTI PASSWORD
    // ==============================
    public boolean cekPasswordLama(int idUser, String passwordLama) throws SQLException {
        User u = cariById(idUser);
        return u != null && PasswordUtil.verify(passwordLama, u.getPasswordHash());
    }

    /** Menyimpan password baru (di-hash terlebih dahulu). */
    public boolean gantiPassword(int idUser, String passwordBaru) throws SQLException {
        return simpanHashBaru(idUser, PasswordUtil.hash(passwordBaru));
    }

    private boolean simpanHashBaru(int idUser, String hash) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE users SET password_hash=? WHERE id_user=?")) {
            ps.setString(1, hash);
            ps.setInt(2, idUser);
            return ps.executeUpdate() > 0;
        }
    }
}
