-- UAS I - Fitur User Profile (SIKURSUS Desktop)
-- Skrip ini OPSIONAL: aplikasi juga menjalankannya otomatis saat start.
USE db_sikursus;

CREATE TABLE IF NOT EXISTS users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1
);

-- Kolom profil baru (jalankan SEKALI; abaikan error "Duplicate column" bila sudah ada)
ALTER TABLE users ADD COLUMN nama_lengkap VARCHAR(100) NULL;
ALTER TABLE users ADD COLUMN email VARCHAR(100) NULL;
ALTER TABLE users ADD COLUMN no_hp VARCHAR(20) NULL;
ALTER TABLE users ADD COLUMN foto_profil MEDIUMBLOB NULL;

-- Akun awal (hash PBKDF2, bukan teks biasa). INSERT IGNORE: akun yang sudah ada tidak ditimpa.
--   admin    / admin123
--   operator / operator123
INSERT IGNORE INTO users (username, password_hash, role, aktif, nama_lengkap, email, no_hp) VALUES
('admin', '120000:/jH0rsSavBLZmT+lSspP1w==:wWMj/jzjiLmqK3J6Bwe2WzjuWoj8mOPvGtCv3GEMCDo=', 'ADMIN', 1, 'Administrator', 'admin@gmail.com', '081234567890'),
('operator', '120000:JKfdGAjxFcAFinl98ldPeA==:eJPimsj2tlqUrkpxTqpV9CDqwYqENRqTPxu4zoc04zg=', 'OPERATOR', 1, 'Operator SIKURSUS', 'operator@gmail.com', '08123456789');
