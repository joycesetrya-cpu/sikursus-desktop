package util;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.JFrame;

/** Mencegah window yang sama dibuka berkali-kali. */
public final class WindowManager {

    private static final Map<String, JFrame> terbuka = new HashMap<>();

    private WindowManager() {
    }

    public static void tampilkan(String kunci, Supplier<JFrame> pembuat) {
        JFrame f = terbuka.get(kunci);
        if (f != null && f.isDisplayable()) {
            f.setState(JFrame.NORMAL);
            f.toFront();
            f.requestFocus();
            return;
        }
        final JFrame baru = pembuat.get();
        baru.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        baru.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                terbuka.remove(kunci);
            }
        });
        terbuka.put(kunci, baru);
        baru.setVisible(true);
    }

    /** Menutup semua window anak (dipakai saat logout). */
    public static void tutupSemua() {
        for (JFrame f : new java.util.ArrayList<>(terbuka.values())) {
            f.dispose();
        }
        terbuka.clear();
    }
}
