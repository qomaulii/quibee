import java.awt.*;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.*;

public class HalamanWelcome extends HalamanUtama {

    private final QuizDAO dao = new QuizDAO();
    private final JTextField txtNama = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JButton btnMasuk = UITheme.createPrimaryButton("Masuk");
    private final JTextArea txtPesan = new JTextArea(" ");

    public HalamanWelcome(Main main) {
        super(main);
        setLayout(new GridBagLayout());
        add(buatKonten());
        btnMasuk.addActionListener(e -> masuk());
        txtNama.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> masuk());
    }

    private JPanel buatKonten() {
        JPanel kartu = buatKartu();
        kartu.setPreferredSize(new Dimension(430, 410));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JLabel merek = new JLabel("QUIBEE");
        UITheme.styleBrand(merek);
        rata(merek);

        JLabel keterangan = new JLabel("Latihan Penalaran Umum UTBK-SNBT");
        UITheme.styleSecondaryText(keterangan);
        rata(keterangan);

        isi.add(merek);
        isi.add(Box.createVerticalStrut(4));
        isi.add(keterangan);
        isi.add(Box.createVerticalStrut(28));
        isi.add(buatLabel("Nama"));
        isi.add(Box.createVerticalStrut(6));
        isi.add(gayaIsian(txtNama));
        isi.add(Box.createVerticalStrut(16));
        isi.add(buatLabel("Password"));
        isi.add(Box.createVerticalStrut(6));
        isi.add(gayaIsian(txtPassword));
        isi.add(Box.createVerticalStrut(10));

        txtPesan.setFont(lblPesan.getFont());
        txtPesan.setForeground(lblPesan.getForeground());
        txtPesan.setEditable(false);
        txtPesan.setFocusable(false);
        txtPesan.setOpaque(false);
        txtPesan.setLineWrap(true);
        txtPesan.setWrapStyleWord(true);
        txtPesan.setBorder(null);
        rata(txtPesan);
        isi.add(txtPesan);
        isi.add(Box.createVerticalStrut(14));

        rata(btnMasuk);
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        isi.add(btnMasuk);

        kartu.add(isi);
        return kartu;
    }

    private JLabel buatLabel(String teks) {
        JLabel label = new JLabel(teks);
        UITheme.styleBody(label);
        rata(label);
        return label;
    }

    private void rata(Component komponen) {
        ((javax.swing.JComponent) komponen).setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JTextField gayaIsian(JTextField isian) {
        isian.setFont(UITheme.FONT_BODY);
        isian.setForeground(UITheme.TEXT_PRIMARY);
        isian.setCaretColor(UITheme.GOLDEN_YELLOW);
        isian.setBackground(UITheme.DARK_NAVY);
        isian.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UITheme.GLASS_BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)));
        isian.setAlignmentX(Component.LEFT_ALIGNMENT);
        isian.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return isian;
    }

    @Override
    public void saatDitampilkan() {
        txtPassword.setText("");
        tampilkanPesan(" ", false);
        btnMasuk.setEnabled(true);
        txtNama.requestFocusInWindow();
    }

    @Override
    protected void tampilkanPesan(String pesan, boolean galat) {
        txtPesan.setText(pesan);
        txtPesan.setForeground(galat ? UITheme.ERROR : UITheme.TEXT_SECONDARY);
        txtPesan.setPreferredSize(null);
        txtPesan.setSize(340, Short.MAX_VALUE);
        Dimension ukuran = new Dimension(340, txtPesan.getPreferredSize().height);
        txtPesan.setPreferredSize(ukuran);
        txtPesan.setMaximumSize(ukuran);
    }

    private void masuk() {
        final String nama = txtNama.getText();
        final String password = new String(txtPassword.getPassword());

        btnMasuk.setEnabled(false);
        tampilkanPesan("Memeriksa...", false);

        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return dao.masukPemain(nama, password);
            }

            @Override
            protected void done() {
                btnMasuk.setEnabled(true);
                try {
                    int userId = get();
                    main.setUserId(userId);
                    main.setNamaPemain(nama.trim());
                    main.tampilkan(Main.MENU);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable penyebab = e.getCause();
                    if (penyebab instanceof IllegalArgumentException) {
                        tampilkanPesan(penyebab.getMessage(), true);
                    } else if (penyebab instanceof SQLException) {
                        tampilkanPesan("Tidak dapat terhubung ke database. "
                                + "Pastikan MySQL aktif dan driver terpasang.", true);
                    } else {
                        tampilkanPesan("Terjadi kesalahan: " + penyebab.getMessage(), true);
                    }
                }
            }
        }.execute();
    }
}