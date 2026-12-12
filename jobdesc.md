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
| Jumlah Level | 40 level |
| Jumlah Soal | 400 soal |

QUIBEE merupakan aplikasi kuis interaktif berbasis desktop yang dikembangkan menggunakan Java Swing untuk membantu pengguna berlatih mengerjakan soal Penalaran Umum UTBK-SNBT. Aplikasi menyediakan kategori Penalaran Induktif, Penalaran Deduktif, Penalaran Kuantitatif, dan Mix, yang dilengkapi sistem level, evaluasi hasil pengerjaan, serta pencatatan progres pengguna.

## 2. Standar Visual dan Desain Antarmuka QUIBEE

QUIBEE menggunakan konsep **Gaming Interface × Dark Glassmorphism** dengan identitas visual Dark Navy dan Electric Yellow. Tampilan dirancang menyerupai platform kuis bergaya game, bukan aplikasi administrasi atau sistem manajemen biasa.

Seluruh anggota wajib mengikuti standar visual yang sama agar setiap halaman memiliki identitas dan pengalaman penggunaan yang konsisten.

### 2.1 Palet Warna Resmi

| Nama Warna | Kode HEX | Fungsi Utama |
|---|---|---|
| Deep Navy | `#080D18` | Latar belakang utama aplikasi. |
| Dark Navy | `#111B2E` | Latar alternatif dan area navigasi. |
| Glass Navy | `#1B2940` | Panel, kartu, dan permukaan glassmorphism. |
| Electric Yellow | `#FFD43B` | Tombol utama, CTA, dan elemen interaktif. |
| Bright Yellow | `#FFE16A` | Efek hover dan highlight. |
| Amber | `#F5A623` | Aksen reward, achievement, dan status khusus. |
| Slate Blue | `#34445C` | Tombol sekunder dan elemen pendukung. |
| Warm White | `#F5F3EA` | Teks utama dan bingkai luar gambar soal. |
| Pure White | `#FFFFFF` | Area dalam gambar soal. |
| Secondary Text | `#AAB5C5` | Teks sekunder dan keterangan pendukung. |

**Aturan penggunaan warna:**

1. Deep Navy dan Dark Navy menjadi warna dominan pada seluruh halaman.
2. Electric Yellow digunakan sebagai aksen utama, terutama pada tombol aksi, indikator progres, dan elemen penting.
3. Bright Yellow digunakan untuk memberikan umpan balik visual ketika komponen berinteraksi.
4. Amber digunakan secara terbatas untuk badge, reward, dan status khusus.
5. Slate Blue digunakan untuk tombol sekunder agar tidak bersaing dengan tombol utama.
6. Teks utama harus memiliki kontras yang memadai terhadap latar belakang.
7. Tidak diperkenankan menggunakan warna hijau sebagai warna dominan identitas QUIBEE.

### 2.2 Gaya Antarmuka

1. **Gaming Interface:** gunakan kartu level, indikator XP/progres, badge pencapaian, tombol aksi yang jelas, serta umpan balik visual ketika pengguna berinteraksi.
2. **Dark Glassmorphism:** gunakan panel semi-transparan, border tipis, gradient, bayangan, dan efek glow secara terukur.
3. **Kontras:** setiap teks, tombol, status, dan indikator harus mudah dibedakan dari latar belakang.
4. **Konsistensi:** seluruh halaman menggunakan palet dan gaya komponen yang sama.
5. **Identitas Merek:** tulisan QUIBEE digunakan sebagai identitas sementara pada bagian header sampai logo resmi selesai dibuat.
6. **Implementasi Swing:** efek visual diterapkan menggunakan custom painting, transparansi, gradient, border, dan shadow sesuai kemampuan Java Swing.

### 2.3 Standar Ukuran dan Struktur GUI

Seluruh halaman harus dirancang agar dapat digunakan kembali dan diintegrasikan ke dalam kerangka utama aplikasi.

Ketentuan:

1. Setiap halaman dikembangkan menggunakan `JPanel`, bukan membuat `JFrame` baru.
2. Ukuran jendela utama ditentukan oleh kelas utama aplikasi, bukan oleh masing-masing halaman.
3. Setiap halaman tidak diperbolehkan menetapkan ukuran jendela utama secara mandiri menggunakan `setSize()` atau `setBounds()` pada `JFrame`.
4. Gunakan layout manager seperti `BorderLayout`, `FlowLayout`, `GridLayout`, `BoxLayout`, atau `GridBagLayout` sesuai kebutuhan.
5. Komponen harus menyesuaikan ukuran container melalui layout manager dan tidak bergantung pada koordinat tetap.
6. Setiap halaman harus dapat dipanggil dan dimasukkan ke dalam `CardLayout`.
7. Komponen yang digunakan berulang sebaiknya dibuat sebagai reusable components agar tidak terjadi duplikasi kode.

### 2.4 Standar Bingkai Gambar Soal

Gambar hanya menjadi bagian dari isi soal, bukan pilihan jawaban. Gambar pada kategori Penalaran Kuantitatif dan Mix ditampilkan bersama teks soal pada halaman Quiz.

| Elemen | Aturan |
|---|---|
| Bingkai luar | Warm White `#F5F3EA`, sudut membulat, dan bayangan halus. |
| Area gambar | Pure White `#FFFFFF`. |
| Border | Tipis dan lembut. |
| Posisi | Menyatu dengan area teks atau isi soal. |
| Pilihan jawaban | Tetap berupa teks. |

**Aturan data dan aset gambar:**

1. Path gambar soal disimpan pada kolom `questions.question_image_path`.
2. Berkas fisik disimpan di `asset/img/ALTERNATIFA/` atau `asset/img/INTEN/`.
3. Kolom `answer_options.image_path` tidak digunakan untuk menampilkan gambar pilihan jawaban.
4. Jika satu gambar digunakan oleh beberapa soal, gunakan satu berkas fisik dan gunakan path yang sama pada setiap soal terkait.
5. Gambar tidak perlu dimuat ulang dari disk apabila path yang sama sudah tersedia di cache.
6. Gambar disembunyikan apabila `question_image_path` bernilai `NULL` atau kosong.
7. Pemetaan nomor soal dengan gambar harus diverifikasi berdasarkan PDF sumber dan inventaris aset.
8. Gunakan path relatif dari direktori utama proyek agar aplikasi dapat dijalankan pada perangkat lain.

### 2.5 Komponen Tema Bersama

Kelas `utils/UITheme.java` menjadi sumber konstanta warna, font, dan gaya dasar antarmuka.

Veby bertanggung jawab menjaga konsistensi desain serta mengembangkan reusable components. Seluruh anggota wajib menggunakan konstanta dan komponen bersama tersebut, bukan mendefinisikan palet warna sendiri pada masing-masing halaman.

---

## 3. Pembagian Tugas Anggota

### A. Liya

**Penanggung Jawab: Bank Soal, Koneksi Database, dan Sistem Kuis**

| No. | Area Pekerjaan | Rincian Tugas | Hasil yang Diharapkan |
|---|---|---|---|
| 1 | Bank Soal | Mengelola dan memvalidasi 400 soal, termasuk kategori, level, pilihan jawaban, kunci jawaban, dan pembahasan. | Bank soal tervalidasi. |
| 2 | DatabaseConnection | Mengembangkan koneksi aplikasi ke MySQL menggunakan JDBC. | Koneksi database berfungsi. |
| 3 | QuestionDAO | Mengembangkan proses pengambilan soal, pilihan jawaban, dan pembahasan. | Data soal dapat diakses aplikasi. |
| 4 | QuizDAO | Mengembangkan proses penyimpanan sesi, jawaban, dan hasil pengerjaan. | Data pengerjaan tersimpan. |
| 5 | Model dan Logika Kuis | Mengembangkan model soal, sesi kuis, penilaian, navigasi soal, dan perhitungan skor dengan konsep OOP. | Mekanisme kuis berjalan. |
| 6 | Quiz Interface | Mengembangkan halaman pengerjaan kuis, pilihan jawaban, navigasi, timer, serta gambar isi soal. | Halaman Quiz. |
| 7 | Result Interface | Mengembangkan tampilan hasil pengerjaan dan skor pengguna. | Halaman Result. |
| 8 | Answer Review | Mengembangkan tampilan evaluasi jawaban dan pembahasan soal. | Halaman Answer Review. |
| 9 | Multithreading | Mengimplementasikan `SwingWorker`, `Runnable`, atau `Thread` untuk pemuatan soal dan penyimpanan hasil kuis. | Proses database tidak menghambat GUI. |

### B. Sobi

**Penanggung Jawab: Struktur Utama Aplikasi dan Data Pengguna**

| No. | Area Pekerjaan | Rincian Tugas | Hasil yang Diharapkan |
|---|---|---|---|
| 1 | Struktur Package | Menyiapkan dan menjaga struktur package proyek. | Struktur proyek terorganisasi. |
| 2 | Main Frame | Mengembangkan kerangka `JFrame` utama dan navigasi menggunakan `CardLayout` pada tahap integrasi akhir. | Kerangka aplikasi utama. |
| 3 | UserDAO | Mengembangkan proses penyimpanan dan pengambilan identitas pengguna. | Data pengguna terhubung dengan database. |
| 4 | CategoryDAO | Mengembangkan proses pengambilan data kategori. | Data kategori dapat digunakan. |
| 5 | LevelDAO | Mengembangkan proses pengambilan data level berdasarkan kategori. | Data level dapat digunakan. |
| 6 | Welcome Interface | Mengembangkan halaman awal aplikasi. | Halaman Welcome. |
| 7 | User Identity Interface | Mengembangkan halaman untuk memasukkan identitas pengguna. | Halaman User Identity. |
| 8 | Profile and Settings | Mengembangkan halaman profil dan pengaturan pengguna. | Halaman Profile and Settings. |
| 9 | Multithreading | Mengimplementasikan `Thread`, `Runnable`, atau `SwingWorker` untuk pemuatan dan penyimpanan data pengguna. | Proses database berjalan di luar EDT. |

**Catatan:** Pengembangan halaman Welcome, User Identity, dan Profile and Settings dapat dilakukan secara mandiri sebelum `Main.java` selesai. Setiap halaman cukup menyediakan `JPanel` yang nantinya dipanggil oleh kerangka utama.

### C. Veby

**Penanggung Jawab: UI/UX dan Navigasi Kategori serta Level**

| No. | Area Pekerjaan | Rincian Tugas | Hasil yang Diharapkan |
|---|---|---|---|
| 1 | UI/UX Design | Menjaga konsistensi konsep Gaming Interface × Dark Glassmorphism dan palet warna resmi. | Standar desain QUIBEE. |
| 2 | UITheme | Mengembangkan dan memelihara `utils/UITheme.java` sebagai sumber gaya antarmuka bersama. | Kelas UITheme. |
| 3 | Reusable Components | Mengembangkan tombol, panel glass, kartu level, badge, indikator progres, dan komponen pendukung. | Komponen antarmuka yang dapat digunakan kembali. |
| 4 | Category Selection | Mengembangkan halaman pemilihan kategori soal. | Halaman Category Selection. |
| 5 | Category Overview | Mengembangkan halaman informasi kategori. | Halaman Category Overview. |
| 6 | Level Selection | Mengembangkan halaman pemilihan level berdasarkan kategori. | Halaman Level Selection. |
| 7 | Level Detail | Mengembangkan halaman informasi tingkat kesulitan dan progres level. | Halaman Level Detail. |
| 8 | Quiz Instructions | Mengembangkan halaman petunjuk sebelum pengguna memulai kuis. | Halaman Quiz Instructions. |
| 9 | Integrasi Data | Menghubungkan tampilan kategori dan level dengan `CategoryDAO` serta `LevelDAO` dari Sobi. | Data kategori dan level tampil dari database. |
| 10 | Multithreading | Mengimplementasikan `SwingWorker` untuk pemuatan kategori dan level. | Proses pemuatan tidak menghambat GUI. |

### D. Dani

**Penanggung Jawab: Dashboard, Riwayat, dan Analisis Progres**

| No. | Area Pekerjaan | Rincian Tugas | Hasil yang Diharapkan |
|---|---|---|---|
| 1 | Dashboard | Mengembangkan halaman ringkasan aktivitas dan progres pengguna. | Halaman Dashboard. |
| 2 | Learning History | Mengembangkan halaman riwayat pengerjaan kuis. | Halaman Learning History. |
| 3 | Progress Analytics | Mengembangkan halaman analisis perkembangan hasil pengerjaan. | Halaman Progress Analytics. |
| 4 | ProgressDAO | Mengembangkan proses pengambilan data progres pengguna. | Data progres dapat diakses. |
| 5 | History Query | Mengembangkan query untuk mengambil riwayat sesi dan hasil pengerjaan. | Data riwayat dapat ditampilkan. |
| 6 | Visualisasi Data | Mengembangkan grafik atau statistik progres apabila sesuai kebutuhan. | Visualisasi perkembangan pengguna. |
| 7 | Integrasi Database | Mengintegrasikan data dari `quiz_sessions`, `quiz_answers`, dan `user_level_progress`. | Dashboard dan analitik sesuai data. |
| 8 | Multithreading | Mengimplementasikan `SwingWorker` untuk pemuatan riwayat dan analisis progres. | Proses pengambilan data tidak menghambat GUI. |
| 9 | Pengujian dan Dokumentasi | Menguji fitur dan membantu penyusunan dokumentasi aplikasi. | Hasil pengujian dan dokumentasi. |

---

## 4. Pembagian Halaman Aplikasi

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

Penanggung jawab halaman bertanggung jawab atas implementasi utama halaman tersebut. Namun, pengembangan tetap harus berkoordinasi dengan anggota yang menyediakan DAO, model, dan komponen pendukung.

## 5. Pembagian Pengembangan DAO

| No. | Komponen | Penanggung Jawab | Fungsi |
|---|---|---|---|
| 1 | `DatabaseConnection` | Liya | Mengatur koneksi JDBC ke MySQL. |
| 2 | `UserDAO` | Sobi | Mengelola identitas pengguna. |
| 3 | `CategoryDAO` | Sobi | Mengambil data kategori. |
| 4 | `LevelDAO` | Sobi | Mengambil data level. |
| 5 | `QuestionDAO` | Liya | Mengambil soal, pilihan jawaban, dan pembahasan. |
| 6 | `QuizDAO` | Liya | Mengelola sesi, jawaban, dan hasil kuis. |
| 7 | `ProgressDAO` | Dani | Mengambil dan mengelola data progres pengguna. |

Veby menggunakan data kategori dan level yang disediakan melalui DAO dari Sobi untuk ditampilkan pada halaman navigasi kategori dan level.

## 6. Implementasi Multithreading

Setiap anggota wajib menerapkan konsep multithreading pada bagian pekerjaannya sesuai kebutuhan.

| Penanggung Jawab | Implementasi |
|---|---|
| Sobi | Thread, Runnable, atau SwingWorker untuk penyimpanan dan pemuatan identitas pengguna. |
| Veby | SwingWorker untuk pemuatan kategori dan level. |
| Liya | SwingWorker atau Runnable untuk pemuatan soal serta penyimpanan jawaban dan hasil kuis. |
| Dani | SwingWorker untuk pemuatan riwayat dan analisis progres. |

Ketentuan teknis:

1. Operasi database yang berpotensi memerlukan waktu harus dijalankan di background thread.
2. `run()` dijalankan melalui `Thread.start()`, bukan dipanggil langsung apabila pekerjaan harus berjalan di thread terpisah.
3. `SwingWorker` menggunakan `doInBackground()` untuk pekerjaan background dan `done()` untuk menerima hasil pada EDT.
4. `SwingUtilities.invokeLater()` digunakan untuk menjadwalkan pembaruan antarmuka pada EDT.
5. Seluruh pembaruan komponen Swing harus dilakukan pada EDT.
6. `javax.swing.Timer` digunakan untuk penghitung waktu kuis. Timer Swing bukan pengganti implementasi multithreading karena aksi timer dijalankan pada EDT.

---

## 7. Ketentuan Integrasi dan Koordinasi

### 7.1 Database Bersama

Seluruh anggota menggunakan database yang sama, yaitu `quibee_db`.

File SQL database utama berada pada folder:

`db/`

Struktur folder yang digunakan:

```text
quibee/
├── db/
│   └── quibee_db.sql
├── asset/
│   └── img/
│       ├── ALTERNATIFA/
│       └── INTEN/
├── lib/
└── src/
```

**Ketentuan perubahan database:**

1. Setiap anggota wajib menggunakan struktur database terbaru yang tersedia di folder `db/`.
2. Apabila melakukan perubahan database, baik berupa penambahan tabel, kolom, relasi, perubahan tipe data, constraint, maupun perubahan lainnya, wajib menginformasikannya kepada seluruh anggota.
3. Setelah melakukan perubahan, anggota yang bertanggung jawab wajib melakukan export ulang seluruh database `quibee_db` dalam format `.sql`.
4. Hasil export terbaru harus disimpan di folder `db/` dengan nama file konsisten, yaitu `quibee_db.sql`.
5. File tersebut harus mencakup struktur tabel, relasi, constraint, serta data yang diperlukan untuk menjalankan aplikasi.
6. Jangan hanya mengirim potongan query perubahan tanpa memperbarui file export database utama.
7. Sebelum mengubah struktur tabel yang sudah digunakan anggota lain, komunikasikan terlebih dahulu agar kode DAO, model, dan GUI tidak mengalami konflik.
8. Setiap anggota wajib memperbarui database lokalnya menggunakan file SQL terbaru sebelum melakukan pengujian integrasi.

**Penting:** Jangan melakukan perubahan struktur database secara sepihak tanpa pemberitahuan. Seluruh anggota harus menggunakan satu versi database yang sama agar tidak terjadi perbedaan struktur dan kesalahan saat integrasi.

### 7.2 Koneksi JDBC

1. Seluruh anggota menggunakan kelas `DatabaseConnection.java` yang telah disediakan.
2. Tidak diperkenankan membuat kelas koneksi database baru tanpa koordinasi.
3. Query database ditempatkan pada kelas DAO sesuai tanggung jawab masing-masing.
4. Gunakan `PreparedStatement` untuk query yang melibatkan parameter.
5. Penanganan `SQLException` harus dilakukan secara tepat agar kegagalan database dapat diketahui dan ditangani.

### 7.3 Struktur Package dan Kode

1. Penamaan package, kelas, metode, dan atribut harus mengikuti kesepakatan tim.
2. Setiap anggota wajib menggunakan model dan DAO bersama apabila data yang diperlukan sudah tersedia.
3. Jangan mengubah nama metode atau struktur kelas milik anggota lain tanpa koordinasi.
4. Setiap halaman GUI harus dapat dipanggil dari kelas lain dan tidak bergantung pada `Main.java` secara langsung.
5. Hindari duplikasi kode dengan memanfaatkan reusable components dan metode yang dapat digunakan kembali.

### 7.4 Integrasi GUI

1. Seluruh halaman dikembangkan menggunakan `JPanel`.
2. Kerangka utama menggunakan satu `JFrame` dengan `CardLayout`.
3. Pengaturan ukuran jendela utama dilakukan pada kelas utama aplikasi.
4. Setiap halaman mengikuti ukuran container yang disediakan oleh kerangka utama.
5. Seluruh halaman wajib menggunakan `utils/UITheme.java`.
6. Integrasi `Main.java` dilakukan setelah halaman dan komponen utama selesai dikembangkan.

### 7.5 Pengujian dan Pelaporan

1. Setiap anggota wajib menguji fitur yang dikembangkan sebelum integrasi.
2. Setiap perubahan kode yang memengaruhi anggota lain harus dikomunikasikan.
3. Kesalahan pada bagian pekerjaan masing-masing menjadi tanggung jawab anggota yang bersangkutan.
4. Apabila terdapat perubahan database, anggota wajib menyertakan file export terbaru.
5. Setiap anggota wajib memastikan fitur dapat dijalankan dengan database terbaru sebelum menyerahkan hasil pekerjaan.

---

## 8. Tahapan Pengembangan dan Integrasi

| Tahap | Pekerjaan | Penanggung Jawab |
|---|---|---|
| 1 | Identifikasi kebutuhan dan perancangan database | Liya |
| 2 | Pengumpulan dan penyusunan bank soal | Liya |
| 3 | Pembuatan database dan pengisian data awal | Liya |
| 4 | Persiapan struktur proyek dan koneksi JDBC | Liya dan Sobi |
| 5 | Pengembangan model OOP dan DAO sesuai pembagian | Seluruh anggota |
| 6 | Pengembangan UITheme dan reusable components | Veby |
| 7 | Pengembangan halaman sesuai pembagian jobdesc | Seluruh anggota |
| 8 | Implementasi Thread, Runnable, dan SwingWorker | Seluruh anggota |
| 9 | Pengembangan kerangka utama JFrame dan CardLayout | Sobi |
| 10 | Integrasi seluruh halaman, DAO, dan database | Seluruh anggota |
| 11 | Pengujian fungsional dan perbaikan kesalahan | Seluruh anggota |
| 12 | Dokumentasi dan penyelesaian proyek | Seluruh anggota |

## 9. Hubungan Antaranggota

### Liya dan Sobi
Liya menyediakan struktur database, koneksi JDBC, dan bank soal. Sobi mengembangkan DAO pengguna, kategori, serta level sesuai struktur database yang telah disepakati.

### Sobi dan Veby
Sobi menyediakan kerangka utama aplikasi serta DAO kategori dan level. Veby mengembangkan halaman kategori dan level menggunakan data yang disediakan Sobi.

### Veby dan Liya
Veby menyediakan halaman Quiz Instructions. Liya mengembangkan mekanisme pengerjaan kuis dan mengintegrasikannya dengan halaman petunjuk tersebut.

### Liya dan Dani
Liya memastikan hasil kuis dan jawaban pengguna tersimpan pada database. Dani menggunakan data tersebut untuk menampilkan riwayat pengerjaan dan analisis progres.

### Seluruh Anggota
Seluruh anggota wajib menjaga koordinasi terkait perubahan database, struktur package, model, DAO, antarmuka, dan komponen bersama.

---

## 10. Target Akhir Pengerjaan

Seluruh anggota bertanggung jawab memastikan bahwa aplikasi QUIBEE memenuhi ketentuan berikut:

1. Seluruh fitur utama dapat dijalankan dan terintegrasi.
2. Antarmuka aplikasi dikembangkan menggunakan Java Swing.
3. Database MySQL terhubung melalui JDBC.
4. Konsep OOP diterapkan melalui class, object, encapsulation, inheritance, polymorphism, abstraction, dan interface.
5. Penggunaan `Thread`, `Runnable`, atau `SwingWorker` diterapkan pada proses yang sesuai.
6. Data soal, jawaban, hasil pengerjaan, dan progres pengguna dikelola melalui database.
7. Seluruh halaman dapat diakses melalui navigasi aplikasi.
8. Aplikasi dapat dijalankan dan diuji pada satu perangkat.
9. Seluruh halaman mengikuti palet warna Dark Navy × Electric Yellow dan konsep Gaming Interface × Dark Glassmorphism.
10. Gambar pada soal Kuantitatif dan Mix ditampilkan bersama isi soal menggunakan bingkai putih.
11. Seluruh anggota menggunakan satu versi database yang sama dan memperbarui file export SQL ketika terdapat perubahan.
12. Seluruh komponen GUI dapat diintegrasikan melalui satu kerangka utama aplikasi.

**Ketentuan akhir:** Setiap anggota bertanggung jawab terhadap kualitas, pengujian, dan integrasi bagian pekerjaannya. Pengembangan dilakukan secara terkoordinasi agar seluruh komponen dapat disatukan menjadi satu aplikasi QUIBEE yang konsisten dan berfungsi dengan baik.