package view;

import dao.PesertaDAO;
import model.Peserta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.MessageFormat;

/** Laporan data peserta + tombol cetak (menu Laporan). */
public class LaporanPesertaFrame extends JFrame {

    private final Color marun = new Color(128, 0, 64);
    private final JTable tabel = new JTable();

    public LaporanPesertaFrame() {
        setTitle("Laporan Data Peserta - SIKURSUS Desktop");
        setSize(900, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel judul = new JLabel("LAPORAN DATA PESERTA KURSUS", SwingConstants.CENTER);
        judul.setOpaque(true);
        judul.setBackground(marun);
        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("Arial", Font.BOLD, 18));
        judul.setPreferredSize(new Dimension(100, 50));

        DefaultTableModel m = new DefaultTableModel(
                new Object[]{"No", "NIM", "Nama", "JK", "Prodi", "No. HP", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        int no = 1;
        for (Peserta p : new PesertaDAO().findAll()) {
            m.addRow(new Object[]{no++, p.getNim(), p.getNama(), p.getJenisKelamin(),
                p.getProdi(), p.getNoHp(), p.getEmail()});
        }
        tabel.setModel(m);
        tabel.setRowHeight(26);
        tabel.getTableHeader().setBackground(marun);
        tabel.getTableHeader().setForeground(Color.WHITE);
        tabel.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JButton cetak = new JButton("Cetak Laporan");
        cetak.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        cetak.setBackground(marun);
        cetak.setForeground(Color.WHITE);
        cetak.setFocusPainted(false);
        cetak.setBorderPainted(false);
        cetak.setOpaque(true);
        cetak.addActionListener(e -> {
            try {
                tabel.print(JTable.PrintMode.FIT_WIDTH,
                        new MessageFormat("LAPORAN DATA PESERTA SIKURSUS"),
                        new MessageFormat("Halaman {0}"));
            } catch (java.awt.print.PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage());
            }
        });
        JPanel bawah = new JPanel();
        bawah.add(cetak);

        add(judul, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }
}
