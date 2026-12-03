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

$id_pelanggan = $id_pelanggan ?? 0;
$id_tukang = $id_tukang ?? 0;
$id_kategori = $id_kategori ?? 0;
$tanggal_mulai = $tanggal_mulai ?? "";
$estimasi_durasi_hari = $estimasi_durasi_hari ?? 0;
$alamat_kerja = $alamat_kerja ?? "";
$deskripsi_pekerjaan = $deskripsi_pekerjaan ?? "";
$total_biaya = $total_biaya ?? 0;
$metode_pembayaran = $metode_pembayaran ?? "";
$status_pembayaran = "belum_bayar";
$persentase_progres = 0;
$status_pesanan = "pending";
$lat = 0.0;
$lng = 0.0;

if (
    $id_pelanggan <= 0 || $id_tukang <= 0 || $id_kategori <= 0 ||
    $tanggal_mulai == "" || $estimasi_durasi_hari <= 0 ||
    $alamat_kerja == "" || $deskripsi_pekerjaan == "" ||
    $total_biaya <= 0 || $metode_pembayaran == ""
) {
    echo json_encode([
        "result" => "error",
        "message" => "Data pesanan belum lengkap"
    ]);
    $conn->close();
    exit;
}

$koordinat = ekstrakKoordinatMaps($alamat_kerja);

if ($koordinat != null) {
    $lat = $koordinat['lat'];
    $lng = $koordinat['lng'];
}

$stmt = $conn->prepare("INSERT INTO pesanan
                        (id_pelanggan, id_tukang, id_kategori,
                         tanggal_mulai, estimasi_durasi_hari,
                         alamat_kerja, deskripsi_pekerjaan,
                         total_biaya, metode_pembayaran,
                         status_pembayaran, persentase_progres,
                         status_pesanan, lat, lng)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");

$stmt->bind_param(
    "iiisissdssisdd",
    $id_pelanggan,
    $id_tukang,
    $id_kategori,
    $tanggal_mulai,
    $estimasi_durasi_hari,
    $alamat_kerja,
    $deskripsi_pekerjaan,
    $total_biaya,
    $metode_pembayaran,
    $status_pembayaran,
    $persentase_progres,
    $status_pesanan,
    $lat,
    $lng
);

if ($stmt->execute()) {
    echo json_encode([
        "result" => "success",
        "message" => "Pesanan berhasil dibuat",
        "id_pesanan" => $conn->insert_id
    ]);
} else {
    echo json_encode([
        "result" => "error",
        "message" => $stmt->error
    ]);
}

$stmt->close();
$conn->close();
?>