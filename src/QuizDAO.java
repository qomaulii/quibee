import java.security.*;
import java.sql.*;
import java.sql.Timestamp;
import java.util.*;

public class QuizDAO {

    public record Kategori(int id, String nama) { }

    public record Riwayat(Timestamp waktu, String kategori, int level, int skor,
            int benar, int totalSoal, String status, int durasiDetik) { }

    private static final String SQL_KATEGORI = "SELECT category_id, category_name FROM categories "
            + "WHERE is_active = 1 ORDER BY FIELD(category_id, 2, 1, 3, 4), category_id";
    private static final String SQL_SOAL = "SELECT q.question_id, q.question_type, q.question_text, "
            + "q.explanation, s.stimulus_text, COALESCE(s.image_path, q.question_image_path) AS gambar "
            + "FROM questions q JOIN levels l ON l.level_id = q.level_id "
            + "LEFT JOIN stimuli s ON s.stimulus_id = q.stimulus_id "
            + "WHERE l.category_id = ? AND l.level_number = ? AND q.is_active = 1 ORDER BY q.question_number";
    private static final String SQL_OPSI = "SELECT option_label, option_text, is_correct FROM answer_options "
            + "WHERE question_id = ? AND question_item_id IS NULL AND option_label <> 'ANSWER_KEY' "
            + "ORDER BY display_order, option_label";
    private static final String SQL_PERNYATAAN =
            "SELECT item_id, item_text FROM question_items WHERE question_id = ? ORDER BY item_number";
    private static final String SQL_OPSI_PERNYATAAN = "SELECT option_text, is_correct FROM answer_options "
            + "WHERE question_item_id = ? ORDER BY display_order, option_label";
    private static final String SQL_CARI_PEMAIN =
            "SELECT user_id, password_hash FROM users WHERE display_name = ?";
    private static final String SQL_TAMBAH_PEMAIN =
            "INSERT INTO users (display_name, password_hash, last_active_at) VALUES (?, ?, NOW())";
    private static final String SQL_AKTIF = "UPDATE users SET password_hash = COALESCE(password_hash, ?), "
            + "last_active_at = NOW() WHERE user_id = ?";
    private static final String SQL_LEVEL_ID =
            "SELECT level_id FROM levels WHERE category_id = ? AND level_number = ?";
    private static final String SQL_PERCOBAAN = "SELECT COALESCE(MAX(attempt_number), 0) + 1 FROM quiz_sessions "
            + "WHERE user_id = ? AND level_id = ?";
    private static final String SQL_SESI = "INSERT INTO quiz_sessions (user_id, category_id, level_id, "
            + "attempt_number, session_status, started_at, finished_at, total_questions, answered_count, "
            + "correct_count, incorrect_count, unanswered_count, total_score, max_score, duration_seconds) "
            + "VALUES (?, ?, ?, ?, ?, NOW() - INTERVAL ? SECOND, NOW(), ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_SESI_SOAL = "INSERT INTO quiz_session_questions (session_id, question_id, "
            + "display_order, question_status, answered_at) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_JAWABAN = "INSERT INTO quiz_answers (session_id, question_id, "
            + "selected_option_id, answer_text, is_correct, score_awarded) VALUES (?, ?, (SELECT option_id "
            + "FROM answer_options WHERE question_id = ? AND option_label = ? LIMIT 1), ?, ?, ?)";
    private static final String SQL_PROGRES = "INSERT INTO user_level_progress (user_id, category_id, level_id, "
            + "attempts_count, best_score, last_score, is_unlocked, is_completed, completed_at) VALUES (?, ?, ?, 1, "
            + "?, ?, 1, ?, IF(? = 1, NOW(), NULL)) ON DUPLICATE KEY UPDATE attempts_count = attempts_count + 1, "
            + "best_score = GREATEST(best_score, VALUES(best_score)), last_score = VALUES(last_score), "
            + "completed_at = IF(is_completed = 0 AND VALUES(is_completed) = 1, NOW(), completed_at), "
            + "is_completed = GREATEST(is_completed, VALUES(is_completed))";
    private static final String SQL_RIWAYAT = "SELECT COALESCE(s.finished_at, s.started_at) AS waktu, c.category_name, "
            + "l.level_number, s.total_score, s.correct_count, s.total_questions, s.session_status, "
            + "s.duration_seconds FROM quiz_sessions s "
            + "JOIN categories c ON c.category_id = s.category_id JOIN levels l ON l.level_id = s.level_id "
            + "WHERE s.user_id = ? AND s.session_status IN ('COMPLETED', 'TIME_UP') "
            + "ORDER BY waktu DESC, s.session_id DESC LIMIT 50";
    private static final int POIN_PER_SOAL = 10;

    public List<Kategori> ambilKategori() throws SQLException {
        List<Kategori> hasil = new ArrayList<>();
        try (Connection koneksi = DatabaseConnection.getConnection();
                PreparedStatement ps = koneksi.prepareStatement(SQL_KATEGORI);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Kategori(rs.getInt("category_id"), rs.getString("category_name")));
            }
        }
        return hasil;
    }

    public int masukPemain(String nama, String password) throws SQLException {
        String bersih = nama == null ? "" : nama.trim();
        String kata = password == null ? "" : password;
        if (bersih.isEmpty() || bersih.length() > 80 || kata.isEmpty()) {
            throw new IllegalArgumentException(bersih.isEmpty() ? "Nama wajib diisi."
                    : bersih.length() > 80 ? "Nama maksimal 80 karakter." : "Password wajib diisi.");
        }
        try (Connection koneksi = DatabaseConnection.getConnection();
                PreparedStatement cari = koneksi.prepareStatement(SQL_CARI_PEMAIN)) {
            isi(cari, bersih);
            try (ResultSet rs = cari.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("user_id");
                    String hash = rs.getString("password_hash");
                    if (hash != null && !cekPassword(kata, hash)) {
                        throw new IllegalArgumentException("Password salah.");
                    }
                    // password_hash hanya diisi kalau masih kosong (akun lama tanpa password)
                    try (PreparedStatement aktif = koneksi.prepareStatement(SQL_AKTIF)) {
                        isi(aktif, buatHash(kata), userId);
                        aktif.executeUpdate();
                    }
                    return userId;
                }
            }
            try (PreparedStatement tambah = koneksi.prepareStatement(SQL_TAMBAH_PEMAIN,
                    Statement.RETURN_GENERATED_KEYS)) {
                isi(tambah, bersih, buatHash(kata));
                return (int) simpanDanAmbilId(tambah);
            }
        }
    }

    private static byte[] turunkan(String password, byte[] garam) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            sha.update(garam);
            return sha.digest(password.getBytes());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia.", e);
        }
    }

    private static String buatHash(String password) {
        byte[] garam = new byte[16];
        new SecureRandom().nextBytes(garam);
        HexFormat hex = HexFormat.of();
        return hex.formatHex(garam) + ":" + hex.formatHex(turunkan(password, garam));
    }

    private static boolean cekPassword(String password, String tersimpan) {
        String[] bagian = tersimpan.split(":");
        HexFormat hex = HexFormat.of();
        return bagian.length == 2
                && MessageDigest.isEqual(turunkan(password, hex.parseHex(bagian[0])), hex.parseHex(bagian[1]));
    }

    public List<Question> ambilSoal(int kategoriId, int level) throws SQLException {
        List<Question> hasil = new ArrayList<>();
        try (Connection koneksi = DatabaseConnection.getConnection();
                PreparedStatement soal = koneksi.prepareStatement(SQL_SOAL);
                PreparedStatement opsi = koneksi.prepareStatement(SQL_OPSI);
                PreparedStatement butir = koneksi.prepareStatement(SQL_PERNYATAAN);
                PreparedStatement opsiButir = koneksi.prepareStatement(SQL_OPSI_PERNYATAAN)) {
            isi(soal, kategoriId, level);
            try (ResultSet rs = soal.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("question_id");
                    String tipe = rs.getString("question_type");
                    List<String> label = new ArrayList<>(), teksOpsi = new ArrayList<>();
                    List<String> pernyataan = new ArrayList<>(), kolom = new ArrayList<>();
                    List<Boolean> benar = new ArrayList<>();
                    List<Integer> kunciBaris = new ArrayList<>();
                    if (Question.MATRIKS.equals(tipe)) {
                        butir.setInt(1, id);
                        try (ResultSet rb = butir.executeQuery()) {
                            while (rb.next()) {
                                pernyataan.add(rb.getString("item_text"));
                                opsiButir.setLong(1, rb.getLong("item_id"));
                                int kunci = -1, kolomKe = 0;
                                try (ResultSet ro = opsiButir.executeQuery()) {
                                    while (ro.next()) {
                                        if (kolom.size() <= kolomKe) {
                                            kolom.add(ro.getString("option_text"));
                                        }
                                        if (ro.getInt("is_correct") == 1) {
                                            kunci = kolomKe;
                                        }
                                        kolomKe++;
                                    }
                                }
                                kunciBaris.add(kunci);
                            }
                        }
                        if (pernyataan.isEmpty() || kolom.size() < 2 || kunciBaris.contains(-1)) {
                            continue;
                        }
                    } else {
                        opsi.setInt(1, id);
                        try (ResultSet ro = opsi.executeQuery()) {
                            while (ro.next()) {
                                label.add(ro.getString("option_label"));
                                teksOpsi.add(ro.getString("option_text"));
                                benar.add(ro.getInt("is_correct") == 1);
                            }
                        }
                        if (label.size() < 2 || !benar.contains(true)) {
                            continue;
                        }
                        if (!Question.PILIHAN_JAMAK.equals(tipe)) {
                            tipe = Question.PILIHAN_TUNGGAL;
                            int pertama = benar.indexOf(true);
                            Collections.fill(benar, false);
                            benar.set(pertama, true);
                        }
                    }
                    hasil.add(new Question(id, tipe, rs.getString("question_text"), rs.getString("stimulus_text"),
                            rs.getString("gambar"), rs.getString("explanation"), label, teksOpsi, benar,
                            pernyataan, kolom, kunciBaris));
                }
            }
        }
        return hasil;
    }

    public long simpanHasil(int userId, int kategoriId, int level, List<Question> daftarSoal,
            List<int[]> jawaban, boolean waktuHabis, long durasiDetik) throws SQLException {
        int total = daftarSoal.size();
        int dijawab = Question.hitungDijawab(daftarSoal, jawaban);
        int benar = Question.hitungBenar(daftarSoal, jawaban);
        int skor = benar * POIN_PER_SOAL;
        try (Connection koneksi = DatabaseConnection.getConnection()) {
            koneksi.setAutoCommit(false);
            try {
                int levelId = ambilAngka(koneksi, SQL_LEVEL_ID, kategoriId, level);
                int percobaan = ambilAngka(koneksi, SQL_PERCOBAAN, userId, levelId);
                long sesiId;
                try (PreparedStatement sesi = koneksi.prepareStatement(SQL_SESI,
                        Statement.RETURN_GENERATED_KEYS)) {
                    isi(sesi, userId, kategoriId, levelId, percobaan, waktuHabis ? "TIME_UP" : "COMPLETED",
                            durasiDetik, total, dijawab, benar, dijawab - benar, total - dijawab, skor,
                            total * POIN_PER_SOAL, durasiDetik);
                    sesiId = simpanDanAmbilId(sesi);
                }
                try (PreparedStatement soal = koneksi.prepareStatement(SQL_SESI_SOAL);
                        PreparedStatement isian = koneksi.prepareStatement(SQL_JAWABAN)) {
                    Timestamp sekarang = new Timestamp(System.currentTimeMillis());
                    for (int i = 0; i < total; i++) {
                        Question q = daftarSoal.get(i);
                        int[] pilihan = jawaban.get(i);
                        boolean ada = q.sudahDijawab(pilihan);
                        isi(soal, sesiId, q.getId(), i + 1, ada ? "ANSWERED" : "NOT_ANSWERED",
                                ada ? sekarang : null);
                        soal.addBatch();
                        if (ada) {
                            boolean tepat = q.isBenar(pilihan);
                            String label = q.isMatriks() || q.isPilihanJamak() ? "" : q.getLabel(pilihan[0]);
                            isi(isian, sesiId, q.getId(), q.getId(), label, q.teksJawaban(pilihan), tepat,
                                    tepat ? POIN_PER_SOAL : 0);
                            isian.addBatch();
                        }
                    }
                    soal.executeBatch();
                    isian.executeBatch();
                }
                try (PreparedStatement progres = koneksi.prepareStatement(SQL_PROGRES)) {
                    isi(progres, userId, kategoriId, levelId, skor, skor, waktuHabis ? 0 : 1, waktuHabis ? 0 : 1);
                    progres.executeUpdate();
                }
                koneksi.commit();
                return sesiId;
            } catch (SQLException e) {
                koneksi.rollback();
                throw e;
            }
        }
    }

    private static void isi(PreparedStatement ps, Object... nilai) throws SQLException {
        for (int i = 0; i < nilai.length; i++) {
            if (nilai[i] == null) {
                ps.setNull(i + 1, Types.NULL);
            } else {
                ps.setObject(i + 1, nilai[i]);
            }
        }
    }

    private static long simpanDanAmbilId(PreparedStatement ps) throws SQLException {
        ps.executeUpdate();
        try (ResultSet kunci = ps.getGeneratedKeys()) {
            if (!kunci.next()) {
                throw new SQLException("ID baru tidak tersedia.");
            }
            return kunci.getLong(1);
        }
    }

    private int ambilAngka(Connection koneksi, String sql, int a, int b) throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            isi(ps, a, b);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Level tidak ditemukan.");
                }
                return rs.getInt(1);
            }
        }
    }

    public List<Riwayat> ambilRiwayat(int userId) throws SQLException {
        List<Riwayat> hasil = new ArrayList<>();
        try (Connection koneksi = DatabaseConnection.getConnection();
                PreparedStatement ps = koneksi.prepareStatement(SQL_RIWAYAT)) {
            isi(ps, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Riwayat(rs.getTimestamp("waktu"), rs.getString("category_name"),
                            rs.getInt("level_number"), rs.getInt("total_score"), rs.getInt("correct_count"),
                            rs.getInt("total_questions"), rs.getString("session_status"),
                            rs.getInt("duration_seconds")));
                }
            }
        }
        return hasil;
    }
}
