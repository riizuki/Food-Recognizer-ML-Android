# Food-Recognizer-ML-Android

Aplikasi Android (Java) untuk memindai makanan, menganalisis kandungan gizi secara otomatis menggunakan AI, dan menampilkan resep masakan.

Dibuat dengan arsitektur MVP (Model-View-Presenter) dan Material Design 3.

---

## Fitur Utama

1. **Pemindai Makanan (TFLite Machine Learning)**
   - Mendeteksi jenis makanan secara offline menggunakan kamera atau galeri.
   - Menggunakan model TFLite (food_classification_v1.tflite) berdimensi 192x192.
   - Memiliki ambang batas confidence score sebesar 50% untuk memastikan hasil prediksi akurat.

2. **Analisis Gizi Otomatis (Gemini AI)**
   - Estimasi nutrisi (kalori, karbohidrat, lemak, protein, serat) melalui Google Gemini AI (model `gemini-2.5-flash`).
   - Tersedia fallback placeholder informatif jika API mengalami kegagalan.

3. **Rekomendasi Makanan Berdasarkan Cuaca**
   - Menggunakan OpenWeatherMap API dan sensor suhu perangkat.
   - Memberikan rekomendasi menu sesuai kondisi cuaca sekitar.

4. **Autentikasi & Penyimpanan Cloud (Firebase)**
   - **Firebase Authentication**: Pengguna dapat mendaftar dan masuk secara aman menggunakan Email & Password.
   - **Firebase Realtime Database**: Menyimpan riwayat scan makanan dan daftar menu favorit secara realtime di cloud.
   - **Disk Persistence (Offline Support)**: Data tetap dapat diakses dan disimpan meskipun perangkat sedang offline, dan akan disinkronisasikan otomatis ketika internet kembali aktif.

---

## Akun Uji Coba

Untuk mencoba langsung tanpa registrasi, gunakan akun berikut yang sudah terdaftar di Firebase Auth:

| Field    | Nilai            |
|----------|------------------|
| Email    | admin@gmail.com  |
| Password | admin123         |

---

## Cara Menjalankan Project

### Langkah 1 - Clone Repository

Buka terminal atau command prompt, lalu jalankan perintah berikut:

```bash
git clone https://github.com/riizuki/Food-Recognizer-ML-Android.git
```

Atau klik tombol hijau **"Code"** di halaman GitHub, pilih **"Download ZIP"** dan ekstrak filenya.

### Langkah 2 - Konfigurasi Firebase

File konfigurasi **`google-services.json`** berisi informasi kredensial Firebase dan **tidak disertakan** di repositori demi keamanan. 

Agar aplikasi bisa berjalan:
1. Hubungi pemilik repositori untuk meminta berkas `google-services.json` dan letakkan di dalam folder `/app` proyek Anda.
2. Atau, jika ingin menggunakan Firebase Anda sendiri:
   - Buat proyek baru di [Firebase Console](https://firebase.google.com).
   - Daftarkan aplikasi Android dengan package name `com.foodrecognizer.app`.
   - Aktifkan **Email/Password Authentication** di tab Authentication.
   - Buat **Realtime Database** baru dan aktifkan.
   - Unduh berkas `google-services.json` dari dashboard proyek Firebase Anda, lalu letakkan di folder `/app`.

### Langkah 3 - Buat File .env

File `.env` berisi API Key yang dibutuhkan agar fitur AI dan cuaca berjalan. File ini **tidak disertakan** di repository demi keamanan, jadi kamu perlu membuatnya sendiri.

Caranya:

1. Buka folder project hasil clone/download.
2. Cari file bernama **`.env.example`** di folder paling luar (root).
3. **Salin** file tersebut, lalu **ubah namanya** menjadi **`.env`** (hapus kata "example").
4. Buka file **`.env`** menggunakan Notepad atau editor teks lainnya.
5. Ganti isian placeholder dengan API Key milikmu:

```properties
GEMINI_API_KEY=masukkan_api_key_gemini_kamu_disini
WEATHER_API_KEY=masukkan_api_key_openweather_kamu_disini
```

**Cara mendapatkan API Key:**

- **Gemini AI Key:**
  1. Buka https://aistudio.google.com/app/apikey
  2. Login menggunakan akun Google.
  3. Klik "Create API Key".
  4. Salin key yang muncul, lalu tempelkan di file `.env`.

- **OpenWeatherMap Key:**
  1. Buka https://openweathermap.org/api
  2. Buat akun gratis (klik "Sign Up").
  3. Setelah login, buka menu "API Keys" di dashboard.
  4. Salin key yang tersedia, lalu tempelkan di file `.env`.

---

## Struktur Project (Arsitektur MVP)

```
app/src/main/java/com/foodrecognizer/app/
├── model/          -> Objek Data (User, ScanHistory, FavoriteMeal, dll)
├── view/           -> Activity dan Fragment (tampilan UI)
│   ├── contract/   -> Interface kontrak antara View dan Presenter
│   └── fragment/   -> Fragment Tab (Home, History, Explore, Profile)
├── presenter/      -> Logika bisnis (Presenter)
├── adapter/        -> Adapter UI untuk list dan recycler
└── helper/         -> FirebaseHelper, TFLite Classifier, GeminiService, GPS, dll
```

---

## Teknologi yang Digunakan

| Teknologi             | Fungsi                                      |
|-----------------------|---------------------------------------------|
| Java                  | Bahasa pemrograman utama                    |
| TensorFlow Lite       | Klasifikasi gambar makanan (offline)        |
| Google Gemini AI      | Analisis kandungan gizi                     |
| OpenWeatherMap API    | Data cuaca untuk rekomendasi makanan        |
| TheMealDB API         | Data resep dan kategori makanan             |
| Firebase Auth         | Autentikasi Pengguna                        |
| Firebase Realtime DB  | Penyimpanan cloud & riwayat offline         |
| SharedPreferences     | Penyimpanan pengaturan aplikasi             |
| Material Design 3     | Komponen UI modern                          |
