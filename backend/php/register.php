<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Headers: *");
$servername = "localhost";
$username = "hybrid_160424077";
$password = "ubaya";
$dbname = "hybrid_160424077";

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
   die("Connection failed: " . $conn->connect_error);
}

function ekstrakKoordinatMaps($shortUrl)
{
   $ch = curl_init($shortUrl);
   curl_setopt($ch, CURLOPT_FOLLOWLOCATION, true);
   curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
   curl_setopt($ch, CURLOPT_NOBODY, true);
   curl_setopt($ch, CURLOPT_USERAGENT, "Mozilla/5.0");

   curl_exec($ch);
   $longUrl = curl_getinfo($ch, CURLINFO_EFFECTIVE_URL);
   curl_close($ch);

   if (preg_match('/@(-?\d+\.\d+),(-?\d+\.\d+)/', $longUrl, $match)) {
      return ['lat' => (float) $match[1], 'lng' => (float) $match[2]];
   }

   if (preg_match('/!3d(-?\d+\.\d+)!4d(-?\d+\.\d+)/', $longUrl, $match)) {
      return ['lat' => (float) $match[1], 'lng' => (float) $match[2]];
   }

   return null;
}


extract($_POST);
$stmt = $conn->prepare("INSERT INTO pengguna (nama, email, no_hp, password, peran, alamat_url, lng, lat) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");

$koordinat = ekstrakKoordinatMaps($alamat_url);

if ($koordinat != null) {
   $lat = $koordinat['lat'];
   $lng = $koordinat['lng'];
}

$stmt->bind_param("ssssssdd", $nama, $email, $no_hp, $password, $peran, $alamat_url, $lng, $lat);

if ($stmt->execute()) {
   $last_id = $conn->insert_id;
   if ($peran == 'tukang') {

      $stmt2 = $conn->prepare("
            INSERT INTO profil_tukang
            (id_pengguna, bio, lama_pengalaman, tarif_dasar,
             status_tersedia, rata_rata_rating, kategori_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        ");

      $stmt2->bind_param(
         "isididi",
         $last_id,
         $bio,
         $lama_pengalaman,
         $tarif_dasar,
         $status_tersedia,
         $rata_rata_rating,
         $kategori_id
      );
      if ($stmt2->execute()) {
         $arr = ["result" => "success"];
      } else {
         $arr = ["result" => "error", "message" => "Gagal simpan data tukang"];
      }
   }
   $arr = ["result" => "success"];
} else {
   $arr = ["result" => "error", "message" => "Gagal simpan data"];
}
echo json_encode($arr);
$stmt->close();
$conn->close();

