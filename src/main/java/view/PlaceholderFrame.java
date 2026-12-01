package view;

import javax.swing.*;
import java.awt.*;

/** Jendela sederhana untuk master yang belum dikembangkan (Instruktur, Kursus, Kelas). */
public class PlaceholderFrame extends JFrame {

    public PlaceholderFrame(String judul, String isi) {
        setTitle(judul);
        setSize(450, 330);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JLabel l = new JLabel(isi, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 16));
        add(l);
    }
}
