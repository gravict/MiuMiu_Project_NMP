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

$filterKategori = $filterKategori ?? "";
$filterNama = $filterNama ?? "";
$urutkan = $urutkan ?? "";
$status = $status ?? "semua";
$lat_user = $lat_user ?? 0;
$lng_user = $lng_user ?? 0;

$sql = "SELECT
        pt.id AS id_tukang,
        pt.kategori_id AS id_kategori,
        p.*,
        pt.*,
        k.nama_kategori,
        (6371 * 2 * ASIN(SQRT(
            POW(SIN(RADIANS(p.lat - $lat_user) / 2), 2) +
            COS(RADIANS($lat_user)) * COS(RADIANS(p.lat)) *
            POW(SIN(RADIANS(p.lng - $lng_user) / 2), 2)
        ))) AS jarak_km
        FROM profil_tukang pt
        INNER JOIN pengguna p ON p.id = pt.id_pengguna
        INNER JOIN kategori k ON pt.kategori_id = k.id
        WHERE 1=1";

if ($filterKategori != "") {
    $sql .= " AND k.nama_kategori = '$filterKategori'";
}

if ($filterNama != "") {
    $sql .= " AND p.nama LIKE '%$filterNama%'";
}

if ($status == "1" || $status == "0") {
    $sql .= " AND pt.status_tersedia = '$status'";
}

if ($urutkan == "jarak") {
    $sql .= " ORDER BY jarak_km ASC";
} else if ($urutkan == "harga") {
    $sql .= " ORDER BY pt.tarif_dasar ASC";
} else if ($urutkan == "rating") {
    $sql .= " ORDER BY pt.rata_rata_rating DESC";
}

$result = $conn->query($sql);

if (!$result) {
    echo json_encode([
        "result" => "error",
        "message" => $conn->error
    ]);
    exit;
}

$data = array();
while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

echo json_encode([
    "lat_user" => $lat_user,
    "lng_user" => $lng_user,
    "result" => "success",
    "data" => $data
]);

$conn->close();
?>