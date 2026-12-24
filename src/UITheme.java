import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public final class UITheme {

    public static final Color APP_BACKGROUND = new Color(8, 13, 24);
    public static final Color APP_BACKGROUND_ALT = new Color(17, 27, 46);
    public static final Color GLASS_SURFACE = new Color(27, 41, 64, 238);
    public static final Color GLASS_BORDER = new Color(170, 190, 220, 65);

    public static final Color GOLDEN_YELLOW = new Color(255, 212, 59);
    public static final Color BRIGHT_YELLOW = new Color(255, 225, 106);
    public static final Color AMBER = new Color(245, 166, 35);
    public static final Color DARK_NAVY = new Color(17, 27, 46);
    public static final Color SLATE_BLUE = new Color(52, 68, 92);

    public static final Color TEXT_PRIMARY = new Color(245, 243, 234);
    public static final Color TEXT_SECONDARY = new Color(170, 181, 197);
    public static final Color TEXT_MUTED = new Color(120, 137, 160);

    public static final Color IMAGE_FRAME = new Color(245, 243, 234);
    public static final Color IMAGE_CANVAS = Color.WHITE;
    public static final Color IMAGE_BORDER = new Color(225, 225, 220);

    public static final Color SUCCESS = new Color(65, 190, 145);
    public static final Color ERROR = new Color(230, 80, 80);
    public static final Color WARNING = new Color(245, 166, 35);
    public static final Color DISABLED = new Color(75, 85, 102);

    public static final Font FONT_DISPLAY = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_CAPTION = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);

    private UITheme() {
    }

    public static void applyToFrame(JFrame frame) {
        frame.getContentPane().setBackground(APP_BACKGROUND);
        frame.getContentPane().setFont(FONT_BODY);
    }

    public static void styleBrand(JLabel label) {
        gaya(label, FONT_DISPLAY, GOLDEN_YELLOW);
    }

    public static void styleTitle(JLabel label) {
        gaya(label, FONT_TITLE, TEXT_PRIMARY);
    }

    public static void styleSubtitle(JLabel label) {
        gaya(label, FONT_SUBTITLE, TEXT_PRIMARY);
    }

    public static void styleBody(JLabel label) {
        gaya(label, FONT_BODY, TEXT_PRIMARY);
    }

    public static void styleSecondaryText(JLabel label) {
        gaya(label, FONT_CAPTION, TEXT_SECONDARY);
    }

    private static void gaya(JLabel label, Font font, Color warna) {
        label.setFont(font);
        label.setForeground(warna);
        label.setOpaque(false);
    }

    public static JTextArea createTextArea(Font font, Color warna) {
        JTextArea area = new JTextArea();
        area.setFont(font);
        area.setForeground(warna);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        return area;
    }

    public static JPanel createScrollContent() {
        JPanel panel = new PanelGulir();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    public static JScrollPane createScrollPane(JComponent isi) {
        JScrollPane gulir = new JScrollPane(isi);
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        return gulir;
    }

    public static JPanel createAppBackground(LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, APP_BACKGROUND, getWidth(), getHeight(), APP_BACKGROUND_ALT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 212, 59, 18));
                g2.fillOval(getWidth() - 270, -130, 360, 360);
                g2.setColor(new Color(75, 110, 160, 22));
                g2.fillOval(-150, getHeight() - 230, 360, 360);
                g2.dispose();
            }
        };
        panel.setOpaque(true);
        panel.setBackground(APP_BACKGROUND);
        return panel;
    }

    public static JPanel createGlassPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = getWidth() - 1;
                int height = getHeight() - 1;
                g2.setColor(new Color(0, 0, 0, 65));
                g2.fillRoundRect(3, 5, width - 3, height - 3, 24, 24);
                g2.setColor(GLASS_SURFACE);
                g2.fillRoundRect(0, 0, width - 4, height - 5, 24, 24);
                g2.setStroke(new BasicStroke(1.1f));
                g2.setColor(GLASS_BORDER);
                g2.drawRoundRect(0, 0, width - 4, height - 5, 24, 24);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.drawLine(18, 2, Math.max(18, width - 24), 2);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        return panel;
    }

    public static JPanel createImageFrame(JComponent imageContent) {
        JPanel outerFrame = new JPanel(new BorderLayout());
        outerFrame.setOpaque(true);
        outerFrame.setBackground(IMAGE_FRAME);
        outerFrame.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 255, 255, 185), 2, true), new EmptyBorder(7, 7, 7, 7)));
        JPanel whiteCanvas = new JPanel(new BorderLayout());
        whiteCanvas.setOpaque(true);
        whiteCanvas.setBackground(IMAGE_CANVAS);
        whiteCanvas.setBorder(new LineBorder(IMAGE_BORDER, 1, true));
        imageContent.setOpaque(false);
        if (imageContent instanceof JLabel label) {
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setVerticalAlignment(SwingConstants.CENTER);
        }

        whiteCanvas.add(imageContent, BorderLayout.CENTER);
        outerFrame.add(whiteCanvas, BorderLayout.CENTER);
        return outerFrame;
    }

    public static JPanel createOptionPanel(String isi) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea teks = createTextArea(FONT_BODY, TEXT_PRIMARY);
        teks.setText(isi);
        panel.add(teks, BorderLayout.CENTER);
        return panel;
    }

    public static void styleOption(JPanel panel, boolean dipilih, boolean diperiksa, boolean kunci) {
        Color latar = SLATE_BLUE;
        Color garis = GLASS_BORDER;
        Color teks = TEXT_PRIMARY;
        if (diperiksa && kunci) {
            latar = SUCCESS;
            teks = APP_BACKGROUND;
        } else if (diperiksa && dipilih) {
            latar = ERROR;
        } else if (dipilih) {
            garis = GOLDEN_YELLOW;
        }
        panel.setBackground(latar);
        panel.getComponent(0).setForeground(teks);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(garis, 2, true), new EmptyBorder(10, 12, 10, 12)));
        panel.setCursor(diperiksa ? Cursor.getDefaultCursor() : new Cursor(Cursor.HAND_CURSOR));
    }

    public static ImageIcon scaleImage(java.awt.image.BufferedImage gambar, int lebarMaks, int tinggiMaks) {
        double skala = Math.min(1.0, (double) lebarMaks / gambar.getWidth());
        skala = Math.min(skala, (double) tinggiMaks / gambar.getHeight());
        int lebar = Math.max(1, (int) (gambar.getWidth() * skala));
        int tinggi = Math.max(1, (int) (gambar.getHeight() * skala));
        return new ImageIcon(gambar.getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH));
    }

    public static JButton createPrimaryButton(String text) {
        return new ThemeButton(text, GOLDEN_YELLOW, APP_BACKGROUND, BRIGHT_YELLOW, AMBER);
    }

    public static JButton createSecondaryButton(String text) {
        return new ThemeButton(text, SLATE_BLUE, TEXT_PRIMARY, new Color(68, 88, 118), DARK_NAVY);
    }

    public static JButton createAccentButton(String text) {
        return new ThemeButton(text, AMBER, APP_BACKGROUND, new Color(255, 190, 75), new Color(210, 130, 20));
    }

    private static class ThemeButton extends JButton {

        private final Color baseColor;
        private final Color hoverColor;
        private final Color pressedColor;

        private ThemeButton(String text, Color baseColor, Color textColor, Color hoverColor,
                Color pressedColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.pressedColor = pressedColor;
            setFont(FONT_BUTTON);
            setForeground(textColor);
            setBackground(baseColor);
            setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = baseColor;
            if (!isEnabled()) {
                fill = DISABLED;
            } else if (getModel().isPressed()) {
                fill = pressedColor;
            } else if (getModel().isRollover()) {
                fill = hoverColor;
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 1, getWidth() - 1, getHeight() - 2, 18, 18);
            if (getModel().isRollover() && isEnabled()) {
                g2.setColor(new Color(255, 255, 255, 75));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 1, getWidth() - 1, getHeight() - 2, 18, 18);
            }
            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class PanelGulir extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle area, int arah, int jurusan) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle area, int arah, int jurusan) {
            return Math.max(16, area.height - 32);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight()  {
            return false;
        }
    }
}
