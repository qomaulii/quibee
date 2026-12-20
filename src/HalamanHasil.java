import java.awt.*;
import javax.swing.*;

public class HalamanHasil extends HalamanUtama {

    private static final int LEVEL_MAKS = 10;
    private static final int JUMLAH_SOAL = 10;

    private final JLabel lblJudul = new JLabel(" ");
    private final JLabel lblSkor = new JLabel(" ");
    private final JLabel lblBenar = new JLabel(" ");
    private final JLabel lblPredikat = new JLabel(" ");
    private final JButton btnBerikutnya = UITheme.createPrimaryButton("Level Berikutnya");
    private final JButton btnUlangi = UITheme.createSecondaryButton("Ulangi");
    private final JButton btnRiwayat = UITheme.createSecondaryButton("Riwayat");
    private final JButton btnMenu = UITheme.createSecondaryButton("Menu");

    public HalamanHasil(Main main) {
        super(main);
        setLayout(new GridBagLayout());
        add(buatKonten());
        btnBerikutnya.addActionListener(e -> mulaiLevel(main.getLevel() + 1));
        btnUlangi.addActionListener(e -> mulaiLevel(main.getLevel()));
        btnRiwayat.addActionListener(e -> main.tampilkan(Main.RIWAYAT));
        btnMenu.addActionListener(e -> main.tampilkan(Main.MENU));
    }

    private JPanel buatKonten() {
        JPanel kartu = buatKartu();
        kartu.setPreferredSize(new Dimension(520, 440));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        UITheme.styleSubtitle(lblJudul);
        lblSkor.setFont(UITheme.FONT_DISPLAY.deriveFont(56f));
        lblSkor.setForeground(UITheme.GOLDEN_YELLOW);
        UITheme.styleBody(lblBenar);
        lblPredikat.setFont(UITheme.FONT_BODY_BOLD);

        JLabel keterangan = new JLabel("Skor dari 100");
        UITheme.styleSecondaryText(keterangan);

        tengah(lblJudul);
        tengah(lblSkor);
        tengah(keterangan);
        tengah(lblBenar);
        tengah(lblPredikat);

        isi.add(lblJudul);
        isi.add(Box.createVerticalStrut(18));
        isi.add(lblSkor);
        isi.add(keterangan);
        isi.add(Box.createVerticalStrut(18));
        isi.add(lblBenar);
        isi.add(Box.createVerticalStrut(6));
        isi.add(lblPredikat);
        isi.add(Box.createVerticalStrut(28));

        JPanel utama = new JPanel(new GridLayout(1, 2, 10, 0));
        utama.setOpaque(false);
        utama.add(btnUlangi);
        utama.add(btnBerikutnya);
        utama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        tengah(utama);
        isi.add(utama);
        isi.add(Box.createVerticalStrut(10));

        JPanel lain = new JPanel(new GridLayout(1, 2, 10, 0));
        lain.setOpaque(false);
        lain.add(btnRiwayat);
        lain.add(btnMenu);
        lain.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        tengah(lain);
        isi.add(lain);

        kartu.add(isi);
        return kartu;
    }

    private void tengah(JComponent komponen) {
        komponen.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private String predikat(int benar) {
        if (benar >= 8) {
            return "Sangat baik";
        }
        if (benar >= 6) {
            return "Baik";
        }
        return benar >= 4 ? "Cukup, coba ulangi" : "Perlu latihan lagi";
    }

    @Override
    public void saatDitampilkan() {
        int benar = main.getJumlahBenar();
        lblJudul.setText(main.getNamaKategori() + " Level " + main.getLevel());
        lblSkor.setText(String.valueOf(main.getSkor()));
        lblBenar.setText(benar + " dari " + JUMLAH_SOAL + " soal benar");
        lblPredikat.setText(predikat(benar));
        lblPredikat.setForeground(benar >= 6 ? UITheme.SUCCESS
                : benar >= 4 ? UITheme.WARNING : UITheme.ERROR);
        boolean adaBerikutnya = main.getLevel() < LEVEL_MAKS;
        btnBerikutnya.setEnabled(adaBerikutnya);
        btnBerikutnya.setText(adaBerikutnya ? "Level Berikutnya" : "Level Terakhir");
    }

    private void mulaiLevel(int level) {
        main.setLevel(level);
        main.tampilkan(Main.KUIS);
    }
}
