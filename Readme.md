# Sistem Absensi Mahasiswa (Java Swing)

Aplikasi **Sistem Absensi Mahasiswa** adalah aplikasi desktop berbasis **Java Swing** yang digunakan untuk mengelola proses absensi perkuliahan. Sistem ini mendukung beberapa peran pengguna, yaitu **Admin**, **Dosen**, dan **Mahasiswa**, dengan alur login terpusat.

---

## Fitur Utama

* Login multi-role (Admin, Dosen, Mahasiswa)
* Admin dapat mengelola data mahasiswa, dosen, dan mata kuliah
* Dosen dapat membuka absensi berdasarkan tanggal dan jam
* Mahasiswa dapat melakukan presensi sesuai jadwal
* Validasi waktu absensi (tidak bisa presensi di luar jam)
* Penyimpanan data menggunakan file teks (`.txt`)
* Tampilan GUI modern menggunakan Java Swing

---

## Struktur Aplikasi

Aplikasi ini terdiri dari **empat class utama**:

1. `LoginAbsensi`
2. `DashboardAdmin`
3. `DashboardDosen`
4. `DashboardMahasiswa`

---

## 1. LoginAbsensi

### Deskripsi

Class ini berfungsi sebagai **gerbang utama aplikasi**. Pengguna harus login terlebih dahulu sebelum masuk ke dashboard sesuai perannya.

### Fitur

* Input username & role
* Validasi data login dari file
* Redirect otomatis ke dashboard sesuai role

### Output

* Admin → `DashboardAdmin`
* Dosen → `DashboardDosen`
* Mahasiswa → `DashboardMahasiswa`

---

## 2. DashboardAdmin

### Deskripsi

Dashboard untuk **Admin** yang bertugas mengelola data sistem.

### Fitur

* Mengelola data mahasiswa
* Mengelola data dosen
* Mengelola mata kuliah
* Menyimpan data ke file teks

### File yang Digunakan

* `admin.txt`
* `mahasiswa.txt`
* `dosen.txt`

---

## 3. DashboardDosen

### Deskripsi

Dashboard untuk **Dosen** yang digunakan untuk membuka dan mengatur absensi.

### Fitur

* Memilih mata kuliah
* Menentukan tanggal absensi
* Mengatur jam mulai dan selesai
* Membuka absensi untuk mahasiswa

### Validasi

* Absensi hanya berlaku pada tanggal dan jam yang ditentukan

### File yang Digunakan

* `absensi.txt`

---

## 4. DashboardMahasiswa

### Deskripsi

Dashboard untuk **Mahasiswa** yang digunakan untuk melihat dan mengisi absensi.

### Fitur

* Melihat daftar absensi
* Filter absensi berdasarkan mata kuliah
* Presensi menggunakan checkbox
* Validasi tanggal dan jam presensi

### Aturan Presensi

* Hanya bisa presensi pada hari yang sama
* Hanya bisa presensi dalam rentang jam yang ditentukan dosen

---

## Format File Data

### absensi.txt

```
Tanggal|Dosen|MataKuliah|Mahasiswa|Status|JamMulai|JamSelesai
```

### mahasiswa.txt

```
NamaMahasiswa|Password|MataKuliah1,MataKuliah2
```

### dosen.txt

```
NamaDosen|Password|MataKuliah
```

---

##  Teknologi yang Digunakan

* Java SE
* Java Swing (GUI)
* File I/O (BufferedReader, FileWriter)
* OOP (Class, Method, Encapsulation)

---

## Cara Menjalankan Aplikasi

1. Pastikan Java JDK sudah terinstall
2. Buka project di IntelliJ IDEA / NetBeans
3. Pastikan semua file `.txt` berada di root project
4. Jalankan class `LoginAbsensi`

---

## Kelebihan Sistem

* Mudah dijalankan tanpa database
* Struktur kode terpisah sesuai peran
* Validasi absensi real-time

---

## Pengembangan Lanjutan

* Integrasi database (MySQL / SQLite)
* Export laporan absensi (PDF / Excel)
* Sistem notifikasi
* Role management lebih kompleks

---

## Catatan

Aplikasi ini dikembangkan sebagai **project pembelajaran GUI**, sehingga masih dapat dikembangkan lebih lanjut sesuai kebutuhan.

---

✨ *Sistem Absensi Mahasiswa – Java Swing*
