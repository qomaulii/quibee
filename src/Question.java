import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

public class Question {

    public static final String PILIHAN_TUNGGAL = "SINGLE_CHOICE";
    public static final String PILIHAN_JAMAK = "MULTIPLE_SELECT";
    public static final String MATRIKS = "MATRIX";

    private final int id;
    private final String tipe;
    private final String teks;
    private final String bacaan;
    private final String pathGambar;
    private final String penjelasan;
    private final List<String> label;
    private final List<String> opsi;
    private final boolean[] kunci;
    private final List<String> pernyataan;
    private final List<String> kolom;
    private final int[] kunciBaris;
    private BufferedImage gambar;

    public Question(int id, String tipe, String teks, String bacaan, String pathGambar,
            String penjelasan, List<String> label, List<String> opsi, List<Boolean> kunci,
            List<String> pernyataan, List<String> kolom, List<Integer> kunciBaris) {
        this.id = id;
        this.tipe = tipe;
        this.teks = teks;
        this.bacaan = bacaan;
        this.pathGambar = pathGambar;
        this.penjelasan = penjelasan;
        this.label = label;
        this.opsi = opsi;
        this.pernyataan = pernyataan;
        this.kolom = kolom;
        this.kunci = new boolean[kunci.size()];
        for (int i = 0; i < kunci.size(); i++) {
            this.kunci[i] = kunci.get(i);
        }
        this.kunciBaris = new int[kunciBaris.size()];
        for (int i = 0; i < kunciBaris.size(); i++) {
            this.kunciBaris[i] = kunciBaris.get(i);
        }
    }

    public boolean isBenar(int[] jawaban) {
        if (jawaban == null) {
            return false;
        }
        if (isMatriks()) {
            if (jawaban.length != kunciBaris.length) {
                return false;
            }
            for (int i = 0; i < kunciBaris.length; i++) {
                if (jawaban[i] != kunciBaris[i]) {
                    return false;
                }
            }
            return true;
        }
        if (isPilihanJamak()) {
            if (jawaban.length != kunci.length) {
                return false;
            }
            for (int i = 0; i < kunci.length; i++) {
                if ((jawaban[i] == 1) != kunci[i]) {
                    return false;
                }
            }
            return true;
        }
        return jawaban.length == 1 && jawaban[0] >= 0 && jawaban[0] < kunci.length && kunci[jawaban[0]];
    }

    public boolean sudahDijawab(int[] jawaban) {
        if (jawaban == null) {
            return false;
        }
        if (isMatriks()) {
            for (int nilai : jawaban) {
                if (nilai < 0) {
                    return false;
                }
            }
            return jawaban.length > 0;
        }
        if (isPilihanJamak()) {
            for (int nilai : jawaban) {
                if (nilai == 1) {
                    return true;
                }
            }
            return false;
        }
        return jawaban.length == 1 && jawaban[0] >= 0;
    }

    public int[] jawabanKosong() {
        int[] hasil;
        if (isMatriks()) {
            hasil = new int[pernyataan.size()];
            Arrays.fill(hasil, -1);
        } else if (isPilihanJamak()) {
            hasil = new int[opsi.size()];
        } else {
            hasil = new int[] {-1};
        }
        return hasil;
    }

    public int getId() {
        return id;
    }

    public boolean isPilihanJamak() {
        return tipe.equals(PILIHAN_JAMAK);
    }

    public boolean isMatriks() {
        return tipe.equals(MATRIKS);
    }

    public String getTeks() {
        return teks;
    }

    public String getBacaan() {
        return bacaan;
    }

    public boolean adaBacaan() {
        return bacaan != null && !bacaan.isBlank();
    }

    public String getPathGambar() {
        return pathGambar;
    }

    public BufferedImage getGambar() {
        return gambar;
    }

    public void setGambar(BufferedImage gambar) {
        this.gambar = gambar;
    }

    public String getPenjelasan() {
        return penjelasan == null || penjelasan.isBlank() ? "Penjelasan belum tersedia." : penjelasan;
    }

    public String getPetunjuk() {
        if (isMatriks()) {
            return "Pilih satu jawaban untuk setiap pernyataan.";
        }
        return isPilihanJamak() ? "Pilih semua jawaban yang benar." : "";
    }

    public int jumlahOpsi() {
        return opsi.size();
    }

    public String getLabel(int indeks) {
        return label.get(indeks);
    }

    public String getOpsi(int indeks) {
        return opsi.get(indeks);
    }

    public int jumlahPernyataan() {
        return pernyataan.size();
    }

    public String getPernyataan(int indeks) {
        return pernyataan.get(indeks);
    }

    public int jumlahKolom() {
        return kolom.size();
    }

    public String getKolom(int indeks) {
        return kolom.get(indeks);
    }

    public int getKunciBaris(int indeks) {
        return kunciBaris[indeks];
    }

    public String teksKunci() {
        StringBuilder hasil = new StringBuilder();
        if (isMatriks()) {
            for (int i = 0; i < kunciBaris.length; i++) {
                if (i > 0) {
                    hasil.append(", ");
                }
                hasil.append(i + 1).append(" ").append(kolom.get(kunciBaris[i]));
            }
            return hasil.toString();
        }
        for (int i = 0; i < kunci.length; i++) {
            if (kunci[i]) {
                if (hasil.length() > 0) {
                    hasil.append(", ");
                }
                hasil.append(label.get(i));
            }
        }
        return hasil.toString();
    }
    public boolean dipilih(int[] isian, int baris, int kolom) {
        if (isMatriks()) {
            return isian[baris] == kolom;
        }
        return isPilihanJamak() ? isian[kolom] == 1 : isian[0] == kolom;
    }

    public boolean isKunciPosisi(int baris, int kolom) {
        return isMatriks() ? kunciBaris[baris] == kolom : kunci[kolom];
    }

    public static int hitungBenar(List<Question> daftar, List<int[]> jawaban) {
        int benar = 0;
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).isBenar(jawaban.get(i))) {
                benar++;
            }
        }
        return benar;
    }

    public String teksJawaban(int[] pilihan) {
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < pilihan.length; i++) {
            if (isMatriks()) {
                hasil.append(i > 0 ? ", " : "").append(i + 1).append(" ").append(kolom.get(pilihan[i]));
            } else if (isPilihanJamak() && pilihan[i] == 1) {
                hasil.append(hasil.length() > 0 ? ", " : "").append(label.get(i));
            } else if (!isPilihanJamak()) {
                hasil.append(label.get(pilihan[i]));
            }
        }
        return hasil.toString();
    }

    public void pilih(int[] isian, int baris, int kolom) {
        if (isMatriks()) {
            isian[baris] = kolom;
        } else if (isPilihanJamak()) {
            isian[kolom] = isian[kolom] == 1 ? 0 : 1;
        } else {
            isian[0] = kolom;
        }
    }

    public static int hitungDijawab(List<Question> daftar, List<int[]> jawaban) {
        int dijawab = 0;
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).sudahDijawab(jawaban.get(i))) {
                dijawab++;
            }
        }
        return dijawab;
    }
}
