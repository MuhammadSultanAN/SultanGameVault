# GameVault — Game Collection Manager

Aplikasi desktop Java Swing untuk mengelola koleksi video game pribadi, dengan tampilan *dark gaming* yang terinspirasi dari IGN dan Backloggd.

| Identitas | |
|---|---|
| **Nama** | Muhammad Sultan Adi Nugraha |
| **NIM** | L0125055 |
| **Kelas** | C |
| **Program** | GameVault |

---

## Deskripsi

GameVault memungkinkan pengguna menyimpan, melihat, menambah, mengubah, menghapus, mencari, dan memfilter data game. Data disimpan di file CSV sehingga tetap ada setelah aplikasi ditutup. Program dibuat untuk memenuhi tugas praktikum pemrograman Java GUI.

## Fitur

- **Dashboard** — featured game, koleksi dengan cover, statistik otomatis (Total Games, Playing, Completed, Plan to Play), Recently Added, Average Rating, dan Top Genre.
- **My Games** — tabel `JTable` dengan kolom ID, Title, Genre, Platform, Release Year, Rating, Status.
  - Create, Read, Update, Delete (dengan dialog konfirmasi sebelum hapus).
  - Search judul secara langsung (tanpa membedakan huruf besar/kecil).
  - Filter berdasarkan genre, platform, dan status (bisa dikombinasikan).
  - Memilih baris tabel otomatis mengisi form untuk diedit.
  - Tombol Clear membersihkan pilihan dan form.
- **Add Game** — form tambah game dengan validasi lengkap dan pesan error yang jelas.
- **Cover game** — unggah Portrait Cover dan Landscape Banner per game. Gambar disalin ke `data/assets/covers/` dan path-nya disimpan di CSV.
- **Import / Export CSV** — dari sidebar. Import *menggabungkan* data (tidak menghapus koleksi lama).
- **Auto-save** — setiap perubahan langsung disimpan ke `data/games.csv`.
- **Data contoh** — 6 game awal dibuat hanya jika `games.csv` belum ada atau benar-benar kosong (0 byte).

## Screenshot

### Dashboard
![Dashboard](screenshots/dashboard.png)

### My Games / Game Collection
![Game Collection](screenshots/collection.png)

### Add Game
![Add Game](screenshots/add-game.png)

> Screenshot di atas diambil dari aplikasi yang benar-benar dijalankan. Untuk mengambil ulang di komputer sendiri, lihat bagian [Cara mengambil screenshot](#cara-mengambil-screenshot).

## Teknologi

- Java 17 atau lebih baru
- Java Swing (tanpa JavaFX, tanpa library eksternal)
- `ArrayList<Game>` sebagai penyimpanan data saat aplikasi berjalan
- `JTable` + `DefaultTableModel`
- `java.nio.file.Files`, `BufferedReader`, `BufferedWriter` untuk CSV
- Tanpa database SQL dan tanpa API eksternal

## Struktur Folder

```
GameVault/
├── src/
│   ├── Main.java                      # entry point (SwingUtilities.invokeLater)
│   ├── model/
│   │   └── Game.java                  # model data game
│   ├── view/
│   │   └── MainFrame.java             # seluruh GUI: sidebar, dashboard, tabel, form, cover
│   ├── controller/
│   │   └── GameController.java        # ArrayList, CRUD, search, filter, statistik, validasi
│   └── util/
│       └── CSVHandler.java            # baca/tulis/parse/escape CSV
├── data/
│   ├── games.csv                      # data koleksi (dibuat otomatis bila belum ada)
│   └── assets/covers/                 # gambar cover (portrait/ dan banner/)
├── screenshots/
│   ├── dashboard.png
│   ├── collection.png
│   └── add-game.png
├── run.sh / run.bat                   # skrip kompilasi + jalankan
└── README.md
```

## Cara Menjalankan

Prasyarat: **JDK 17+** (cek dengan `java -version` dan `javac -version`).

**Cara cepat**

- Linux / macOS: `./run.sh`
- Windows: `run.bat`

**Manual** (jalankan dari folder utama `GameVault/`)

```bash
mkdir out
javac -d out $(find src -name "*.java")     # Windows PowerShell: javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out Main
```

> Jalankan dari folder utama proyek agar `data/games.csv` terbaca di lokasi yang benar.

**Di IDE (IntelliJ / Eclipse / NetBeans):** buka folder proyek, tandai `src` sebagai *Sources Root*, lalu jalankan `Main.java` dengan *working directory* = folder `GameVault`.

### Cara mengambil screenshot

1. Jalankan aplikasi.
2. Dashboard: buka menu **Dashboard**, tangkap jendela, simpan sebagai `screenshots/dashboard.png`.
3. Koleksi: buka **My Games** (klik satu baris agar form terisi), simpan sebagai `screenshots/collection.png`.
4. (Opsional) halaman **Add Game** → `screenshots/add-game.png`.
5. Commit ke Git dengan path yang sama agar gambar tampil di GitHub.

## Penerapan Materi Java

### 1. File I/O
Dikerjakan di `util/CSVHandler.java` dan dipanggil oleh `GameController`.
- **Membaca**: `Files.newBufferedReader(...)` + `BufferedReader.readLine()` saat aplikasi dibuka (`loadData()`).
- **Menyimpan**: `Files.newBufferedWriter(...)` + `BufferedWriter`; dipanggil otomatis setelah setiap Create/Update/Delete. Data ditulis ke file `.tmp` lalu menggantikan file asli, sehingga file lama tidak rusak bila penulisan gagal.
- **Folder `data/` dibuat otomatis** dengan `Files.createDirectories(...)`.
- **Import & Export** CSV lewat `JFileChooser` di sidebar.
- **Menyalin gambar** cover memakai `ImageIO` dan `Files.copy(...)`.
- **Escaping CSV**: teks yang mengandung koma, tanda kutip, atau baris baru dibungkus `"..."`, dan `"` digandakan menjadi `""`. Parser (`parseLine`) membaca format yang sama.

### 2. Java Exception
| Exception | Dipakai untuk |
|---|---|
| `IOException` | File tidak bisa dibaca/ditulis/ditemukan. Ditangkap di GUI dan ditampilkan sebagai dialog error. Perubahan di memori dibatalkan (*rollback*) bila penyimpanan gagal. |
| `NumberFormatException` | `Integer.parseInt` / `Double.parseDouble` pada Release Year dan Rating; diubah menjadi pesan yang mudah dipahami. |
| `IllegalArgumentException` | Validasi input (judul kosong, genre belum dipilih, rating di luar 0–10, ID ganda) dan baris CSV rusak. |
| `try-with-resources` | `BufferedReader` dan `BufferedWriter` selalu ditutup otomatis. |

Baris CSV yang rusak **tidak** menghentikan program: baris dilewati, dilaporkan ke pengguna, dan file asli dicadangkan sebagai `games.csv.bak`.

### 3. String Operation
- `trim()` + `replaceAll("\\s+", " ")` — membersihkan spasi berlebih pada judul.
- `toLowerCase()` + `contains()` — pencarian judul tanpa membedakan huruf besar/kecil.
- `equalsIgnoreCase()` — membandingkan status, genre, platform, dan ID.
- `isBlank()` — validasi input kosong.
- `replace(',', '.')` — rating `9,5` diterima sebagai `9.5`.
- `startsWith()`, `endsWith()`, `String.join()`, `String.format()` — header CSV, ekstensi file, dan penulisan baris.

### 4. Collections
`GameController` menyimpan seluruh data di `ArrayList<Game> games`.
- `add()` — menambah game dan import.
- `remove()` — menghapus game.
- `get()` — mengambil game dari baris tabel yang dipilih.
- `size()` — total game dan jumlah baris.
- *for-each* — pencarian, filter, statistik, dan penulisan CSV.

Tabel `JTable` selalu dibangun ulang dari `ArrayList` hasil `filter(...)`, sehingga isi tabel konsisten dengan data.

## Format CSV

File: `data/games.csv` (encoding UTF-8, baris pertama adalah header).

```csv
id,title,genre,platform,releaseYear,rating,status,portraitPath,bannerPath
G001,Elden Ring,RPG,PC,2022,9.5,Completed,data/assets/covers/portrait/xxx.png,data/assets/covers/banner/yyy.png
G007,"Mario Kart 8, ""Deluxe""",Racing,Nintendo Switch,2017,8.9,Plan to Play,,
```

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | teks | unik (tidak membedakan huruf besar/kecil) |
| `title` | teks | tidak boleh kosong; beri tanda kutip jika ada koma/kutip |
| `genre` | teks | Action, Adventure, RPG, FPS, Racing, Sports, Strategy, Simulation, Horror, Other |
| `platform` | teks | PC, PlayStation 4, PlayStation 5, Xbox One, Xbox Series X/S, Nintendo Switch, Other |
| `releaseYear` | angka bulat | 1950–2100 |
| `rating` | desimal | 0–10, memakai titik desimal |
| `status` | teks | Plan to Play, Playing, Completed, Dropped |
| `portraitPath` | teks | path gambar cover portrait (boleh kosong) |
| `bannerPath` | teks | path gambar banner landscape (boleh kosong) |

Saat **Import**, game dengan `id` yang sudah ada dilewati (data lama tidak ditimpa) dan baris tidak valid dilaporkan. Jika seluruh game dihapus, file hanya berisi header dan **tidak** diisi ulang dengan data contoh.

## Validasi Form

- ID wajib diisi dan unik.
- Title tidak boleh kosong.
- Genre, Platform, dan Status wajib dipilih.
- Release Year harus angka bulat (1950–2100).
- Rating harus angka 0–10.
