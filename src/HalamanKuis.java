import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public class HalamanKuis extends HalamanUtama {

    private static final long BATAS_NANO = 10L * 60 * 1_000_000_000L;
    private static final int POIN_PER_SOAL = 10;
    private static final int TINGGI_GAMBAR_MAKS = 320;

    private final QuizDAO dao = new QuizDAO();
    private final List<Question> daftarSoal = new ArrayList<>();
    private final List<int[]> jawaban = new ArrayList<>();
    private final List<JPanel> panelOpsi = new ArrayList<>();
    private final List<int[]> posisiOpsi = new ArrayList<>();

    private final JLabel lblJudul = new JLabel(" "), lblWaktu = new JLabel(" ");
    protected final JLabel lblNomor = new JLabel(" ");
    private final JLabel lblPetunjuk = new JLabel(" "), lblStatus = new JLabel(" "), lblGambar = new JLabel();
    private final JPanel bingkaiGambar = UITheme.createImageFrame(lblGambar);
    private final JTextArea txtBacaan = UITheme.createTextArea(UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
    private final JTextArea txtSoal = UITheme.createTextArea(UITheme.FONT_BODY_BOLD, UITheme.TEXT_PRIMARY);
    private final JTextArea txtPenjelasan = UITheme.createTextArea(UITheme.FONT_BODY, UITheme.TEXT_PRIMARY);
    private final JPanel wadahOpsi = new JPanel();
    private final JPanel panelPenjelasan = transparan(new BorderLayout(0, 6));
    private final JPanel isiSoal = UITheme.createScrollContent();
    private final JScrollPane gulir = UITheme.createScrollPane(isiSoal);

    private final JButton btnPeriksa = UITheme.createPrimaryButton("Periksa Jawaban");
    private final JButton btnLanjut = UITheme.createAccentButton("Lanjut");
    private final JButton btnMenu = UITheme.createSecondaryButton("Menu");

    private boolean[] diperiksa = new boolean[0];
    private int indeks;
    private boolean selesai;
    private QuizWorker worker;
    private QuizWorker.Penghitung penghitung;

    public HalamanKuis(Main main) {
        super(main);
        setLayout(new GridBagLayout());
        add(buatKonten());
        btnPeriksa.addActionListener(e -> periksa());
        btnLanjut.addActionListener(e -> lanjut());
        btnMenu.addActionListener(e -> keluar());
    }

    private JPanel buatKonten() {
        JPanel kartu = buatKartu();
        kartu.setPreferredSize(new Dimension(860, 620));
        UITheme.styleSubtitle(lblJudul);
        UITheme.styleSecondaryText(lblNomor);
        lblWaktu.setFont(UITheme.FONT_SUBTITLE);
        lblWaktu.setForeground(UITheme.GOLDEN_YELLOW);
        kartu.add(baris(tumpuk(lblJudul, lblNomor), null, lblWaktu), BorderLayout.NORTH);
        UITheme.styleSecondaryText(lblPetunjuk);
        lblStatus.setFont(UITheme.FONT_BODY_BOLD);
        wadahOpsi.setOpaque(false);
        wadahOpsi.setLayout(new BoxLayout(wadahOpsi, BoxLayout.Y_AXIS));
        panelPenjelasan.add(lblStatus, BorderLayout.NORTH);
        panelPenjelasan.add(txtPenjelasan, BorderLayout.CENTER);
        isiSoal.setBorder(new EmptyBorder(4, 2, 4, 10));
        JComponent[] bagian = {txtBacaan, bingkaiGambar, txtSoal, lblPetunjuk, wadahOpsi, panelPenjelasan};
        int[] jarak = {12, 12, 6, 10, 12, 0};
        for (int i = 0; i < bagian.length; i++) {
            bagian[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            isiSoal.add(bagian[i]);
            isiSoal.add(Box.createVerticalStrut(jarak[i]));
        }
        gulir.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                tampilkanGambar();
            }
        });
        kartu.add(gulir, BorderLayout.CENTER);
        lblPesan.setHorizontalAlignment(SwingConstants.CENTER);
        kartu.add(baris(btnMenu, lblPesan, deretKanan(btnPeriksa, btnLanjut)), BorderLayout.SOUTH);
        return kartu;
    }

    @Override
    public void saatDitampilkan() {
        hentikanProses();
        daftarSoal.clear();
        selesai = false;
        indeks = 0;
        btnMenu.setEnabled(true);
        btnPeriksa.setEnabled(false);
        btnLanjut.setEnabled(false);
        lblJudul.setText(main.getNamaKategori() + " Level " + main.getLevel());
        lblNomor.setText("Memuat soal...");
        lblWaktu.setText(" ");
        tampilkanPesan(" ", false);
        kosongkanSoal();
        worker = new QuizWorker(dao, main.getKategoriId(), main.getLevel(), this);
        worker.execute();
    }

    private void kosongkanSoal() {
        txtBacaan.setVisible(false);
        bingkaiGambar.setVisible(false);
        txtSoal.setText("");
        panelPenjelasan.setVisible(false);
        wadahOpsi.removeAll();
        panelOpsi.clear();
        posisiOpsi.clear();
        isiSoal.revalidate();
        isiSoal.repaint();
    }

    public void mulaiKuis(List<Question> hasil) {
        daftarSoal.addAll(hasil);
        jawaban.clear();
        for (Question soal : daftarSoal) {
            jawaban.add(soal.jawabanKosong());
        }
        diperiksa = new boolean[daftarSoal.size()];
        tampilkanSoal();
        penghitung = new QuizWorker.Penghitung(BATAS_NANO, lblWaktu, () -> akhiri(true));
        penghitung.mulai();
    }

    private void tampilkanSoal() {
        kosongkanSoal();
        Question soal = daftarSoal.get(indeks);
        lblNomor.setText("Soal " + (indeks + 1) + " dari " + daftarSoal.size());
        txtBacaan.setText(soal.adaBacaan() ? soal.getBacaan() : "");
        txtBacaan.setVisible(soal.adaBacaan());
        tampilkanGambar();
        txtSoal.setText(soal.getTeks());
        lblPetunjuk.setText(soal.getPetunjuk());
        lblPetunjuk.setVisible(!soal.getPetunjuk().isEmpty());
        if (soal.isMatriks()) {
            for (int b = 0; b < soal.jumlahPernyataan(); b++) {
                JTextArea pernyataan = UITheme.createTextArea(UITheme.FONT_BODY, UITheme.TEXT_PRIMARY);
                pernyataan.setText((b + 1) + ".  " + soal.getPernyataan(b));
                pernyataan.setAlignmentX(Component.LEFT_ALIGNMENT);
                JPanel barisKolom = transparan(new GridLayout(1, soal.jumlahKolom(), 8, 0));
                barisKolom.setAlignmentX(Component.LEFT_ALIGNMENT);
                for (int k = 0; k < soal.jumlahKolom(); k++) {
                    barisKolom.add(buatOpsi(soal.getKolom(k), b, k));
                }
                wadahOpsi.add(pernyataan);
                wadahOpsi.add(Box.createVerticalStrut(6));
                wadahOpsi.add(barisKolom);
                wadahOpsi.add(Box.createVerticalStrut(14));
            }
        } else {
            for (int i = 0; i < soal.jumlahOpsi(); i++) {
                wadahOpsi.add(buatOpsi(soal.getLabel(i) + ".  " + soal.getOpsi(i), -1, i));
                wadahOpsi.add(Box.createVerticalStrut(8));
            }
        }
        perbaruiOpsi();
        btnLanjut.setText(indeks == daftarSoal.size() - 1 ? "Selesai" : "Lanjut");
        btnLanjut.setEnabled(true);
        tampilkanPesan(" ", false);
        isiSoal.revalidate();
        isiSoal.repaint();
        SwingUtilities.invokeLater(() -> gulir.getVerticalScrollBar().setValue(0));
    }

    private JPanel buatOpsi(String isi, int baris, int kolom) {
        JPanel panel = UITheme.createOptionPanel(isi);
        MouseAdapter klik = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!selesai && !diperiksa[indeks]) {
                    daftarSoal.get(indeks).pilih(jawaban.get(indeks), baris, kolom);
                    perbaruiOpsi();
                }
            }
        };
        panel.addMouseListener(klik);
        panel.getComponent(0).addMouseListener(klik);
        panelOpsi.add(panel);
        posisiOpsi.add(new int[] {baris, kolom});
        return panel;
    }

    private void tampilkanGambar() {
        ImageIcon gambar = indeks < daftarSoal.size() ? daftarSoal.get(indeks).getGambar() : null;
        bingkaiGambar.setVisible(gambar != null);
        if (gambar == null) {
            return;
        }
        int lebarTersedia = gulir.getViewport().getWidth() - 50;
        double skala = Math.min(1.0, (double) (lebarTersedia > 0 ? lebarTersedia : 700) / gambar.getIconWidth());
        skala = Math.min(skala, (double) TINGGI_GAMBAR_MAKS / gambar.getIconHeight());
        int lebar = Math.max(1, (int) (gambar.getIconWidth() * skala));
        int tinggi = Math.max(1, (int) (gambar.getIconHeight() * skala));
        ImageIcon ikon = new ImageIcon(gambar.getImage().getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH));
        lblGambar.setIcon(ikon);
        bingkaiGambar.setMaximumSize(new Dimension(Integer.MAX_VALUE, ikon.getIconHeight() + 20));
        isiSoal.revalidate();
    }

    private void perbaruiOpsi() {
        Question soal = daftarSoal.get(indeks);
        int[] isian = jawaban.get(indeks);
        boolean sudah = diperiksa[indeks];
        for (int i = 0; i < panelOpsi.size(); i++) {
            int baris = posisiOpsi.get(i)[0];
            int kolom = posisiOpsi.get(i)[1];
            UITheme.styleOption(panelOpsi.get(i), soal.dipilih(isian, baris, kolom), sudah,
                    soal.isKunciPosisi(baris, kolom));
        }
        btnPeriksa.setEnabled(!selesai && !sudah && soal.sudahDijawab(isian));
        wadahOpsi.repaint();
    }

    private void periksa() {
        Question soal = daftarSoal.get(indeks);
        if (!soal.sudahDijawab(jawaban.get(indeks))) {
            return;
        }
        diperiksa[indeks] = true;
        boolean benar = soal.isBenar(jawaban.get(indeks));
        lblStatus.setText(benar ? "Jawaban benar" : "Jawaban salah, kunci jawaban " + soal.teksKunci());
        lblStatus.setForeground(benar ? UITheme.SUCCESS : UITheme.ERROR);
        txtPenjelasan.setText(soal.getPenjelasan());
        panelPenjelasan.setVisible(true);
        perbaruiOpsi();
        isiSoal.revalidate();
        SwingUtilities.invokeLater(() -> panelPenjelasan.scrollRectToVisible(
                new Rectangle(0, 0, panelPenjelasan.getWidth(), panelPenjelasan.getHeight())));
    }

    private void lanjut() {
        if (selesai || daftarSoal.isEmpty()) {
            return;
        }
        if (indeks < daftarSoal.size() - 1) {
            indeks++;
            tampilkanSoal();
            return;
        }
        int belum = daftarSoal.size() - Question.hitungDijawab(daftarSoal, jawaban);
        if (belum > 0 && !tanya(this, belum + " soal belum dijawab. Selesaikan kuis sekarang?", "Selesai")) {
            return;
        }
        akhiri(false);
    }

    private void keluar() {
        if (!daftarSoal.isEmpty() && !selesai
                && !tanya(this, "Kuis belum selesai. Kembali ke menu?", "Kembali")) {
            return;
        }
        hentikanProses();
        selesai = true;
        main.tampilkan(Main.MENU);
    }

    private void hentikanProses() {
        if (penghitung != null) {
            penghitung.berhenti();
        }
        if (worker != null) {
            worker.cancel(true);
        }
    }

    private void akhiri(boolean waktuHabis) {
        if (selesai) {
            return;
        }
        selesai = true;
        penghitung.berhenti();
        btnPeriksa.setEnabled(false);
        btnLanjut.setEnabled(false);
        btnMenu.setEnabled(false);
        perbaruiOpsi();
        tampilkanPesan("Menyimpan hasil...", false);
        List<int[]> salinan = new ArrayList<>();
        for (int[] isian : jawaban) {
            salinan.add(isian.clone());
        }
        int benar = Question.hitungBenar(daftarSoal, salinan);
        new QuizWorker.SimpanHasil(dao, main.getUserId(), main.getKategoriId(), main.getLevel(),
                new ArrayList<>(daftarSoal), salinan, waktuHabis, penghitung.durasiDetik(),
                benar, this).start();
    }

    public void selesaiSimpan(int benar, boolean waktuHabis, String gagal) {
        btnMenu.setEnabled(true);
        main.setHasil(benar * POIN_PER_SOAL, benar);
        main.tampilkan(Main.HASIL);
        if (waktuHabis) {
            pesanDialog(main, "Waktu habis.", "Waktu Habis", false);
        }
        if (gagal != null) {
            pesanDialog(main, "Hasil tidak tersimpan.\n" + gagal, "Gagal Menyimpan", true);
        }
    }
}