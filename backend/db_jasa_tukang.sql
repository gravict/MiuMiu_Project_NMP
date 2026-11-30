-- MySQL Workbench Synchronization
-- Generated: 2026-11-30 16:20
-- Model: New Model
-- Version: 1.0
-- Project: Name of the project
-- Author: LEGION

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

ALTER TABLE `db_jasa_tukang`.`kategori` 
DROP COLUMN `ikon_url`;

ALTER TABLE `db_jasa_tukang`.`laporan_harian` 
DROP COLUMN `persentase_saat_ini`;

ALTER TABLE `db_jasa_tukang`.`pengguna` 
DROP COLUMN `dibuat_pada`,
DROP COLUMN `foto_profil_url`,
ADD COLUMN `lng` DECIMAL(10,7) NULL DEFAULT NULL AFTER `alamat_url`,
ADD COLUMN `lat` DECIMAL(10,7) NULL DEFAULT NULL AFTER `lng`,
CHANGE COLUMN `alamat` `alamat_url` TEXT NULL DEFAULT NULL ;

ALTER TABLE `db_jasa_tukang`.`pesanan` 
DROP COLUMN `bukti_bayar_url`;

ALTER TABLE `db_jasa_tukang`.`profil_tukang` 
DROP COLUMN `tautan_maps`,
DROP COLUMN `alamat_basecamp`,
ADD COLUMN `kategori_id` INT(11) NOT NULL AFTER `rata_rata_rating`,
ADD INDEX `fk_profil_tukang_kategori1_idx` (`kategori_id` ASC) VISIBLE;
;

DROP TABLE IF EXISTS `db_jasa_tukang`.`kategori_tukang` ;

ALTER TABLE `db_jasa_tukang`.`profil_tukang` 
ADD CONSTRAINT `fk_profil_tukang_kategori1`
  FOREIGN KEY (`kategori_id`)
  REFERENCES `db_jasa_tukang`.`kategori` (`id`)
  ON DELETE NO ACTION
  ON UPDATE NO ACTION;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
