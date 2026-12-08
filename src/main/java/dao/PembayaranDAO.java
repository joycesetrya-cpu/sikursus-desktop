package dao;

import config.Database;
import model.Pembayaran;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PembayaranDAO {

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        Pembayaran p = new Pembayaran();
        p.setIdPembayaran(rs.getInt("id_pembayaran"));
        p.setIdPendaftaran(rs.getInt("id_pendaftaran"));
        p.setNamaPeserta(rs.getString("nama"));
        p.setNim(rs.getString("nim"));
        p.setNamaKursus(rs.getString("nama_kursus"));
        p.setNamaKelas(rs.getString("nama_kelas"));
        p.setTanggalBayar(rs.getString("tanggal_bayar"));
        p.setNominal(rs.getDouble("nominal"));
        p.setMetode(rs.getString("metode"));
        p.setStatus(rs.getString("status"));
        return p;
    }

    public List<String> getDaftarPendaftar() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT pd.id_pendaftaran, ps.nama, kl.nama_kelas " +
                     "FROM pendaftaran pd " +
                     "JOIN peserta ps ON pd.id_peserta = ps.id_peserta " +
                     "JOIN kelas kl ON pd.id_kelas = kl.id_kelas " +
                     "ORDER BY pd.id_pendaftaran ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add("#" + rs.getInt("id_pendaftaran") + " - " +
                         rs.getString("nama") + " / " + rs.getString("nama_kelas"));
            }
        } catch (SQLException e) {
            System.err.println("Gagal memuat pendaftar: " + e.getMessage());
        }
        return list;
    }

    public List<Pembayaran> findAll() {
        return search("");
    }

    public List<Pembayaran> search(String keyword) {
        List<Pembayaran> data = new ArrayList<>();
        String sql = "SELECT pb.id_pembayaran, pb.id_pendaftaran, ps.nama, ps.nim, " +
                     "kr.nama_kursus, kl.nama_kelas, pb.tanggal_bayar, pb.nominal, pb.metode, pb.status " +
                     "FROM pembayaran pb " +
                     "JOIN pendaftaran pd ON pb.id_pendaftaran = pd.id_pendaftaran " +
                     "JOIN peserta ps ON pd.id_peserta = ps.id_peserta " +
                     "JOIN kelas kl ON pd.id_kelas = kl.id_kelas " +
                     "JOIN kursus kr ON kl.id_kursus = kr.id_kursus " +
                     "WHERE ps.nama LIKE ? OR ps.nim LIKE ? OR kl.nama_kelas LIKE ? " +
                     "OR pb.metode LIKE ? OR pb.status LIKE ? " +
                     "ORDER BY pb.id_pembayaran DESC";
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal membaca pembayaran: " + e.getMessage());
        }
        return data;
    }

    public boolean insert(Pembayaran p) {
        String sql = "INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdPendaftaran());
            ps.setString(2, p.getTanggalBayar());
            ps.setDouble(3, p.getNominal());
            ps.setString(4, p.getMetode());
            ps.setString(5, p.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menyimpan pembayaran: " + e.getMessage());
            return false;
        }
    }

    public boolean update(Pembayaran p) {
        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, nominal=?, metode=?, status=? " +
                     "WHERE id_pembayaran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdPendaftaran());
            ps.setString(2, p.getTanggalBayar());
            ps.setDouble(3, p.getNominal());
            ps.setString(4, p.getMetode());
            ps.setString(5, p.getStatus());
            ps.setInt(6, p.getIdPembayaran());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal mengubah pembayaran: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int idPembayaran) {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menghapus pembayaran: " + e.getMessage());
            return false;
        }
    }
}