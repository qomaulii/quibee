# JOB DESCRIPTION TIM PROYEK QUIBEE

## 1. Identitas Proyek

| Keterangan | Detail |
|---|---|
| Nama Proyek | QUIBEE |
| Judul | QUIBEE: Aplikasi Kuis Interaktif untuk Persiapan UTBK-SNBT pada Materi Penalaran Umum Berbasis Java Swing |
| Bahasa Pemrograman | Java |
| GUI | Java Swing |
| Database | MySQL |
| Koneksi Database | JDBC |
| Jumlah Kategori | 4 kategori |
| Jumlah Soal | 400 soal |

QUIBEE merupakan aplikasi kuis interaktif berbasis desktop yang dikembangkan menggunakan Java Swing untuk membantu pengguna berlatih mengerjakan soal Penalaran Umum UTBK-SNBT. Aplikasi menyediakan kategori Penalaran Induktif, Penalaran Deduktif, Penalaran Kuantitatif, dan Mix, yang dilengkapi sistem level serta pencatatan progres pengguna.

## 2. Pembagian Tugas Anggota

### A. Liya

**Penanggung Jawab: Bank Soal, Koneksi Database, dan Modul Kuis**

| No. | Area Pekerjaan | Rincian Tugas | Hasil yang Diharapkan |
|---|---|---|---|
| 1 | Bank Soal | Mengelola dan memvalidasi 400 soal, termasuk kategori, level, pilihan jawaban, kunci jawaban, dan pembahasan. | Bank soal tervalidasi dan siap digunakan. |
| 2 | Koneksi Database | Mengembangkan kelas `DatabaseConnection` untuk menghubungkan aplikasi dengan MySQL menggunakan JDBC. | Koneksi database berfungsi. |
| 3 | QuestionDAO | Mengembangkan proses pengambilan soal, pilihan jawaban, dan pembahasan dari database. | Data soal dapat diakses aplikasi. |
| 4 | QuizDAO | Mengembangkan proses penyimpanan sesi kuis, jawaban pengguna, dan hasil pengerjaan. | Data pengerjaan tersimpan di database. |
| 5 | Model dan Logika Kuis | Mengembangkan model soal, sesi kuis, penilaian, navigasi soal, dan perhitungan skor dengan menerapkan konsep OOP. | Mekanisme kuis berjalan sesuai ketentuan. |
| 6 | Quiz Interface | Mengembangkan halaman pengerjaan kuis, termasuk tampilan soal, pilihan jawaban, navigasi, dan penghitung waktu. | Halaman Quiz. |
| 7 | Result Interface | Mengembangkan tampilan hasil pengerjaan yang memuat skor dan informasi hasil kuis. | Halaman Result. |
| 8 | Answer Review | Mengembangkan tampilan pembahasan dan evaluasi jawaban pengguna. | Halaman Answer Review. |
| 9 | Multithreading | Mengimplementasikan `SwingWorker` atau mekanisme multithreading untuk pemuatan soal dan penyimpanan hasil kuis. | Proses database tidak menghambat antarmuka. |

### B. Sobi

**Penanggung Jawab: Struktur Utama Aplikasi dan Data Pengguna**

| No. | Area Pekerjaan | Rincian Tugas | Hasil yang Diharapkan |
|---|---|---|---|
| 1 | Struktur Aplikasi | Menyiapkan struktur package dan kelas utama aplikasi (`Main`). | Struktur proyek terorganisasi. |
| 2 | Navigasi Utama | Mengembangkan kerangka `JFrame` dan navigasi halaman menggunakan `CardLayout`. | Navigasi ant halaman berfungsi. |
| 3 | UserDAO | Mengembangkan proses penyimpanan dan pengambilan data identitas pengguna. | Data pengguna terhubung dengan database. |
| 4 | CategoryDAO | Mengembangkan proses pengambilan data kategori dari database. | Data kategori dapat digunakan oleh halaman aplikasi. |
| 5 | LevelDAO | Mengembangkan proses pengambilan data level berdasarkan kategori. | Data level dapat digunakan oleh halaman aplikasi. |
| 6 | Welcome Interface | Mengembangkan halaman awal aplikasi. | Halaman Welcome. |
| 7 | User Identity Interface | Mengembangkan halaman untuk memasukkan identitas pengguna. | Halaman User Identity. |
| 8 | Profile and Settings | Mengembangkan halaman profil dan pengaturan pengguna. | Halaman Profile and Settings. |
| 9 | Multithreading | Mengimplementasikan `Thread`, `Runnable`, atau `SwingWorker` untuk proses pemuatan dan penyimpanan data pengguna. | Proses database berjalan di luar EDT. |

### C. Veby

**Penanggung Jawab: UI/UX dan Navigasi Kategori serta Level**

| No. | Area Pekerjaan | Rincian Tugas | Hasil yang Diharapkan |
|---|---|---|---|
| 1 | UI/UX Design | Menentukan konsep visual, warna, tipografi, dan konsistensi desain QUIBEE. | Panduan desain antarmuka. |
| 2 | Reusable Components | Mengembangkan komponen Swing yang dapat digunakan kembali, seperti tombol, panel, kartu informasi, dan label. | Komponen antarmuka konsisten. |
| 3 | Category Selection | Mengembangkan halaman pemilihan kategori soal. | Halaman Category Selection. |
| 4 | Category Overview | Mengembangkan halaman informasi dan ringkasan kategori. | Halaman Category Overview. |
| 5 | Level Selection | Mengembangkan halaman pemilihan level berdasarkan kategori. | Halaman Level Selection. |
| 6 | Level Detail | Mengembangkan halaman informasi tingkat kesulitan dan progres level. | Halaman Level Detail. |
| 7 | Quiz Instructions | Mengembangkan halaman petunjuk sebelum pengguna memulai kuis. | Halaman Quiz Instructions. |
| 8 | Integrasi Data | Mengintegrasikan tampilan kategori dan level dengan `CategoryDAO` serta `LevelDAO` yang dikembangkan Sobi. | Data kategori dan level ditampilkan dari database. |
| 9 | Multithreading | Mengimplementasikan `SwingWorker` untuk pemuatan data kategori dan level. | Proses pemuatan data tidak menghambat antarmuka. |

### D. Dani

**Penanggung Jawab: Dashboard, Riwayat Pengerjaan, dan Analisis Progres**

| No. | Area Pekerjaan | Rincian Tugas | Hasil yang Diharapkan |
|---|---|---|---|
| 1 | Dashboard | Mengembangkan halaman utama yang menampilkan ringkasan aktivitas dan progres pengguna. | Halaman Dashboard. |
| 2 | Learning History | Mengembangkan halaman riwayat pengerjaan kuis pengguna. | Halaman Learning History. |
| 3 | Progress Analytics | Mengembangkan halaman analisis perkembangan hasil pengerjaan pengguna. | Halaman Progress Analytics. |
| 4 | ProgressDAO | Mengembangkan proses pengambilan data progres pengguna dari database. | Data progres dapat diakses aplikasi. |
| 5 | History Query | Mengembangkan query untuk mengambil riwayat sesi dan hasil pengerjaan kuis. | Data riwayat dapat ditampilkan. |
| 6 | Visualisasi Data | Mengembangkan grafik atau statistik progres menggunakan XChart apabila disetujui dan sesuai kebutuhan. | Visualisasi perkembangan pengguna. |
| 7 | Integrasi Database | Mengintegrasikan data dari tabel `quiz_sessions`, `quiz_answers`, dan `user_level_progress`. | Informasi dashboard dan analitik sesuai data database. |
| 8 | Multithreading | Mengimplementasikan `SwingWorker` untuk pemuatan riwayat dan analisis progres. | Proses pengambilan data tidak menghambat antarmuka. |
| 9 | Pengujian dan Dokumentasi | Melakukan pengujian fitur serta membantu penyusunan dokumentasi aplikasi. | Hasil pengujian dan dokumentasi proyek. |

## 3. Pembagian Halaman Aplikasi

QUIBEE direncanakan memiliki 14 halaman utama dengan pembagian tanggung jawab sebagai berikut.

| No. | Halaman | Penanggung Jawab |
|---|---|---|
| 1 | Welcome | Sobi |
| 2 | User Identity | Sobi |
| 3 | Dashboard | Dani |
| 4 | Profile and Settings | Sobi |
| 5 | Category Selection | Veby |
| 6 | Category Overview | Veby |
| 7 | Level Selection | Veby |
| 8 | Level Detail | Veby |
| 9 | Quiz Instructions | Veby |
| 10 | Quiz | Liya |
| 11 | Result | Liya |
| 12 | Answer Review | Liya |
| 13 | Learning History | Dani |
| 14 | Progress Analytics | Dani |

## 4. Pembagian Pengembangan DAO

| No. | Komponen | Penanggung Jawab | Fungsi |
|---|---|---|---|
| 1 | `DatabaseConnection` | Liya | Mengatur koneksi aplikasi dengan MySQL menggunakan JDBC. |
| 2 | `UserDAO` | Sobi | Mengelola data identitas pengguna. |
| 3 | `CategoryDAO` | Sobi | Mengambil data kategori soal. |
| 4 | `LevelDAO` | Sobi | Mengambil data level setiap kategori. |
| 5 | `QuestionDAO` | Liya | Mengambil soal, pilihan jawaban, dan pembahasan. |
| 6 | `QuizDAO` | Liya | Mengelola sesi kuis, jawaban, dan hasil pengerjaan. |
| 7 | `ProgressDAO` | Dani | Mengambil dan mengelola data progres pengguna. |

Veby menggunakan data kategori dan level yang disediakan melalui DAO untuk ditampilkan pada halaman navigasi kategori dan level.

## 5. Implementasi Multithreading

| No. | Penanggung Jawab | Implementasi |
|---|---|---|
| 1 | Sobi | Proses penyimpanan dan pemuatan identitas pengguna. |
| 2 | Veby | Proses pemuatan kategori dan level dari database. |
| 3 | Liya | Proses pemuatan soal serta penyimpanan jawaban dan hasil kuis. |
| 4 | Dani | Proses pemuatan riwayat pengerjaan dan analisis progres. |

**Catatan:** Penggunaan `javax.swing.Timer` untuk penghitung waktu kuis merupakan mekanisme penjadwalan pada Swing, bukan implementasi multithreading tersendiri. Seluruh pembaruan komponen antarmuka harus dilakukan pada Event Dispatch Thread (EDT).

## 6. Ketentuan Integrasi dan Koordinasi

| No. | Ketentuan | Keterangan |
|---|---|---|
| 1 | Database | Seluruh anggota menggunakan database yang sama, yaitu `quibee_db`. |
| 2 | Koneksi JDBC | Seluruh anggota menggunakan kelas `DatabaseConnection` yang disediakan Liya. |
| 3 | Struktur Package | Penamaan package, kelas, dan metode harus mengikuti kesepakatan tim. |
| 4 | Perubahan Database | Perubahan struktur tabel atau relasi harus dikomunikasikan kepada seluruh anggota. |
| 5 | Integrasi GUI | Seluruh halaman harus dapat diintegrasikan ke dalam `JFrame` utama menggunakan `CardLayout`. |
| 6 | Pengujian | Setiap anggota wajib menguji fitur yang dikembangkan sebelum integrasi. |
| 7 | Perbaikan | Setiap anggota bertanggung jawab memperbaiki kesalahan pada bagian pekerjaannya. |

## 7. Target Akhir Pengerjaan

Seluruh anggota bertanggung jawab memastikan bahwa aplikasi QUIBEE memenuhi ketentuan berikut:

1. Seluruh fitur utama dapat dijalankan dan terintegrasi.
2. Antarmuka aplikasi dikembangkan menggunakan Java Swing.
3. Database MySQL terhubung melalui JDBC.
4. Konsep OOP diterapkan melalui class, object, encapsulation, inheritance, polymorphism, abstraction, dan interface.
5. Penggunaan `Thread`, `Runnable`, atau `SwingWorker` diterapkan pada proses yang sesuai.
6. Data soal, jawaban, hasil pengerjaan, serta progres pengguna dikelola melalui database.
7. Seluruh halaman dapat diakses melalui navigasi aplikasi.
8. Aplikasi dapat dijalankan dan diuji pada satu perangkat.