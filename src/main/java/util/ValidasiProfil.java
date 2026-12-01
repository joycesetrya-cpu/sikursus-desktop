package util;

import java.util.regex.Pattern;

/** Aturan validasi untuk fitur Profil Saya. Mengembalikan pesan error, atau null jika valid. */
public final class ValidasiProfil {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NO_HP = Pattern.compile("^(\\+62|62|0)[0-9]{8,13}$");

    private ValidasiProfil() {
    }

    public static String cekProfil(String nama, String email, String noHp) {
        if (kosong(nama)) {
            return "Nama lengkap wajib diisi!";
        }
        if (kosong(email)) {
            return "Email wajib diisi!";
        }
        if (!EMAIL.matcher(email.trim()).matches()) {
            return "Format email tidak valid! Contoh: operator@gmail.com";
        }
        if (kosong(noHp)) {
            return "Nomor HP wajib diisi!";
        }
        if (!NO_HP.matcher(noHp.trim()).matches()) {
            return "Nomor HP tidak valid! Contoh: 08123456789";
        }
        return null;
    }

    /**
     * Validasi ganti password. Pemeriksaan password lama terhadap hash
     * dilakukan terpisah (butuh database).
     */
    public static String cekPasswordBaru(String lama, String baru, String konfirmasi) {
        if (kosong(lama)) {
            return "Password lama wajib diisi!";
        }
        if (baru == null || baru.isEmpty()) {
            return "Password baru tidak boleh kosong!";
        }
        if (konfirmasi == null || !baru.equals(konfirmasi)) {
            return "Konfirmasi password baru tidak sama!";
        }
        if (baru.equals(lama)) {
            return "Password baru tidak boleh sama dengan password lama!";
        }
        return null;
    }

    private static boolean kosong(String s) {
        return s == null || s.trim().isEmpty();
    }
}
