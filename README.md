<pre align="center">
 ///////  //     // //// ////////  //////// //////// 
//     // //     //  //  //     // //       //       
//     // //     //  //  //     // //       //       
//     // //     //  //  ////////  //////   //////   
//  // // //     //  //  //     // //       //       
//    //  //     //  //  //     // //       //       
 ///// //  ///////  //// ////////  //////// ////////
</pre>

<p align="center"><b>Latihan Penalaran Umum UTBK-SNBT dalam aplikasi desktop Java Swing</b></p>

---

## Daftar Isi

1. [Tentang QUIBEE](#tentang-quibee)
2. [Fitur](#fitur)
3. [Alur Aplikasi](#alur-aplikasi)
4. [Cara Pakai](#cara-pakai)
5. [Kategori, Level, dan Tipe Soal](#kategori-level-dan-tipe-soal)
6. [Penilaian](#penilaian)
7. [Teknologi](#teknologi)
8. [Arsitektur dan Struktur Kode](#arsitektur-dan-struktur-kode)
9. [Penerapan Konsep PBO](#penerapan-konsep-pbo)
10. [Multithreading](#multithreading)
11. [Basis Data](#basis-data)
12. [Instalasi dan Menjalankan](#instalasi-dan-menjalankan)
13. [Pemecahan Masalah](#pemecahan-masalah)
14. [Anggota Kelompok](#anggota-kelompok)

---

## Tentang QUIBEE

QUIBEE adalah aplikasi *desktop* untuk berlatih soal Penalaran Umum UTBK-SNBT. Pemain memilih kategori dan level, mengerjakan sepuluh soal dalam waktu sepuluh menit, lalu melihat skor, kunci, pembahasan, dan riwayat latihannya. Seluruh data pemain, soal, dan hasil kuis disimpan dalam basis data MySQL.

Proyek ini adalah tugas besar mata kuliah Pemrograman Berorientasi Objek, Teknik Informatika, Universitas Mataram, yang dikerjakan oleh Kelompok 17.

## Fitur

**Akun pemain**
- *Login* dengan nama pemain dan kata sandi.
- Pemain baru terdaftar otomatis saat pertama kali masuk.
- Kata sandi disimpan sebagai *hash* SHA-256 dengan *salt*, bukan teks asli.

**Latihan soal**
- Empat kategori dan sepuluh level untuk setiap kategori.
- Tiga tipe soal, yaitu pilihan tunggal, pilihan jamak, dan matriks.
- Sepuluh soal per sesi dengan batas waktu sepuluh menit dan hitung mundur di layar.
- Soal dapat memuat bacaan dan gambar.
- Tombol Periksa untuk menampilkan kunci dan pembahasan sebelum lanjut ke soal berikutnya.
- Konfirmasi saat pemain menyelesaikan kuis dengan soal yang belum dijawab.

**Hasil dan riwayat**
- Skor, jumlah benar, dan predikat di akhir kuis.
- Pilihan tindak lanjut: ulangi level, lanjut ke level berikutnya, buka riwayat, atau kembali ke menu.
- Riwayat paling banyak 50 sesi terakhir, berisi waktu, kategori, level, skor, jumlah benar, durasi, dan status.

**Lainnya**
- Musik latar yang berjalan di *thread* tersendiri.
- Tampilan seragam melalui `UITheme`.

## Alur Aplikasi

```
Welcome  ->  Menu  ->  Kuis  ->  Hasil  ->  Riwayat
```

Seluruh halaman berada dalam satu `JFrame` dan berpindah lewat `CardLayout` dengan nama kartu WELCOME, MENU, KUIS, HASIL, dan RIWAYAT.

## Cara Pakai

1. **Welcome.** Isi nama pemain dan kata sandi, lalu tekan tombol masuk. Jika nama belum terdaftar, akun dibuat otomatis.
2. **Menu.** Pilih salah satu dari empat kategori, lalu pilih level 1 sampai 10. Tombol Keluar mengembalikan pemain ke halaman Welcome.
3. **Kuis.** Pilih jawaban, tekan Periksa untuk melihat kunci dan pembahasan, lalu tekan Lanjut. Pada soal terakhir tombol Lanjut berubah menjadi Selesai. Tombol Menu membuka konfirmasi untuk keluar dari kuis.
4. **Hasil.** Lihat skor dan predikat. Tombol Level Berikutnya menjadi Level Terakhir dan tidak aktif pada level 10.
5. **Riwayat.** Lihat sesi latihan sebelumnya. Tombol Muat Ulang memperbarui tabel.

## Kategori, Level, dan Tipe Soal

| Kategori | Keterangan |
|---|---|
| Deduktif | Penalaran deduktif |
| Induktif | Penalaran induktif |
| Kuantitatif | Penalaran kuantitatif |
| Mix | Campuran dari beberapa tipe penalaran |

| Tingkat | Level |
|---|---|
| Mudah | 1 sampai 3 |
| Sedang | 4 sampai 7 |
| Sulit | 8 sampai 10 |

| Tipe soal | Cara menjawab |
|---|---|
| Pilihan tunggal | Memilih satu jawaban dari opsi yang tersedia |
| Pilihan jamak | Memilih semua jawaban yang benar |
| Matriks | Memilih satu kolom untuk setiap pernyataan pada baris |

Bank soal berisi 400 soal, sebagian besar bertipe pilihan tunggal.

## Penilaian

- Setiap soal yang benar bernilai 10 poin, sehingga skor maksimal adalah 100.
- Soal pilihan jamak dan matriks dinilai benar hanya jika seluruh pilihan atau seluruh baris tepat.

| Jumlah benar | Predikat |
|---|---|
| 8 sampai 10 | Sangat baik |
| 6 sampai 7 | Baik |
| 4 sampai 5 | Cukup, coba ulangi |
| 0 sampai 3 | Perlu latihan lagi |

## Teknologi

| Komponen | Keterangan |
|---|---|
| Bahasa | Java |
| Antarmuka | Java Swing dan AWT |
| Basis data | MySQL melalui Laragon dan phpMyAdmin |
| Koneksi | JDBC dengan MySQL Connector/J |
| Akses data | *Data Access Object* |
| Pembangunan | Proyek Java biasa tanpa Maven |

## Arsitektur dan Struktur Kode

Seluruh kode terdiri atas 12 *class* utama dan delapan *class* bersarang.

| *Class* | Peran |
|---|---|
| `Main` | Titik masuk program, `JFrame` utama, navigasi `CardLayout`, dan pemutar musik latar |
| `HalamanUtama` | *Abstract class* induk kelima halaman |
| `HalamanWelcome` | Halaman *login* dan pendaftaran otomatis |
| `HalamanMenu` | Pemilihan kategori dan level |
| `HalamanKuis` | Pengerjaan soal, pewaktu, dan konfirmasi akhir kuis |
| `HalamanHasil` | Skor, predikat, dan pilihan tindak lanjut |
| `HalamanRiwayat` | Tabel riwayat latihan pemain |
| `Question` | Model satu soal beserta pilihan, kunci, bacaan, gambar, dan pembahasan |
| `QuizDAO` | Seluruh kueri basis data pemain, soal, dan hasil kuis |
| `QuizWorker` | Pemuatan soal di latar belakang, penghitung waktu, dan penyimpanan hasil |
| `DatabaseConnection` | Penyedia koneksi JDBC |
| `UITheme` | Warna, *font*, dan komponen tampilan yang dipakai bersama |

| *Class* bersarang | Induk | Fungsi |
|---|---|---|
| `MusicPlayer` | `Main` | Memutar musik latar |
| `MuatRiwayatThread` | `HalamanRiwayat` | Memuat riwayat dari basis data |
| `Penghitung` | `QuizWorker` | Menghitung mundur waktu kuis |
| `SimpanHasil` | `QuizWorker` | Menyimpan hasil kuis ke basis data |
| `Kategori` | `QuizDAO` | *Record* data kategori |
| `Riwayat` | `QuizDAO` | *Record* satu baris riwayat |
| `ThemeButton` | `UITheme` | Tombol bertema |
| `PanelGulir` | `UITheme` | Panel yang dapat digulir |

## Penerapan Konsep PBO

| Konsep | Penerapan |
|---|---|
| *Inheritance* | `HalamanWelcome`, `HalamanMenu`, `HalamanKuis`, `HalamanHasil`, dan `HalamanRiwayat` mewarisi `HalamanUtama`, yang mewarisi `JPanel`. `Main` mewarisi `JFrame`. |
| *Abstract class* | `HalamanUtama` |
| *Interface* | `Runnable` pada `MusicPlayer` dan `Penghitung`, serta `Scrollable` pada `PanelGulir` |
| *Final class* | `UITheme` |
| *Record* | `Kategori` dan `Riwayat` di dalam `QuizDAO` |
| *Class* bersarang | Delapan *class* bersarang seperti pada tabel di atas |
| *Data Access Object* | `QuizDAO` memisahkan kueri basis data dari tampilan |

## Multithreading

Aplikasi memakai beberapa *thread* agar tampilan tidak membeku saat mengakses basis data.

| Pekerjaan | Mekanisme |
|---|---|
| Memuat soal dan gambar | `QuizWorker` yang mewarisi `SwingWorker` |
| *Login* | `SwingWorker` anonim di `HalamanWelcome` |
| Memuat daftar kategori | `SwingWorker` anonim di `HalamanMenu` |
| Menghitung waktu kuis | `Penghitung` yang mengimplementasikan `Runnable` |
| Menyimpan hasil kuis | `SimpanHasil` yang mewarisi `Thread` |
| Memuat riwayat | `MuatRiwayatThread` yang mewarisi `Thread` |
| Musik latar | `MusicPlayer` yang mengimplementasikan `Runnable` dan berjalan sebagai *daemon thread* bernama "musik-latar" |

## Basis Data

Basis data bernama `quibee_db` dan terdiri atas 12 tabel.

| Tabel | Isi |
|---|---|
| `categories` | Empat kategori soal |
| `levels` | Level 1 sampai 10 untuk setiap kategori |
| `users` | Akun pemain |
| `question_sources` | Sumber soal |
| `stimuli` | Bacaan yang dipakai bersama beberapa soal |
| `questions` | Soal beserta tipe dan pembahasannya |
| `question_items` | Pernyataan pada soal matriks |
| `answer_options` | Pilihan jawaban dan kuncinya |
| `quiz_sessions` | Sesi kuis setiap pemain |
| `quiz_session_questions` | Soal yang muncul pada tiap sesi |
| `quiz_answers` | Jawaban pemain pada tiap soal |
| `user_level_progress` | Kemajuan pemain pada tiap level |

## Instalasi dan Menjalankan

### Prasyarat

- JDK terpasang.
- MySQL aktif, misalnya melalui Laragon.
- MySQL Connector/J di `lib/mysql-connector-j-26.10.0.jar`.

### Langkah

1. Buat basis data `quibee_db`, lalu impor berkas `quibee_db.sql` melalui phpMyAdmin atau klien MySQL.
2. Periksa `DatabaseConnection.java`. Koneksi bawaannya adalah `jdbc:mysql://localhost:3306/quibee_db` dengan pengguna `root` dan kata sandi kosong. Sesuaikan dengan konfigurasi MySQL di komputer masing-masing.
3. Pastikan folder `asset` berada di folder proyek. Musik dibaca dari `asset/music/musik.wav`, dan gambar soal dari `asset/img/ALTERNATIFA` dan `asset/img/INTEN`.
4. Kompilasi dari folder proyek.

   ```
   javac -cp "lib/mysql-connector-j-26.10.0.jar" -d bin src/*.java
   ```

5. Jalankan program.

   ```
   java -cp "bin;lib/mysql-connector-j-26.10.0.jar" Main
   ```

   Di Linux atau macOS, ganti pemisah `;` dengan `:`.

## Pemecahan Masalah

| Masalah | Yang perlu diperiksa |
|---|---|
| Aplikasi gagal terhubung ke basis data | MySQL sudah aktif, basis data `quibee_db` sudah diimpor, serta pengguna dan kata sandi di `DatabaseConnection.java` sesuai |
| Kesalahan *driver* saat dijalankan | Berkas Connector/J ada di `lib` dan ikut dalam `-cp` |
| Gambar soal tidak tampil | Folder `asset/img` ada dan sesuai dengan nilai `question_image_path` di tabel `questions` |
| Musik tidak terdengar | Berkas `asset/music/musik.wav` ada di folder proyek |
| Soal matriks tidak muncul | Soal dilewati bila pernyataan, kolom, atau kuncinya belum lengkap di tabel `question_items` dan `answer_options` |

## Anggota Kelompok

Kelompok 17

| Anggota | *Class* yang dipegang |
|---|---|
| Liya | `HalamanKuis`, `Question`, `QuizWorker` |
| Sobi | `Main`, `HalamanWelcome`, `DatabaseConnection` |
| Veby | `UITheme`, `HalamanUtama`, `HalamanMenu` |
| Dani | `QuizDAO`, `HalamanHasil`, `HalamanRiwayat` |