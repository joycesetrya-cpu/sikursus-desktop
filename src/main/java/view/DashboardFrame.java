package view;

import model.User;
import util.UserSession;
import util.WindowManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/** Dashboard utama SIKURSUS Desktop (tampilan sesuai Praktikum 11). */
public class DashboardFrame extends JFrame {

    private final Color marun = new Color(128, 0, 64);
    private final Color latar = new Color(245, 248, 250);
    private final Color garisPanel = new Color(200, 215, 230);

    private JLabel lblUser;

    public DashboardFrame() {
        setTitle("Dashboard - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(740, 500);
        setLocationRelativeTo(null);
        initComponents();
        tampilkanUser();
    }

    private void initComponents() {
        setJMenuBar(buatMenuBar());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(latar);
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel kartu = new JPanel(new BorderLayout());
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(garisPanel),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);

        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 4));
        kiri.setOpaque(false);
        JLabel judul = new JLabel("SIKURSUS Desktop");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setForeground(marun);
        JLabel sub = new JLabel("Sistem Informasi Manajemen Kursus & Pelatihan");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(Color.GRAY);
        kiri.add(judul);
        kiri.add(sub);

        lblUser = new JLabel("", SwingConstants.RIGHT);
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        atas.add(kiri, BorderLayout.WEST);
        atas.add(lblUser, BorderLayout.EAST);
        atas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 210, 210)),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)));

        JLabel area = new JLabel("Area dashboard / ringkasan aplikasi", SwingConstants.CENTER);
        area.setForeground(Color.GRAY);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        kartu.add(atas, BorderLayout.NORTH);
        kartu.add(area, BorderLayout.CENTER);
        root.add(kartu, BorderLayout.CENTER);
        setContentPane(root);

        // klik kanan: Tentang Aplikasi / Refresh
        JPopupMenu popup = new JPopupMenu();
        JMenuItem miTentang = new JMenuItem("Tentang Aplikasi");
        JMenuItem miRefresh = new JMenuItem("Refresh");
        gayaItem(miTentang);
        gayaItem(miRefresh);
        popup.add(miTentang);
        popup.add(miRefresh);
        miTentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "SIKURSUS Desktop\nProject PBO Program Studi Informatika"));
        miRefresh.addActionListener(e -> tampilkanUser());

        MouseAdapter klikKanan = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { tampil(e); }
            @Override
            public void mouseReleased(MouseEvent e) { tampil(e); }
            private void tampil(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    popup.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        };
        kartu.addMouseListener(klikKanan);
        area.addMouseListener(klikKanan);
    }

    private JMenuBar buatMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(marun);
        bar.setOpaque(true);
        bar.setBorderPainted(false);

        boolean admin = UserSession.isAdmin();

        // MASTER
        JMenu mMaster = menu("Master");
        JMenuItem miPeserta = itemMaster("Peserta", true, new Color(75, 40, 109));
        JMenuItem miInstruktur = itemMaster("Instruktur", admin, new Color(30, 110, 120));
        JMenuItem miKursus = itemMaster("Kursus", admin, new Color(60, 120, 160));
        JMenuItem miKelas = itemMaster("Kelas", admin, new Color(210, 140, 60));
        mMaster.add(miPeserta);
        mMaster.add(miInstruktur);
        mMaster.add(miKursus);
        mMaster.add(miKelas);

        miPeserta.addActionListener(e -> WindowManager.tampilkan("peserta", MasterPeserta::new));
        miInstruktur.addActionListener(e -> WindowManager.tampilkan("instruktur",
                () -> new PlaceholderFrame("Master Instruktur", "Form Master Instruktur")));
        miKursus.addActionListener(e -> WindowManager.tampilkan("kursus",
                () -> new PlaceholderFrame("Master Kursus", "Form Master Kursus")));
        miKelas.addActionListener(e -> WindowManager.tampilkan("kelas",
                () -> new PlaceholderFrame("Master Kelas", "Form Master Kelas")));

        // TRANSAKSI
        JMenu mTransaksi = menu("Transaksi");
        JMenuItem miDaftarAwal = item("Pendaftaran Awal", true);
        JMenuItem miDaftarKursus = item("Pendaftaran Kursus", true);
        JMenuItem miPembayaran = item("Pembayaran", true);
        mTransaksi.add(miDaftarAwal);
        mTransaksi.add(miDaftarKursus);
        mTransaksi.add(miPembayaran);
        miDaftarAwal.addActionListener(e -> WindowManager.tampilkan("daftarAwal", FormPendaftaranAwal::new));
        miDaftarKursus.addActionListener(e -> WindowManager.tampilkan("daftarKursus", FormPendaftaranKursus::new));
        miPembayaran.addActionListener(e -> WindowManager.tampilkan("pembayaran", PembayaranFrame::new));

        // LAPORAN
        JMenu mLaporan = menu("Laporan");
        JMenuItem miLapPeserta = item("Laporan Data Peserta", true);
        mLaporan.add(miLapPeserta);
        miLapPeserta.addActionListener(e -> WindowManager.tampilkan("laporanPeserta", LaporanPesertaFrame::new));

        // PROFIL (fitur UAS I)
        JMenu mProfil = menu("Profil");
        JMenuItem miProfil = item("Profil Saya", true);
        mProfil.add(miProfil);
        miProfil.addActionListener(e -> WindowManager.tampilkan("profil", ProfilSayaFrame::new));

        // KELUAR
        JMenu mKeluar = menu("Keluar");
        JMenuItem miLogout = item("Logout", true);
        JMenuItem miTutup = item("Tutup Aplikasi", true);
        mKeluar.add(miLogout);
        mKeluar.add(miTutup);
        miLogout.addActionListener(e -> logout());
        miTutup.addActionListener(e -> System.exit(0));

        bar.add(mMaster);
        bar.add(mTransaksi);
        bar.add(mLaporan);
        bar.add(mProfil);
        bar.add(mKeluar);
        return bar;
    }

    private JMenu menu(String teks) {
        JMenu m = new JMenu(teks);
        m.setForeground(Color.WHITE);
        m.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return m;
    }

    private JMenuItem item(String teks, boolean aktif) {
        JMenuItem mi = new JMenuItem(teks);
        gayaItem(mi);
        mi.setEnabled(aktif);
        return mi;
    }

    /** Item menu Master dengan ikon bulat (ikon abu-abu jika tidak boleh diakses). */
    private JMenuItem itemMaster(String teks, boolean aktif, Color warna) {
        JMenuItem mi = item(teks, aktif);
        mi.setIcon(buatIkon(aktif ? warna : new Color(205, 205, 205), teks.substring(0, 1)));
        return mi;
    }

    private Icon buatIkon(Color warna, String huruf) {
        BufferedImage b = new BufferedImage(18, 18, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(warna);
        g.fillOval(0, 0, 17, 17);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(huruf, (18 - fm.stringWidth(huruf)) / 2, 13);
        g.dispose();
        return new ImageIcon(b);
    }

    private void gayaItem(JMenuItem mi) {
        mi.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    private void logout() {
        int ok = JOptionPane.showConfirmDialog(this,
                "Apakah kamu yakin ingin logout?", "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        UserSession.logout();
        WindowManager.tutupSemua();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void tampilkanUser() {
        User u = UserSession.getUser();
        if (u != null) {
            lblUser.setText("User: " + u.getUsername() + "   |  Role: " + u.getRole());
        }
    }
}