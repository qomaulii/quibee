import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

public class QuizWorker extends SwingWorker<List<Question>, Void> {

    private final QuizDAO dao;
    private final int kategoriId;
    private final int level;
    private final Consumer<List<Question>> berhasil;
    private final Consumer<String> gagal;

    public QuizWorker(QuizDAO dao, int kategoriId, int level,
            Consumer<List<Question>> berhasil, Consumer<String> gagal) {
        this.dao = dao;
        this.kategoriId = kategoriId;
        this.level = level;
        this.berhasil = berhasil;
        this.gagal = gagal;
    }

    @Override
    protected List<Question> doInBackground() throws Exception {
        List<Question> daftar = dao.ambilSoal(kategoriId, level);
        for (Question soal : daftar) {
            String path = soal.getPathGambar();
            if (path != null && !path.isBlank() && new File(path).exists()) {
                BufferedImage gambar = ImageIO.read(new File(path));
                soal.setGambar(gambar);
            }
        }
        return daftar;
    }

    @Override
    protected void done() {
        if (isCancelled()) {
            return;
        }
        try {
            List<Question> daftar = get();
            if (daftar.isEmpty()) {
                gagal.accept("Soal untuk level ini belum tersedia.");
            } else {
                berhasil.accept(daftar);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            gagal.accept("Pemuatan soal dibatalkan.");
        } catch (ExecutionException e) {
            Throwable penyebab = e.getCause() == null ? e : e.getCause();
            gagal.accept("Gagal memuat soal: " + penyebab.getMessage());
        }
    }

    // Hitung mundur kuis (implements Runnable): tiap 250 ms memperbarui label waktu di UI.
    public static class Penghitung implements Runnable {
        private final long batasNano;
        private final long mulaiNano = System.nanoTime();
        private final JLabel label;
        private final Runnable saatHabis;
        private volatile boolean jalan = true;

        public Penghitung(long batasNano, JLabel label, Runnable saatHabis) {
            this.batasNano = batasNano;
            this.label = label;
            this.saatHabis = saatHabis;
        }

        public void mulai() {
            Thread thread = new Thread(this, "timer-kuis");
            thread.setDaemon(true);
            thread.start();
        }

        public void berhenti() {
            jalan = false;
        }

        public long durasiDetik() {
            return Math.min(batasNano, System.nanoTime() - mulaiNano) / 1_000_000_000L;
        }

        @Override
        public void run() {
            while (jalan) {
                long sisa = Math.max(0, batasNano - (System.nanoTime() - mulaiNano));
                long detik = (sisa + 999_999_999L) / 1_000_000_000L;
                SwingUtilities.invokeLater(() -> {
                    if (!jalan) {
                        return;
                    }
                    label.setText(String.format("%02d:%02d", detik / 60, detik % 60));
                    label.setForeground(detik <= 60 ? UITheme.WARNING : UITheme.GOLDEN_YELLOW);
                    if (sisa == 0) {
                        saatHabis.run();
                    }
                });
                try {
                    Thread.sleep(250);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    // Simpan hasil kuis ke database (extends Thread), supaya UI tidak membeku.
    public static class SimpanHasil extends Thread {
        private final QuizDAO dao;
        private final int userId;
        private final int kategoriId;
        private final int level;
        private final List<Question> soal;
        private final List<int[]> jawaban;
        private final boolean waktuHabis;
        private final long durasi;
        private final Consumer<String> selesai;

        public SimpanHasil(QuizDAO dao, int userId, int kategoriId, int level, List<Question> soal,
                List<int[]> jawaban, boolean waktuHabis, long durasi, Consumer<String> selesai) {
            super("simpan-hasil");
            this.dao = dao;
            this.userId = userId;
            this.kategoriId = kategoriId;
            this.level = level;
            this.soal = soal;
            this.jawaban = jawaban;
            this.waktuHabis = waktuHabis;
            this.durasi = durasi;
            this.selesai = selesai;
        }

        @Override
        public void run() {
            String gagal = null;
            try {
                dao.simpanHasil(userId, kategoriId, level, soal, jawaban, waktuHabis, durasi);
            } catch (Exception e) {
                gagal = e.getMessage();
            }
            String pesan = gagal;
            SwingUtilities.invokeLater(() -> selesai.accept(pesan));
        }
    }
}
