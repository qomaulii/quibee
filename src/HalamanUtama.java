import java.awt.*;
import javax.swing.*;

public abstract class HalamanUtama extends JPanel {
    protected final Main main;
    protected final JLabel lblPesan = new JLabel(" ");

    protected HalamanUtama(Main main) {
        super(new BorderLayout());
        this.main = main;
        setOpaque(false);
        UITheme.styleSecondaryText(lblPesan);
    }

    public abstract void saatDitampilkan();

    protected JPanel buatKartu() {
        return UITheme.createGlassPanel(new BorderLayout(0, 14));
    }

    protected static JPanel transparan(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    protected static JPanel baris(JComponent kiri, JComponent tengah, JComponent kanan) {
        JPanel panel = transparan(new BorderLayout());
        panel.add(kiri, BorderLayout.WEST);
        if (tengah != null) {
            panel.add(tengah, BorderLayout.CENTER);
        }
        panel.add(kanan, BorderLayout.EAST);
        return panel;
    }

    protected static JPanel deretKanan(JComponent... isi) {
        return isiPanel(transparan(new FlowLayout(FlowLayout.RIGHT, 8, 0)), isi);
    }

    protected static JPanel tumpuk(JComponent... isi) {
        return isiPanel(transparan(new GridLayout(0, 1, 0, 4)), isi);
    }

    private static JPanel isiPanel(JPanel panel, JComponent... isi) {
        for (JComponent komponen : isi) {
            panel.add(komponen);
        }
        return panel;
    }

    protected void tampilkanPesan(String pesan, boolean galat) {
        lblPesan.setText(pesan);
        lblPesan.setForeground(galat ? UITheme.ERROR : UITheme.TEXT_SECONDARY);
    }

    protected static boolean tanya(Component parent, String message, String title) {
        return showThemeDialog(parent, message, title, UITheme.TEXT_PRIMARY, "Ya", "Tidak") == 0;
    }

    protected static void pesanDialog(Component parent, String message, String title, boolean error) {
        showThemeDialog(parent, message, title, error ? UITheme.ERROR : UITheme.TEXT_PRIMARY, "OK");
    }

    private static int showThemeDialog(Component parent, String message, String title,
            Color textColor, String... choices) {
        JTextArea text = new JTextArea(message);
        text.setFont(UITheme.FONT_BODY);
        text.setForeground(textColor);
        text.setEditable(false);
        text.setFocusable(false);
        text.setOpaque(false);
        text.setBorder(BorderFactory.createEmptyBorder(6, 4, 12, 4));
        JOptionPane pane = new JOptionPane(text, JOptionPane.PLAIN_MESSAGE);
        JButton[] buttons = new JButton[choices.length];
        for (int i = 0; i < choices.length; i++) {
            JButton button = i == 0 ? UITheme.createPrimaryButton(choices[i])
                    : UITheme.createSecondaryButton(choices[i]);
            button.addActionListener(e -> pane.setValue(button));
            buttons[i] = button;
        }
        pane.setOptions(buttons);
        pane.setInitialValue(buttons[0]);
        JDialog dialog = pane.createDialog(parent, title);
        paintDialog(pane);
        dialog.getContentPane().setBackground(UITheme.DARK_NAVY);
        dialog.setVisible(true);
        dialog.dispose();
        Object value = pane.getValue();
        for (int i = 0; i < buttons.length; i++) {
            if (value == buttons[i]) {
                return i;
            }
        }
        return -1;
    }

    private static void paintDialog(Container container) {
        if (container instanceof JPanel || container instanceof JOptionPane) {
            container.setBackground(UITheme.DARK_NAVY);
        }
        for (Component child : container.getComponents())  {
            if (child instanceof Container inner && !(child instanceof JButton)) {
                paintDialog(inner);
            }
        }
    }
}
