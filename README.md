# SIKURSUS Desktop - UAS I: Fitur User Profile

Jalankan: `app.Main` (atau `id.ac.uinbukittinggi.sikursus.desktop.Main`). MySQL/XAMPP harus aktif, database `db_sikursus`.

Akun awal (dibuat otomatis hanya jika belum ada): `admin / admin123`, `operator / operator123`.

Alur demo: Login -> menu **Profil > Profil Saya** -> ubah profil -> Simpan Perubahan -> ganti password -> **Keluar > Logout** -> login dengan password baru.

Berkas baru: `model/User`, `dao/UserDAO`, `util/{PasswordUtil,UserSession,WindowManager,UserSeeder,ValidasiProfil}`,
`view/{LoginFrame,DashboardFrame,ProfilSayaFrame,LaporanPesertaFrame,PlaceholderFrame}`, `app/Main`, `sql/uas1_user_profile.sql`.
Kolom baru di tabel `users`: nama_lengkap, email, no_hp, foto_profil (ditambahkan otomatis).
