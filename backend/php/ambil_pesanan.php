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

extract($_POST);
$id_pelanggan = $id_pelanggan ?? 0;
$id_tukang ?? 0;
$status_pesanan ?? "";
$sortBy = $sortBy ?? "";
$lat_tukang = $lat_tukang ?? 0.0;
$lng_tukang = $lng_tukang ?? 0.0;
$id_pesanan = $id_pesanan ?? 0;

if ($id_pelanggan != 0) {
    if ($id_pesanan == 0) {
        $stmt = $conn->prepare("SELECT ps.*, p.nama AS nama_tukang, k.nama_kategori, p.no_hp AS no_hp_tukang
                                FROM pesanan ps
                                INNER JOIN pengguna p ON ps.id_tukang = p.id
                                INNER JOIN kategori k ON ps.id_kategori = k.id
                                WHERE ps.id_pelanggan=?
                                ORDER BY ps.dibuat_pada DESC");

        $stmt->bind_param("i", $id_pelanggan);
    } else {
        $stmt = $conn->prepare("SELECT ps.*, p.nama AS nama_tukang, k.nama_kategori, p.no_hp AS no_hp_tukang
                                FROM pesanan ps
                                INNER JOIN pengguna p ON ps.id_tukang = p.id
                                INNER JOIN kategori k ON ps.id_kategori = k.id
                                WHERE ps.id_pelanggan= ? AND ps.id = ?
                                ORDER BY ps.dibuat_pada DESC");

        $stmt->bind_param("ii", $id_pelanggan, $id_pesanan  );
    }
}

if ($id_tukang != 0) {
    $query = "SELECT ps.*, p.nama AS nama_pelanggan, k.nama_kategori, p.no_hp AS no_hp_pelanggan,
              (6371 * 2 * ASIN(SQRT(
                POW(SIN(RADIANS(ps.lat - $lat_tukang) / 2), 2) +
                COS(RADIANS($lat_tukang)) * COS(RADIANS(ps.lat)) *
                POW(SIN(RADIANS(ps.lng - $lng_tukang) / 2), 2)
              ))) AS jarak_km
              FROM pesanan ps
              INNER JOIN pengguna p ON ps.id_pelanggan = p.id
              INNER JOIN kategori k ON ps.id_kategori = k.id
              WHERE ps.id_tukang=?";

    if ($status_pesanan == 'pending') {
        if ($sortBy == "tarif_termahal") {
            $query = $query . " AND ps.status_pesanan = ? ORDER BY ps.total_biaya DESC";
            $stmt = $conn->prepare($query);
            $stmt->bind_param("is", $id_tukang, $status_pesanan);
        } else if ($sortBy == "jarak_terdekat") {
            $query = $query . " AND ps.status_pesanan = ? ORDER BY jarak_km ASC";
            $stmt = $conn->prepare($query);
            $stmt->bind_param("is", $id_tukang, $status_pesanan);
        } else if ($sortBy == "tanggal_terdekat") {
            $query = $query . " AND ps.status_pesanan = ? ORDER BY ps.tanggal_mulai ASC";
            $stmt = $conn->prepare($query);
            $stmt->bind_param("is", $id_tukang, $status_pesanan);
        }

    } else if ($status_pesanan == 'in_progress/waiting_approval') {
        $status = explode("/", $status_pesanan);
        $status1 = $status[0];
        $status2 = $status[1];
        $query = $query . " AND (ps.status_pesanan = ? OR ps.status_pesanan = ?) ORDER BY ps.dibuat_pada DESC";
        $stmt = $conn->prepare($query);
        $stmt->bind_param("iss", $id_tukang, $status1, $status2);
    } else if ($status_pesanan == 'done') {
        $query = $query . " AND ps.status_pesanan = ? ORDER BY ps.dibuat_pada DESC";
        $stmt = $conn->prepare($query);
        $stmt->bind_param("is", $id_tukang, $status_pesanan);
    }

}

if (!$stmt->execute()) {
    echo json_encode(["result" => "error", "message" => $stmt->error]);
    $stmt->close();
    $conn->close();
    exit;
}

$result = $stmt->get_result();

$data = array();
while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

echo json_encode([
    "result" => "success",
    "data" => $data
]);

$stmt->close();
$conn->close();
?>