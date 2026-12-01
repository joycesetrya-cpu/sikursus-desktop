package view;

import dao.UserDAO;
import model.User;
import util.UserSession;
import util.ValidasiProfil;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.sql.SQLException;

/**
 * UAS I - Profil Saya.
 * Data diambil langsung dari session user yang sedang login.
 * Tema warna mengikuti MasterPeserta (ungu).
 */
public class ProfilSayaFrame extends JFrame {

    // WARNA TEMA UNGU (sama dengan MasterPeserta)
    private final Color unguTua = new Color(75, 40, 109);
    private final Color unguUtama = new Color(112, 64, 160);
    private final Color unguMuda = new Color(243, 237, 249);
    private final Color lavender = new Color(220, 205, 238);
    private final Color putih = Color.WHITE;
    private final Color teks = new Color(55, 40, 70);

    private static final int UKURAN_FOTO = 130;

    private final UserDAO dao = new UserDAO();

    // info akun (read-only)
    private JLabel lblUsername;
    private JLabel lblRole;
    private JLabel lblStatus;

    // edit profil
    private JTextField txtNama;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JLabel lblFoto;
    private JButton btnPilihFoto;
    private JButton btnHapusFoto;
    private JButton btnSimpan;

    // ganti password
    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasi;
    private JButton btnGantiPassword;

    // status perubahan foto
    private boolean fotoBerubah = false;
    private byte[] fotoBaru = null;

    public ProfilSayaFrame() {
        setTitle("SIKURSUS Desktop - Profil Saya");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 720);
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);

        initComponents();
        muatDataProfil();
    }

    // ==============================
    // MEMBUAT TAMPILAN
    // ==============================
    private void initComponents() {

        JPanel utama = new JPanel(new BorderLayout(12, 12));
        utama.setBackground(unguMuda);
        utama.setBorder(BorderFactory.createEmptyBorder(15, 18, 12, 18));

        // HEADER
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(unguTua);
        header.setPreferredSize(new Dimension(1000, 80));

        JLabel judul = new JLabel("SISTEM INFORMASI KURSUS (SIKURSUS)", SwingConstants.CENTER);
        judul.setForeground(putih);
        judul.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel subJudul = new JLabel("PROFIL SAYA & PENGATURAN AKUN", SwingConstants.CENTER);
        subJudul.setForeground(lavender);
        subJudul.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(judul);
        header.add(subJudul);

        // ISI: Bagian A (kiri) dan Bagian B (kanan)
        JPanel isi = new JPanel(new GridLayout(1, 2, 14, 0));
        isi.setBackground(unguMuda);
        isi.add(buatBagianA());
        isi.add(buatBagianB());

        // FOOTER: tombol kembali
        JButton btnKembali = new JButton("Kembali ke Dashboard");
        aturTombol(btnKembali, new Color(190, 75, 105));
        btnKembali.setPreferredSize(new Dimension(220, 38));
        btnKembali.addActionListener(e -> dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setBackground(unguMuda);
        footer.add(btnKembali);

        utama.add(header, BorderLayout.NORTH);
        utama.add(isi, BorderLayout.CENTER);
        utama.add(footer, BorderLayout.SOUTH);
        setContentPane(utama);
    }

    private JPanel buatPanel(String judul) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(putih);
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(lavender),
                judul,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                unguTua));
        return p;
    }

    // ---- BAGIAN A: informasi akun + edit profil ----
    private JPanel buatBagianA() {
        JPanel p = buatPanel("Bagian A - Informasi Akun & Edit Profil");
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 12, 7, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // baris foto
        lblFoto = new JLabel("", SwingConstants.CENTER);
        lblFoto.setPreferredSize(new Dimension(UKURAN_FOTO, UKURAN_FOTO));
        lblFoto.setBorder(BorderFactory.createLineBorder(lavender, 2));
        lblFoto.setOpaque(true);
        lblFoto.setBackground(unguMuda);

        btnPilihFoto = new JButton("Pilih Foto...");
        btnHapusFoto = new JButton("Hapus Foto");
        aturTombol(btnPilihFoto, unguUtama);
        aturTombol(btnHapusFoto, new Color(190, 75, 105));

        JLabel ket = new JLabel("Foto Profil Pengguna (JPG / PNG)");
        ket.setFont(new Font("Arial", Font.BOLD, 12));
        ket.setForeground(unguTua);

        JPanel kananFoto = new JPanel(new GridLayout(3, 1, 0, 10));
        kananFoto.setBackground(unguMuda);
        kananFoto.add(ket);
        kananFoto.add(btnPilihFoto);
        kananFoto.add(btnHapusFoto);

        JPanel barisFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        barisFoto.setBackground(unguMuda);
        barisFoto.add(lblFoto);
        barisFoto.add(kananFoto);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        p.add(barisFoto, gbc);
        gbc.gridwidth = 1;

        // info akun (read-only)
        lblUsername = nilaiLabel();
        lblRole = nilaiLabel();
        lblStatus = nilaiLabel();
        tambahBaris(p, gbc, 1, "Username", lblUsername);
        tambahBaris(p, gbc, 2, "Role", lblRole);
        tambahBaris(p, gbc, 3, "Status Akun", lblStatus);

        // data yang dapat diubah
        txtNama = new JTextField();
        txtEmail = new JTextField();
        txtNoHp = new JTextField();
        tambahBaris(p, gbc, 4, "Nama Lengkap", txtNama);
        tambahBaris(p, gbc, 5, "Email", txtEmail);
        tambahBaris(p, gbc, 6, "Nomor HP", txtNoHp);

        btnSimpan = new JButton("Simpan Perubahan");
        aturTombol(btnSimpan, unguTua);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        tombol.setBackground(putih);
        tombol.add(btnSimpan);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.SOUTH;
        p.add(tombol, gbc);

        btnPilihFoto.addActionListener(e -> pilihFoto());
        btnHapusFoto.addActionListener(e -> hapusFoto());
        btnSimpan.addActionListener(e -> simpanProfil());
        return p;
    }

    // ---- BAGIAN B: keamanan & ganti password ----
    private JPanel buatBagianB() {
        JPanel p = buatPanel("Bagian B - Keamanan & Ganti Password");
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtPasswordLama = new JPasswordField();
        txtPasswordBaru = new JPasswordField();
        txtKonfirmasi = new JPasswordField();

        tambahBaris(p, gbc, 0, "Password Lama", util.EyeToggle.wrap(txtPasswordLama));
        tambahBaris(p, gbc, 1, "Password Baru", util.EyeToggle.wrap(txtPasswordBaru));
        tambahBaris(p, gbc, 2, "Konfirmasi Password Baru", util.EyeToggle.wrap(txtKonfirmasi));

        JLabel catatan = new JLabel("<html>"
                + "<i>* Klik ikon mata untuk menampilkan sandi.<br>"
                + "* Password disimpan terenkripsi (PBKDF2 hash).<br>"
                + "* Password baru harus berbeda dari password lama.</i></html>");
        catatan.setFont(new Font("Arial", Font.PLAIN, 11));
        catatan.setForeground(teks);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        p.add(catatan, gbc);

        btnGantiPassword = new JButton("Ganti Password");
        aturTombol(btnGantiPassword, unguUtama);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        tombol.setBackground(putih);
        tombol.add(btnGantiPassword);

        gbc.gridy = 4;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.SOUTH;
        p.add(tombol, gbc);

        btnGantiPassword.addActionListener(e -> gantiPassword());
        return p;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris,
            String label, JComponent komponen) {

        gbc.gridy = baris;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.35;
        gbc.weighty = 0;

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setForeground(unguTua);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        komponen.setPreferredSize(new Dimension(260, 34));
        panel.add(komponen, gbc);
    }

    private JLabel nilaiLabel() {
        JLabel l = new JLabel("-");
        l.setFont(new Font("Arial", Font.BOLD, 14));
        l.setForeground(teks);
        return l;
    }

    private void aturTombol(JButton tombol, Color warna) {
        tombol.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        tombol.setBackground(warna);
        tombol.setForeground(putih);
        tombol.setFont(new Font("Arial", Font.BOLD, 12));
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setOpaque(true);
        tombol.setPreferredSize(new Dimension(165, 36));
    }

    // ==============================
    // MEMUAT DATA DARI SESSION / DATABASE
    // ==============================
    private void muatDataProfil() {
        User sesi = UserSession.getUser();
        if (sesi == null) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada user yang sedang login. Silakan login terlebih dahulu.");
            dispose();
            return;
        }

        User u = sesi;
        try {
            User dariDb = dao.cariById(sesi.getId());
            if (dariDb != null) {
                u = dariDb;
                UserSession.login(dariDb);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal membaca data profil: " + e.getMessage());
        }

        lblUsername.setText(u.getUsername());
        lblRole.setText(u.getRole());
        lblStatus.setText(u.getStatusAkun());
        lblStatus.setForeground(u.isAktif() ? new Color(30, 130, 70) : new Color(190, 50, 60));

        txtNama.setText(nvl(u.getNamaLengkap()));
        txtEmail.setText(nvl(u.getEmail()));
        txtNoHp.setText(nvl(u.getNoHp()));

        fotoBerubah = false;
        fotoBaru = null;
        tampilkanFoto(u.getFoto(), u.getUsername());
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    // ==============================
    // FOTO PROFIL
    // ==============================
    private void tampilkanFoto(byte[] data, String username) {
        BufferedImage img = null;
        if (data != null && data.length > 0) {
            try {
                img = ImageIO.read(new ByteArrayInputStream(data));
            } catch (Exception ignored) {
                img = null;
            }
        }
        if (img == null) {
            lblFoto.setIcon(new ImageIcon(buatInisial(username)));
        } else {
            lblFoto.setIcon(new ImageIcon(skalaKotak(img, UKURAN_FOTO - 6)));
        }
    }

    private Image buatInisial(String username) {
        int s = UKURAN_FOTO - 6;
        BufferedImage b = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(unguUtama);
        g.fillOval(8, 8, s - 16, s - 16);
        g.setColor(putih);
        g.setFont(new Font("Arial", Font.BOLD, 56));
        String t = (username == null || username.isEmpty()) ? "?" : username.substring(0, 1).toUpperCase();
        FontMetrics fm = g.getFontMetrics();
        g.drawString(t, (s - fm.stringWidth(t)) / 2, (s - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
        return b;
    }

    /** Memperkecil gambar agar muat dalam kotak ukuran x ukuran (rasio tetap). */
    private BufferedImage skalaKotak(BufferedImage src, int ukuran) {
        double r = Math.min((double) ukuran / src.getWidth(), (double) ukuran / src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * r));
        int h = Math.max(1, (int) Math.round(src.getHeight() * r));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih Foto Profil");
        fc.setFileFilter(new FileNameExtensionFilter(
                "Gambar (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));

        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = fc.getSelectedFile();
        try {
            BufferedImage img = ImageIO.read(f);
            if (img == null) {
                JOptionPane.showMessageDialog(this,
                        "File yang dipilih bukan gambar yang valid!");
                return;
            }
            BufferedImage kecil = skalaKotak(img, 300);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(kecil, "png", bos);

            fotoBaru = bos.toByteArray();
            fotoBerubah = true;
            lblFoto.setIcon(new ImageIcon(skalaKotak(kecil, UKURAN_FOTO - 6)));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membaca gambar: " + e.getMessage());
        }
    }

    private void hapusFoto() {
        fotoBaru = null;
        fotoBerubah = true;
        tampilkanFoto(null, lblUsername.getText());
    }

    // ==============================
    // BAGIAN A - SIMPAN PERUBAHAN PROFIL
    // ==============================
    private void simpanProfil() {
        User u = UserSession.getUser();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Sesi login tidak ditemukan.");
            return;
        }

        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        String error = ValidasiProfil.cekProfil(nama, email, noHp);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (dao.updateProfil(u.getId(), nama, email, noHp, fotoBerubah, fotoBaru)) {
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui!");
                muatDataProfil(); // ambil ulang dari database & perbarui session
            } else {
                JOptionPane.showMessageDialog(this, "Profil gagal diperbarui!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan profil: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==============================
    // BAGIAN B - GANTI PASSWORD
    // ==============================
    private void gantiPassword() {
        User u = UserSession.getUser();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Sesi login tidak ditemukan.");
            return;
        }

        String lama = new String(txtPasswordLama.getPassword());
        String baru = new String(txtPasswordBaru.getPassword());
        String konfirmasi = new String(txtKonfirmasi.getPassword());

        try {
            // 1. password lama wajib diisi dan harus benar
            if (lama.isEmpty()) {
                tolak("Password lama wajib diisi!");
                return;
            }
            if (!dao.cekPasswordLama(u.getId(), lama)) {
                tolak("Password lama salah!");
                txtPasswordLama.setText("");
                txtPasswordLama.requestFocus();
                return;
            }

            // 2. password baru divalidasi (kosong / konfirmasi / sama dengan lama)
            String error = ValidasiProfil.cekPasswordBaru(lama, baru, konfirmasi);
            if (error != null) {
                tolak(error);
                return;
            }

            // 3. password baru di-hash lalu database diperbarui
            if (dao.gantiPassword(u.getId(), baru)) {
                txtPasswordLama.setText("");
                txtPasswordBaru.setText("");
                txtKonfirmasi.setText("");
                JOptionPane.showMessageDialog(this,
                        "Password berhasil diganti!\n"
                        + "Gunakan password baru saat login berikutnya.");
            } else {
                JOptionPane.showMessageDialog(this, "Password gagal diganti!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengganti password: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tolak(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }
}
