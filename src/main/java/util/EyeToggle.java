package util;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/** Membungkus JPasswordField dengan tombol ikon mata untuk melihat/menyembunyikan password. */
public final class EyeToggle {

    private EyeToggle() {
    }

    public static JPanel wrap(JPasswordField field) {
        final char echoAsli = field.getEchoChar();

        JButton btn = new JButton(ikon(false));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setToolTipText("Tampilkan password");
        btn.setFocusable(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(34, 24));

        btn.addActionListener(e -> {
            boolean tampil = field.getEchoChar() != (char) 0;
            if (tampil) {
                field.setEchoChar((char) 0);
                btn.setIcon(ikon(true));
                btn.setToolTipText("Sembunyikan password");
            } else {
                field.setEchoChar(echoAsli);
                btn.setIcon(ikon(false));
                btn.setToolTipText("Tampilkan password");
            }
        });

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(field, BorderLayout.CENTER);
        p.add(btn, BorderLayout.EAST);
        return p;
    }

    /** Ikon mata; dicoret jika password sedang terlihat. */
    private static Icon ikon(boolean terlihat) {
        BufferedImage b = new BufferedImage(24, 18, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color abu = new Color(90, 90, 90);
        g.setColor(abu);
        g.setStroke(new BasicStroke(1.6f));
        // kelopak mata
        java.awt.geom.Path2D.Float mata = new java.awt.geom.Path2D.Float();
        mata.moveTo(2, 9);
        mata.quadTo(12, -1, 22, 9);
        mata.quadTo(12, 19, 2, 9);
        g.draw(mata);
        // bola mata
        g.fillOval(8, 5, 8, 8);
        g.setColor(Color.WHITE);
        g.fillOval(11, 7, 3, 3);
        if (terlihat) {
            g.setColor(abu);
            g.setStroke(new BasicStroke(2f));
            g.drawLine(4, 16, 20, 2);
        }
        g.dispose();
        return new ImageIcon(b);
    }
}
