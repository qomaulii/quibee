import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public class HalamanMenu extends HalamanUtama {
    private final QuizDAO dao = new QuizDAO();
    private final List<QuizDAO.Kategori> daftarKategori = new ArrayList<>();
    private final JLabel lblSapaan = new JLabel(" ");
    private final JPanel panelKategori = new JPanel(new GridLayout(2, 2, 12, 12));
    private final JPanel panelLevel = new JPanel(new GridLayout(2, 5, 10, 10));
    private int terpilih = 0;

    public HalamanMenu(Main main) {
        super(main);
        setLayout(new GridBagLayout());
        add(buatKonten()); 
        buatTombolLevel();
    }

    private JPanel buatKonten()  {
        JPanel kartu = buatKartu();
        kartu.setPreferredSize(new Dimension(760, 560));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.setAlignmentX(Component.LEFT_ALIGNMENT);
        kepala.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel sapaan = new JPanel();
        sapaan.setOpaque(false);
        sapaan.setLayout(new BoxLayout(sapaan, BoxLayout.Y_AXIS));
        UITheme.styleTitle(lblSapaan);
        JLabel petunjuk = new JLabel("Pilih kategori lalu pilih level untuk mulai");
        UITheme.styleSecondaryText(petunjuk);
        sapaan.add(lblSapaan);
        sapaan.add(Box.createVerticalStrut(4));
        sapaan.add(petunjuk);
        kepala.add(sapaan, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton btnRiwayat = UITheme.createSecondaryButton("Riwayat");
        JButton btnKeluar = UITheme.createSecondaryButton("Keluar");
        btnRiwayat.addActionListener(e -> main.tampilkan(Main.RIWAYAT));
        btnKeluar.addActionListener(e -> main.tampilkan(Main.WELCOME));
        aksi.add(btnRiwayat);
        aksi.add(btnKeluar);
        kepala.add(aksi, BorderLayout.EAST);

        isi.add(kepala);
        isi.add(Box.createVerticalStrut(24));
        isi.add(buatJudul("Kategori"));
        isi.add(Box.createVerticalStrut(10));

        panelKategori.setOpaque(false);
        panelKategori.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        isi.add(panelKategori);
        isi.add(Box.createVerticalStrut(24));

        isi.add(buatJudul("Level"));
        isi.add(Box.createVerticalStrut(10));
        panelLevel.setOpaque(false);
        panelLevel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelLevel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        isi.add(panelLevel);
        isi.add(Box.createVerticalStrut(10));

        JLabel keterangan = new JLabel("Level 1 sampai 3 mudah, 4 sampai 7 sedang, 8 sampai 10 sulit");
        UITheme.styleSecondaryText(keterangan);
        keterangan.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(keterangan);
        isi.add(Box.createVerticalStrut(10));

        lblPesan.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(lblPesan);

        kartu.add(isi);
        return kartu;
    }

    private JLabel buatJudul(String teks) {
        JLabel label = new JLabel(teks);
        UITheme.styleSubtitle(label);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private String namaKesulitan(int level) {
        if (level <= 3) {
            return "Mudah";
        }
        return level <= 7 ? "Sedang" : "Sulit";
    }

    private void buatTombolLevel() {
        for (int level = 1; level <= 10; level++) {
            final int nomor = level;
            JButton tombol = UITheme.createSecondaryButton("");
            JLabel lblLevel = new JLabel("Level " + nomor, SwingConstants.CENTER);
            lblLevel.setFont(UITheme.FONT_BUTTON);
            lblLevel.setForeground(UITheme.TEXT_PRIMARY);
            JLabel lblKesulitan = new JLabel(namaKesulitan(nomor), SwingConstants.CENTER);
            lblKesulitan.setFont(UITheme.FONT_BUTTON.deriveFont(11f));
            lblKesulitan.setForeground(UITheme.TEXT_PRIMARY);
            tombol.setLayout(new GridLayout(2, 1));
            tombol.add(lblLevel);
            tombol.add(lblKesulitan);
            tombol.addActionListener(e -> mulai(nomor));
            panelLevel.add(tombol);
        }
    }

    private void gambarKategori() {
        panelKategori.removeAll();
        for (int i = 0; i < daftarKategori.size(); i++) {
            final int indeks = i;
            String nama = daftarKategori.get(i).nama();
            JButton tombol = i == terpilih
                    ? UITheme.createPrimaryButton(nama)
                    : UITheme.createSecondaryButton(nama);
            tombol.addActionListener(e -> {
                terpilih = indeks;
                gambarKategori();
            });
            panelKategori.add(tombol);
        }
        panelKategori.revalidate();
        panelKategori.repaint();
    }

    private void mulai(int level) {
        if (daftarKategori.isEmpty()) {
            tampilkanPesan("Kategori belum termuat.", true);
            return;
        }
        QuizDAO.Kategori kategori = daftarKategori.get(terpilih);
        main.setKategori(kategori.id(), kategori.nama());
        main.setLevel(level);
        main.tampilkan(Main.KUIS);
    }


    @Override
    public void saatDitampilkan() {
        lblSapaan.setText("Halo, " + main.getNamaPemain());
        tampilkanPesan(" ", false);
        if (daftarKategori.isEmpty()) {
            muatKategori();
        }
    }

    private void muatKategori() {
        tampilkanPesan("Memuat kategori...", false);

        new SwingWorker<List<QuizDAO.Kategori>, Void>() {
            @Override
            protected List<QuizDAO.Kategori> doInBackground() throws Exception {
                return dao.ambilKategori();
            }

            @Override
            protected void done() {
                try {
                    daftarKategori.clear();
                    daftarKategori.addAll(get());
                    terpilih = 0;
                    gambarKategori();
                    tampilkanPesan(" ", false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    String pesan = e.getCause() instanceof SQLException
                            ? "Tidak dapat memuat kategori. Pastikan MySQL aktif."
                            : "Terjadi kesalahan: " + e.getCause().getMessage();
                    tampilkanPesan(pesan, true);
                }
            }
        }.execute();
    }
}