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
    die(json_encode([
        "result" => "error",
        "message" => "Connection failed"
    ]));
}

extract($_POST);

$sql = "SELECT
            id,
            id_pesanan,
            foto_progres_url,
            deskripsi,
            tanggal_laporan
        FROM laporan_harian
        WHERE id_pesanan = ?
        ORDER BY tanggal_laporan ASC";

$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $id_pesanan);
$stmt->execute();

$result = $stmt->get_result();

$data = [];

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