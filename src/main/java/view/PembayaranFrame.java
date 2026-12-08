package view;

import config.Database;
import dao.PembayaranDAO;
import model.Pembayaran;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.InputStream;
import java.sql.Connection;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PembayaranFrame extends JFrame {

    private final Color marunUtama = new Color(128, 0, 64);
    private final Color latarUtama = new Color(245, 245, 247);
    private final Color btnSimpanColor = new Color(165, 28, 90);
    private final Color btnUbahColor = new Color(128, 0, 64);
    private final Color btnHapusColor = new Color(220, 53, 69);
    private final Color btnResetColor = new Color(108, 122, 137);
    private final Color btnHijauColor = new Color(26, 188, 156);

    private JComboBox<String> cbPendaftar;
    private JTextField txtTanggalBayar;
    private JTextField txtNominal;
    private JComboBox<String> cbMetode;
    private JComboBox<String> cbStatus;

    private JButton btnSimpan, btnUbah, btnHapus, btnReset, btnCetakSemua, btnCetakKuitansi;
    private JTextField txtCari, txtAwal, txtAkhir;
    private JButton btnCari, btnCetakPeriode;

    private JTable tblPembayaran;
    private DefaultTableModel tableModel;

    private final PembayaranDAO dao = new PembayaranDAO();
    private int selectedIdPembayaran = -1;

    public PembayaranFrame() {
        setTitle("Transaksi Pembayaran - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);
        initComponents();
        muatComboPendaftar();
        muatDataTabel("");
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(latarUtama);

        // Header Merah Marun
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(marunUtama);
        headerPanel.setPreferredSize(new Dimension(0, 50));
        JLabel lblJudul = new JLabel("Transaksi Pembayaran", SwingConstants.CENTER);
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerPanel.add(lblJudul, BorderLayout.CENTER);
        root.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(latarUtama);
        contentPanel.setBorder(new EmptyBorder(15, 18, 15, 18));

        // Form Pembayaran
        JPanel formWrapper = new JPanel(new BorderLayout(0, 12));
        formWrapper.setBackground(latarUtama);
        formWrapper.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(205, 195, 200)),
                "Form Pembayaran",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), marunUtama));

        JPanel gridForm = new JPanel(new GridBagLayout());
        gridForm.setBackground(latarUtama);
        gridForm.setBorder(new EmptyBorder(8, 12, 5, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        gridForm.add(buatLabel("Pendaftar"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cbPendaftar = new JComboBox<>();
        gayaInput(cbPendaftar);
        gridForm.add(cbPendaftar, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        gridForm.add(buatLabel("Tanggal Bayar (yyyy-MM-dd)"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtTanggalBayar = new JTextField(LocalDate.now().toString());
        gayaInput(txtTanggalBayar);
        gridForm.add(txtTanggalBayar, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        gridForm.add(buatLabel("Nominal"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtNominal = new JTextField();
        gayaInput(txtNominal);
        gridForm.add(txtNominal, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        gridForm.add(buatLabel("Metode"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cbMetode = new JComboBox<>(new String[]{"QRIS", "TRANSFER", "TUNAI"});
        gayaInput(cbMetode);
        gridForm.add(cbMetode, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        gridForm.add(buatLabel("Status"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cbStatus = new JComboBox<>(new String[]{"LUNAS", "MENUNGGU", "BATAL"});
        gayaInput(cbStatus);
        gridForm.add(cbStatus, gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panelTombol.setBackground(latarUtama);
        btnSimpan = buatTombol("Simpan", btnSimpanColor, 105);
        btnUbah = buatTombol("Ubah", btnUbahColor, 95);
        btnHapus = buatTombol("Hapus", btnHapusColor, 95);
        btnReset = buatTombol("Reset", btnResetColor, 95);
        btnCetakSemua = buatTombol("Cetak Semua", btnHijauColor, 120);
        btnCetakKuitansi = buatTombol("Cetak Kuitansi", btnHijauColor, 130);

        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);
        panelTombol.add(btnCetakSemua);
        panelTombol.add(btnCetakKuitansi);

        formWrapper.add(gridForm, BorderLayout.CENTER);
        formWrapper.add(panelTombol, BorderLayout.SOUTH);
        contentPanel.add(formWrapper);
        contentPanel.add(Box.createVerticalStrut(12));

        // Data Pembayaran
        JPanel dataWrapper = new JPanel(new BorderLayout(0, 8));
        dataWrapper.setBackground(latarUtama);
        dataWrapper.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(205, 195, 200)),
                "Data Pembayaran",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), marunUtama));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(latarUtama);
        filterPanel.add(buatLabel("Cari"));
        txtCari = new JTextField(15);
        txtCari.setPreferredSize(new Dimension(170, 28));
        filterPanel.add(txtCari);

        btnCari = buatTombol("Cari", btnHijauColor, 85);
        btnCari.setPreferredSize(new Dimension(85, 28));
        filterPanel.add(btnCari);

        filterPanel.add(Box.createHorizontalStrut(8));
        filterPanel.add(buatLabel("Awal"));
        txtAwal = new JTextField(LocalDate.now().toString(), 8);
        txtAwal.setPreferredSize(new Dimension(95, 28));
        filterPanel.add(txtAwal);

        filterPanel.add(buatLabel("Akhir"));
        txtAkhir = new JTextField(LocalDate.now().toString(), 8);
        txtAkhir.setPreferredSize(new Dimension(95, 28));
        filterPanel.add(txtAkhir);

        btnCetakPeriode = buatTombol("Cetak Periode", btnHijauColor, 125);
        btnCetakPeriode.setPreferredSize(new Dimension(125, 28));
        filterPanel.add(btnCetakPeriode);

        String[] kolom = {"ID", "Pendaftaran", "Peserta", "Kelas", "Tanggal", "Nominal", "Metode", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0: // ID
                    case 1: // Pendaftaran
                        return Integer.class;
                    case 5: // Nominal
                        return Double.class;
                    default: // Peserta, Kelas, Tanggal, Metode, Status
                        return String.class;
                }
            }
        };

        tblPembayaran = new JTable(tableModel);
        tblPembayaran.setRowHeight(24);
        tblPembayaran.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblPembayaran.setSelectionBackground(new Color(235, 200, 218));
        tblPembayaran.setSelectionForeground(Color.BLACK);
        tblPembayaran.setGridColor(new Color(225, 215, 220));
        tblPembayaran.setAutoCreateRowSorter(true);

        JTableHeader th = tblPembayaran.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBackground(new Color(242, 232, 237));
        th.setForeground(new Color(60, 15, 35));
        th.setPreferredSize(new Dimension(0, 28));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.LEFT);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(252, 244, 248) : Color.WHITE);
                }
                return c;
            }
        };
        tblPembayaran.setDefaultRenderer(Object.class, cellRenderer);
        tblPembayaran.setDefaultRenderer(Number.class, cellRenderer);

        JScrollPane scrollPane = new JScrollPane(tblPembayaran);
        scrollPane.setBorder(new EmptyBorder(0, 8, 8, 8));
        scrollPane.getViewport().setBackground(new Color(245, 242, 244));

        dataWrapper.add(filterPanel, BorderLayout.NORTH);
        dataWrapper.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(dataWrapper);

        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);

        pasangEvent();
    }

    private void muatComboPendaftar() {
        cbPendaftar.removeAllItems();
        for (String item : dao.getDaftarPendaftar()) {
            cbPendaftar.addItem(item);
        }
    }

    private void muatDataTabel(String keyword) {
        tableModel.setRowCount(0);
        List<Pembayaran> list = dao.search(keyword);
        for (Pembayaran p : list) {
            tableModel.addRow(new Object[]{
                p.getIdPembayaran(),
                p.getIdPendaftaran(),
                p.getNamaPeserta(),
                p.getNamaKelas(),
                p.getTanggalBayar(),
                p.getNominal(),
                p.getMetode(),
                p.getStatus()
            });
        }
    }

    private void pasangEvent() {
        tblPembayaran.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblPembayaran.getSelectedRow();
                if (row >= 0) {
                    int mRow = tblPembayaran.convertRowIndexToModel(row);
                    selectedIdPembayaran = Integer.parseInt(tableModel.getValueAt(mRow, 0).toString());
                    String idDaftar = tableModel.getValueAt(mRow, 1).toString();
                    String peserta = tableModel.getValueAt(mRow, 2).toString();
                    String kelas = tableModel.getValueAt(mRow, 3).toString();

                    cbPendaftar.setSelectedItem("#" + idDaftar + " - " + peserta + " / " + kelas);
                    txtTanggalBayar.setText(tableModel.getValueAt(mRow, 4).toString());
                    txtNominal.setText(tableModel.getValueAt(mRow, 5).toString());
                    cbMetode.setSelectedItem(tableModel.getValueAt(mRow, 6).toString());
                    cbStatus.setSelectedItem(tableModel.getValueAt(mRow, 7).toString());
                }
            }
        });

        btnSimpan.addActionListener(e -> {
            Pembayaran p = ambilDariForm();
            if (p == null) return;
            if (dao.insert(p)) {
                muatDataTabel("");
                resetForm();
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil disimpan.");
            }
        });

        btnUbah.addActionListener(e -> {
            if (selectedIdPembayaran == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu!");
                return;
            }
            Pembayaran p = ambilDariForm();
            if (p == null) return;
            p.setIdPembayaran(selectedIdPembayaran);
            if (dao.update(p)) {
                muatDataTabel("");
                resetForm();
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil diubah.");
            }
        });

        btnHapus.addActionListener(e -> {
            if (selectedIdPembayaran == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this, "Hapus pembayaran ID #" + selectedIdPembayaran + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION && dao.delete(selectedIdPembayaran)) {
                muatDataTabel("");
                resetForm();
            }
        });

        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> muatDataTabel(txtCari.getText().trim()));

        btnCetakSemua.addActionListener(e -> {
            try {
                tblPembayaran.print(JTable.PrintMode.FIT_WIDTH,
                        new MessageFormat("DATA PEMBAYARAN SIKURSUS"),
                        new MessageFormat("Halaman {0}"));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage());
            }
        });

        btnCetakPeriode.addActionListener(e -> {
            try {
                tblPembayaran.print(JTable.PrintMode.FIT_WIDTH,
                        new MessageFormat("PEMBAYARAN PERIODE " + txtAwal.getText() + " s/d " + txtAkhir.getText()),
                        new MessageFormat("Halaman {0}"));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak periode: " + ex.getMessage());
            }
        });

        // FITUR UAS II: Cetak Kuitansi Per Pembayaran via JasperReports
        btnCetakKuitansi.addActionListener(e -> cetakKuitansi());
    }

    private void cetakKuitansi() {
        int row = tblPembayaran.getSelectedRow();
        if (row < 0 && selectedIdPembayaran == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu pembayaran pada tabel terlebih dahulu!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (row >= 0) {
            int mRow = tblPembayaran.convertRowIndexToModel(row);
            selectedIdPembayaran = Integer.parseInt(tableModel.getValueAt(mRow, 0).toString());
        }

        try (Connection conn = Database.getConnection()) {
            InputStream jrxmlStream = getClass().getResourceAsStream("/report/kuitansi_pembayaran.jrxml");
            if (jrxmlStream == null) {
                JOptionPane.showMessageDialog(this,
                        "File /report/kuitansi_pembayaran.jrxml tidak ditemukan di classpath!");
                return;
            }
            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PEMBAYARAN", selectedIdPembayaran);

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, conn);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal mencetak kuitansi: " + ex.getMessage());
        }
    }

    private Pembayaran ambilDariForm() {
        if (cbPendaftar.getSelectedItem() == null || txtNominal.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pendaftar dan Nominal wajib diisi!");
            return null;
        }
        try {
            String teks = cbPendaftar.getSelectedItem().toString();
            int idPendaftaran = Integer.parseInt(teks.substring(1, teks.indexOf(" - ")));

            Pembayaran p = new Pembayaran();
            p.setIdPendaftaran(idPendaftaran);
            p.setTanggalBayar(txtTanggalBayar.getText().trim());
            p.setNominal(Double.parseDouble(txtNominal.getText().trim()));
            p.setMetode(cbMetode.getSelectedItem().toString());
            p.setStatus(cbStatus.getSelectedItem().toString());
            return p;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format nominal tidak valid!");
            return null;
        }
    }

    private void resetForm() {
        selectedIdPembayaran = -1;
        if (cbPendaftar.getItemCount() > 0) cbPendaftar.setSelectedIndex(0);
        txtTanggalBayar.setText(LocalDate.now().toString());
        txtNominal.setText("");
        cbMetode.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        tblPembayaran.clearSelection();
    }

    private JLabel buatLabel(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(45, 45, 45));
        return lbl;
    }

    private void gayaInput(JComponent comp) {
        comp.setFont(new Font("Segoe UI", Font.BOLD, 12));
        comp.setPreferredSize(new Dimension(0, 28));
    }

    private JButton buatTombol(String teks, Color bg, int lebar) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(lebar, 32));
        return btn;
    }
}