<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Headers: *");
header("Content-Type: application/json");

$servername = "localhost";
$username = "hybrid_160424077";
$password = "ubaya";
$dbname = "hybrid_160424077";

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) {
    die(json_encode(["result" => "error", "message" => "Connection failed"]));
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

$id = $id ?? 0;
$nama = $nama ?? "";
$no_hp = $no_hp ?? "";
$alamat_url = $alamat_url ?? "";
$peran = $peran ?? "";

$koordinat = ekstrakKoordinatMaps($alamat_url);
$lat = 0.0;
$lng = 0.0;
if ($koordinat != null) {
    $lat = $koordinat['lat'];
    $lng = $koordinat['lng'];
}

$stmt = $conn->prepare("UPDATE pengguna SET nama=?, no_hp=?, alamat_url=?, lat=?, lng=? WHERE id=?");
$stmt->bind_param("sssddi", $nama, $no_hp, $alamat_url, $lat, $lng, $id);

if (!$stmt->execute()) {
    echo json_encode(["result" => "error", "message" => $stmt->error]);
    exit;
}

if ($peran == "tukang") {
    $bio = $bio ?? "";
    $tarif_dasar = $tarif_dasar ?? 0;

    $stmt2 = $conn->prepare("UPDATE profil_tukang SET bio=?, tarif_dasar=? WHERE id_pengguna=?");
    $stmt2->bind_param("sdi", $bio, $tarif_dasar, $id);

    if (!$stmt2->execute()) {
        echo json_encode(["result" => "error", "message" => $stmt2->error]);
        $stmt2->close();
        $stmt->close();
        $conn->close();
        exit;
    }

    $stmt2->close();
}

echo json_encode([
    "result" => "success",
    "new_lat" => $lat,
    "new_lng" => $lng,
    "message" => "Profil berhasil diperbarui"
]);

$stmt->close();
$conn->close();
?>