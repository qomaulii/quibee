# Pembagian file dan logbook tim QUIBEE

Setiap anggota memegang 3 dari 12 file Java. Liya fokus pada alur kuis. Pembagian ini mengikuti jobdesc sejauh bisa dengan batas 3 file per orang, sehingga ada beberapa file yang pindah pemegang (lihat bagian Catatan di akhir).

| Anggota | File yang dipegang |
|---|---|
| Liya | HalamanKuis.java, Question.java, QuizWorker.java |
| Sobi | Main.java, HalamanWelcome.java, DatabaseConnection.java |
| Veby | UITheme.java, HalamanUtama.java, HalamanMenu.java |
| Dani | QuizDAO.java, HalamanHasil.java, HalamanRiwayat.java |

## Liya: alur kuis

### File

- **HalamanKuis.java**: halaman pengerjaan soal, navigasi soal, tombol Periksa dan Lanjut, akhir kuis.
- **Question.java**: model soal untuk tiga tipe (SINGLE_CHOICE, MULTIPLE_SELECT, MATRIX), pemilihan jawaban, penilaian SNBT benar semua atau salah.
- **QuizWorker.java**: SwingWorker pemuat soal, kelas Penghitung (implements Runnable) untuk waktu kuis, kelas SimpanHasil (extends Thread) untuk menyimpan hasil.

### Materi yang perlu dipelajari

- Cara kerja SwingWorker: doInBackground berjalan di thread latar, done berjalan di EDT, dan pengecekan isCancelled.
- Perbedaan implements Runnable dan extends Thread, serta alasan memakai keduanya di proyek ini.
- Variabel volatile pada Penghitung dan alasan pembaruan label waktu harus lewat SwingUtilities.invokeLater.
- Logika Question: array int[] untuk jawaban, method pilih, isBenar, hitungBenar, hitungDijawab, teksJawaban.
- Aturan penilaian SNBT: satu soal dianggap benar hanya jika seluruh pilihan atau seluruh baris matriks tepat.
- Alur akhiri() di HalamanKuis: menghentikan penghitung, menyalin jawaban, menghitung skor, lalu menjalankan SimpanHasil.

### Pekerjaan

Merancang model soal yang mendukung pilihan tunggal, pilihan ganda kompleks, dan soal matriks. Membuat halaman kuis yang menampilkan teks bacaan, gambar, dan opsi jawaban sesuai tipe soal. Menyusun penilaian sesuai aturan SNBT. Mengimplementasikan tiga bentuk multithreading pada alur kuis: SwingWorker untuk memuat soal dan gambar, Runnable untuk penghitung waktu, dan Thread untuk penyimpanan hasil ke database.

### Isi logbook

1. Menyusun kelas Question dengan atribut teks soal, bacaan, gambar, opsi, kunci, pernyataan, dan kolom matriks agar satu kelas bisa menampung tiga tipe soal.
2. Membuat method penilaian per soal dengan aturan SNBT, yaitu soal dinilai benar hanya jika semua jawaban sesuai kunci.
3. Membangun HalamanKuis berisi header judul, nomor soal, dan sisa waktu, area soal yang bisa digulir, serta tombol Periksa, Lanjut, dan Menu.
4. Membuat tampilan opsi untuk soal MULTIPLE_SELECT dengan pilihan yang bisa dipilih lebih dari satu dan soal MATRIX dengan sel per pernyataan.
5. Membuat QuizWorker turunan SwingWorker untuk mengambil soal dan memuat gambar di thread latar sehingga antarmuka tidak membeku.
6. Membuat kelas Penghitung yang mengimplementasikan Runnable untuk menghitung mundur waktu kuis di thread terpisah dan memperbarui label melalui invokeLater.
7. Membuat kelas SimpanHasil turunan Thread untuk menyimpan hasil kuis ke database tanpa menahan EDT.
8. Menguji alur kuis dari pemuatan soal sampai hasil tersimpan, termasuk kondisi waktu habis.

## Sobi: kerangka aplikasi dan identitas pengguna

### File

- **Main.java**: JFrame utama, CardLayout, konstanta nama halaman, perpindahan halaman, dan MusicPlayer (implements Runnable).
- **HalamanWelcome.java**: halaman awal tempat pengguna memasukkan nama dan password, proses masuk memakai SwingWorker.
- **DatabaseConnection.java**: koneksi JDBC ke database quibee_db.

### Materi yang perlu dipelajari

- CardLayout: cara mendaftarkan panel dengan nama dan berpindah halaman dengan show.
- Siklus hidup JFrame dan pemanggilan antarmuka melalui SwingUtilities.invokeLater di method main.
- JDBC dasar: DriverManager.getConnection, URL koneksi MySQL, try-with-resources.
- MusicPlayer: thread pemutar musik latar yang berjalan terus dan bisa dihentikan.
- Alur masuk di HalamanWelcome: validasi input, SwingWorker untuk mengecek atau membuat pengguna, lalu pindah ke halaman menu.
- Hashing password SHA-256 dengan salt (dipanggil dari QuizDAO), cukup paham konsep dan alasan password tidak disimpan dalam bentuk asli.

### Pekerjaan

Menyusun kerangka aplikasi berupa satu frame dengan CardLayout sebagai pengatur perpindahan halaman. Membuat koneksi database yang dipakai seluruh DAO. Membuat halaman awal untuk identitas pengguna beserta proses masuk yang berjalan di thread latar. Menambahkan musik latar yang berjalan pada thread tersendiri.

### Isi logbook

1. Membuat class DatabaseConnection yang menyimpan URL, user, dan password database serta method untuk membuka koneksi.
2. Menguji koneksi ke database quibee_db dan memastikan driver MySQL terbaca.
3. Membuat Main.java berisi JFrame dan CardLayout, lalu mendaftarkan halaman Welcome, Menu, Kuis, Hasil, dan Riwayat.
4. Membuat method perpindahan halaman yang dipanggil oleh halaman lain.
5. Membuat MusicPlayer yang mengimplementasikan Runnable agar musik latar diputar di thread terpisah dari antarmuka.
6. Membuat HalamanWelcome dengan input nama dan password serta pesan kesalahan untuk input kosong atau password salah.
7. Menggunakan SwingWorker pada proses masuk agar pengecekan ke database tidak membuat jendela membeku.
8. Menguji alur masuk untuk pengguna baru dan pengguna lama.

## Veby: tema dan pemilihan kategori

### File

- **UITheme.java**: palet warna, font, gaya tombol, panel, area teks, panel opsi, dan penskalaan gambar.
- **HalamanUtama.java**: kelas induk semua halaman, berisi latar, label pesan, helper tata letak (baris, tumpuk, deretKanan), dan dialog bertema.
- **HalamanMenu.java**: halaman pemilihan kategori dan level, data dimuat dengan SwingWorker.

### Materi yang perlu dipelajari

- Custom painting dengan paintComponent dan Graphics2D (gradasi, sudut membulat, transparansi untuk efek glassmorphism).
- Pewarisan: semua halaman meng-extends HalamanUtama sehingga label pesan, helper tata letak, dan dialog bisa dipakai ulang.
- Interface Scrollable pada PanelGulir dan alasan panel soal perlu mengikuti lebar viewport.
- Kustomisasi JOptionPane menjadi dialog bertema (method tanya dan pesanDialog).
- SwingWorker untuk memuat daftar kategori dan level dari database.
- Aturan palet di jobdesc: warna utama bukan hijau.

### Pekerjaan

Menentukan identitas visual aplikasi dalam satu kelas UITheme. Membuat komponen yang dipakai ulang oleh semua halaman melalui kelas induk HalamanUtama. Membuat halaman pemilihan kategori dan level yang datanya dimuat di thread latar.

### Isi logbook

1. Menyusun palet warna, ukuran font, dan konstanta tampilan di UITheme.
2. Membuat tombol bertema dengan sudut membulat dan efek saat kursor berada di atas tombol.
3. Membuat panel kaca semi transparan, area teks, panel gulir, dan panel opsi jawaban beserta pewarnaan opsi benar dan salah.
4. Membuat method penskalaan gambar soal agar gambar muat di area kuis.
5. Membuat kelas HalamanUtama sebagai induk semua halaman dengan latar gradasi, label pesan, dan helper tata letak.
6. Membuat dialog konfirmasi dan pesan yang mengikuti tema aplikasi sebagai pengganti JOptionPane bawaan.
7. Membuat HalamanMenu untuk memilih kategori dan level, dengan data dimuat menggunakan SwingWorker.
8. Merapikan tampilan seluruh halaman agar konsisten dengan palet.

## Dani: data hasil, riwayat, dan progres

### File

- **QuizDAO.java**: seluruh query database: pengguna, kategori, level, soal, penyimpanan sesi dan jawaban, progres level, dan riwayat.
- **HalamanHasil.java**: ringkasan skor, jumlah benar, durasi, dan predikat setelah kuis selesai.
- **HalamanRiwayat.java**: daftar riwayat belajar, dimuat dengan MuatRiwayatThread (extends Thread).

### Materi yang perlu dipelajari

- PreparedStatement dan alasan memakainya untuk mencegah SQL injection.
- Transaksi JDBC: setAutoCommit(false), commit, rollback pada method simpanHasil.
- Mengambil id hasil insert dengan getGeneratedKeys.
- Struktur tabel quiz_sessions, quiz_answers, dan user_level_progress serta hubungan antartabel.
- Query riwayat dengan JOIN dan urutan waktu.
- MuatRiwayatThread: thread turunan Thread yang mengambil data lalu memperbarui tabel melalui invokeLater.

### Pekerjaan

Membuat lapisan akses data untuk seluruh aplikasi. Menyimpan satu sesi kuis beserta jawaban per soal dan memperbarui progres level dalam satu transaksi. Membuat halaman hasil setelah kuis dan halaman riwayat belajar yang datanya dimuat di thread terpisah.

### Isi logbook

1. Membuat QuizDAO dengan query untuk mengambil kategori, level, dan soal beserta tipe soal dan item matriks.
2. Membuat method simpanHasil yang menyimpan data ke quiz_sessions dan quiz_answers serta memperbarui user_level_progress dalam satu transaksi.
3. Menambahkan rollback agar data tidak tersimpan sebagian ketika terjadi kesalahan.
4. Membuat query riwayat belajar per pengguna.
5. Membuat HalamanHasil yang menampilkan skor, jumlah benar, durasi pengerjaan, dan predikat.
6. Membuat HalamanRiwayat dengan tabel riwayat yang dimuat oleh MuatRiwayatThread turunan Thread.
7. Menguji penyimpanan hasil dengan memeriksa isi tabel di MySQL setelah kuis selesai.
8. Menyusun dokumentasi pengujian.

## Catatan perbedaan dengan jobdesc

- Jobdesc menaruh DatabaseConnection, QuizDAO, dan halaman hasil pada Liya. Karena setiap orang hanya memegang 3 file, ketiganya dipindah ke Sobi dan Dani supaya Liya fokus pada alur kuis.
- Jobdesc bagian 6 nomor 6 meminta javax.swing.Timer untuk waktu kuis. Kode sekarang memakai Penghitung (implements Runnable) sebagai gantinya. Perlu disepakati tim mana yang dipakai.
- Jobdesc menyebut UITheme berada di package utils dan ada cache gambar. Kode sekarang belum memakai package dan belum ada cache gambar.
- Dashboard, analitik progres, ProgressDAO, UserDAO, CategoryDAO, dan LevelDAO tidak ada sebagai file sendiri karena batas 12 file. Fungsinya digabung ke QuizDAO, HalamanMenu, dan HalamanRiwayat.
