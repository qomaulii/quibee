import java.awt.*;
import java.io.File;
import java.util.*;
import javax.sound.sampled.*;
import javax.swing.*;

public class Main extends JFrame {

    public static final String WELCOME = "WELCOME";
    public static final String MENU = "MENU";
    public static final String KUIS = "KUIS";
    public static final String HASIL = "HASIL";
    public static final String RIWAYAT = "RIWAYAT";

    private static final String FILE_MUSIK = "asset/music/musik.wav";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel kontainer = new JPanel(cardLayout);
    private final Map<String, HalamanUtama> halaman = new HashMap<>();
    private final MusicPlayer musik = new MusicPlayer(FILE_MUSIK);

    private int userId;
    private String namaPemain = "";
    private int kategoriId;
    private String namaKategori = "";
    private int level = 1;
    private int skor;
    private int jumlahBenar;

    public Main() {
        super("QUIBEE");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(1100, 720);
        setLocationRelativeTo(null);

        JPanel latar = UITheme.createAppBackground(new BorderLayout());
        kontainer.setOpaque(false);
        latar.add(kontainer, BorderLayout.CENTER);
        setContentPane(latar);

        daftarkan(WELCOME, new HalamanWelcome(this));
        daftarkan(MENU, new HalamanMenu(this));
        daftarkan(KUIS, new HalamanKuis(this));
        daftarkan(HASIL, new HalamanHasil(this));
        daftarkan(RIWAYAT, new HalamanRiwayat(this));

        Thread threadMusik = new Thread(musik, "musik-latar");
        threadMusik.setDaemon(true);
        threadMusik.start();

        tampilkan(WELCOME);
    }

    private void daftarkan(String nama, HalamanUtama isi) {
        halaman.put(nama, isi);
        kontainer.add(isi, nama);
    }

    public void tampilkan(String nama) {
        HalamanUtama tujuan = halaman.get(nama);
        if (tujuan == null) {
            return;
        }
        tujuan.saatDitampilkan();
        cardLayout.show(kontainer, nama);
    }

    public void setMusikAktif(boolean aktif) {
        musik.setAktif(aktif);
    }

    public boolean isMusikAktif() {
        return musik.isAktif();
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getNamaPemain() {
        return namaPemain;
    }

    public void setNamaPemain(String namaPemain) {
        this.namaPemain = namaPemain;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setKategori(int kategoriId, String namaKategori) {
        this.kategoriId = kategoriId;
        this.namaKategori = namaKategori;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getSkor() {
        return skor;
    }

    public int getJumlahBenar() {
        return jumlahBenar;
    }

    public void setHasil(int skor, int jumlahBenar) {
        this.skor = skor;
        this.jumlahBenar = jumlahBenar;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }

    private static class MusicPlayer implements Runnable {
        private final String path;
        private final Object kunci = new Object();
        private Clip clip;
        private volatile boolean aktif = true;

        private MusicPlayer(String path) {
            this.path = path;
        }

        @Override
        public void run() {
            File file = new File(path);
            if (!file.exists()) {
                System.err.println("File musik tidak ditemukan: " + file.getAbsolutePath());
                return;
            }
            try (AudioInputStream audio = AudioSystem.getAudioInputStream(file)) {
                Clip pemutar = AudioSystem.getClip();
                pemutar.open(audio);
                synchronized (kunci) {
                    clip = pemutar;
                    if (aktif) {
                        clip.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                }
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(1000);
                }
                pemutar.close();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("Musik tidak dapat diputar: " + e.getMessage());
            }
        }

        private void setAktif(boolean nilai) {
            aktif = nilai;
            synchronized (kunci) {
                if (clip == null) {
                    return;
                }
                if (nilai) {
                    clip.loop(Clip.LOOP_CONTINUOUSLY);
                } else {
                    clip.stop();
                }
            }
        }

        private boolean isAktif() {
            return aktif;
        }
    }
}