-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema mydb
-- -----------------------------------------------------
-- -----------------------------------------------------
-- Schema db_jasa_tukang
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema db_jasa_tukang
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `db_jasa_tukang` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci ;
USE `db_jasa_tukang` ;

-- -----------------------------------------------------
-- Table `db_jasa_tukang`.`kategori`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_jasa_tukang`.`kategori` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `nama_kategori` VARCHAR(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `nama_kategori` (`nama_kategori` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `db_jasa_tukang`.`pengguna`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_jasa_tukang`.`pengguna` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `nama` VARCHAR(100) NOT NULL,
  `email` VARCHAR(100) NOT NULL,
  `no_hp` VARCHAR(20) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `peran` ENUM('user', 'tukang') NOT NULL,
  `alamat_url` TEXT NULL DEFAULT NULL,
  `lng` DECIMAL(10,7) NULL DEFAULT NULL,
  `lat` DECIMAL(10,7) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `email` (`email` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `db_jasa_tukang`.`pesanan`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_jasa_tukang`.`pesanan` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `id_pelanggan` INT(11) NOT NULL,
  `id_tukang` INT(11) NOT NULL,
  `id_kategori` INT(11) NOT NULL,
  `tanggal_mulai` DATE NOT NULL,
  `estimasi_durasi_hari` INT(11) NULL DEFAULT 1,
  `alamat_kerja` TEXT NOT NULL,
  `deskripsi_pekerjaan` TEXT NOT NULL,
  `total_biaya` DECIMAL(12,2) NOT NULL,
  `metode_pembayaran` ENUM('tunai', 'transfer') NOT NULL,
  `status_pembayaran` ENUM('belum_bayar', 'lunas') NULL DEFAULT 'belum_bayar',
  `persentase_progres` INT(11) NULL DEFAULT 0,
  `status_pesanan` ENUM('pending', 'rejected', 'in_progress', 'waiting_approval', 'done') NULL DEFAULT 'pending',
  `dibuat_pada` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
  PRIMARY KEY (`id`),
  INDEX `idx_pesanan_pelanggan` (`id_pelanggan` ASC) VISIBLE,
  INDEX `idx_pesanan_tukang` (`id_tukang` ASC) VISIBLE,
  INDEX `idx_pesanan_kategori` (`id_kategori` ASC) VISIBLE,
  INDEX `idx_pesanan_status` (`status_pesanan` ASC) VISIBLE,
  INDEX `idx_pesanan_tanggal` (`tanggal_mulai` ASC) VISIBLE,
  CONSTRAINT `fk_pesanan_kategori`
    FOREIGN KEY (`id_kategori`)
    REFERENCES `db_jasa_tukang`.`kategori` (`id`),
  CONSTRAINT `fk_pesanan_pelanggan`
    FOREIGN KEY (`id_pelanggan`)
    REFERENCES `db_jasa_tukang`.`pengguna` (`id`),
  CONSTRAINT `fk_pesanan_tukang`
    FOREIGN KEY (`id_tukang`)
    REFERENCES `db_jasa_tukang`.`pengguna` (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `db_jasa_tukang`.`laporan_harian`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_jasa_tukang`.`laporan_harian` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `id_pesanan` INT(11) NOT NULL,
  `foto_progres_url` VARCHAR(255) NOT NULL,
  `deskripsi` TEXT NOT NULL,
  `tanggal_laporan` DATE NOT NULL,
  PRIMARY KEY (`id`),
  INDEX `idx_laporan_pesanan` (`id_pesanan` ASC) VISIBLE,
  INDEX `idx_laporan_tanggal` (`tanggal_laporan` ASC) VISIBLE,
  CONSTRAINT `fk_laporan_pesanan`
    FOREIGN KEY (`id_pesanan`)
    REFERENCES `db_jasa_tukang`.`pesanan` (`id`)
    ON DELETE CASCADE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `db_jasa_tukang`.`profil_tukang`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_jasa_tukang`.`profil_tukang` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `id_pengguna` INT(11) NOT NULL,
  `bio` TEXT NULL DEFAULT NULL,
  `lama_pengalaman` INT(11) NULL DEFAULT 0,
  `tarif_dasar` DECIMAL(12,2) NOT NULL,
  `status_tersedia` TINYINT(1) NULL DEFAULT 1,
  `rata_rata_rating` DECIMAL(3,2) NULL DEFAULT 0.00,
  `kategori_id` INT(11) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `id_pengguna` (`id_pengguna` ASC) VISIBLE,
  INDEX `fk_profil_tukang_kategori1_idx` (`kategori_id` ASC) VISIBLE,
  CONSTRAINT `fk_profil_pengguna`
    FOREIGN KEY (`id_pengguna`)
    REFERENCES `db_jasa_tukang`.`pengguna` (`id`)
    ON DELETE CASCADE,
  CONSTRAINT `fk_profil_tukang_kategori1`
    FOREIGN KEY (`kategori_id`)
    REFERENCES `db_jasa_tukang`.`kategori` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `db_jasa_tukang`.`portofolio`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_jasa_tukang`.`portofolio` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `id_profil_tukang` INT(11) NOT NULL,
  `judul` VARCHAR(150) NOT NULL,
  `deskripsi` TEXT NULL DEFAULT NULL,
  `foto_sebelum_url` VARCHAR(255) NOT NULL,
  `foto_sesudah_url` VARCHAR(255) NOT NULL,
  `durasi_hari` INT(11) NULL DEFAULT 1,
  `estimasi_biaya` DECIMAL(12,2) NOT NULL,
  `dibuat_pada` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
  PRIMARY KEY (`id`),
  INDEX `idx_portofolio_profil` (`id_profil_tukang` ASC) VISIBLE,
  CONSTRAINT `fk_portofolio_profil`
    FOREIGN KEY (`id_profil_tukang`)
    REFERENCES `db_jasa_tukang`.`profil_tukang` (`id`)
    ON DELETE CASCADE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `db_jasa_tukang`.`ulasan`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_jasa_tukang`.`ulasan` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `id_pesanan` INT(11) NOT NULL,
  `id_pelanggan` INT(11) NOT NULL,
  `id_tukang` INT(11) NOT NULL,
  `rating` INT(11) NOT NULL,
  `komentar` TEXT NULL DEFAULT NULL,
  `dibuat_pada` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
  PRIMARY KEY (`id`),
  UNIQUE INDEX `id_pesanan` (`id_pesanan` ASC) VISIBLE,
  INDEX `idx_ulasan_pelanggan` (`id_pelanggan` ASC) VISIBLE,
  INDEX `idx_ulasan_tukang` (`id_tukang` ASC) VISIBLE,
  CONSTRAINT `fk_ulasan_pelanggan`
    FOREIGN KEY (`id_pelanggan`)
    REFERENCES `db_jasa_tukang`.`pengguna` (`id`),
  CONSTRAINT `fk_ulasan_pesanan`
    FOREIGN KEY (`id_pesanan`)
    REFERENCES `db_jasa_tukang`.`pesanan` (`id`)
    ON DELETE CASCADE,
  CONSTRAINT `fk_ulasan_tukang`
    FOREIGN KEY (`id_tukang`)
    REFERENCES `db_jasa_tukang`.`pengguna` (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
