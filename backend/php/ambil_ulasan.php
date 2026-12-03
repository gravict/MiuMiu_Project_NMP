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
            u.id,
            u.id_pesanan,
            u.id_pelanggan,
            u.id_tukang,
            p.nama AS nama_pelanggan,
            u.rating,
            u.komentar,
            u.dibuat_pada,
            ps.deskripsi_pekerjaan
        FROM ulasan u
        INNER JOIN pengguna p ON u.id_pelanggan = p.id
        INNER JOIN pesanan ps ON ps.id = u.id_pesanan
        WHERE u.id_tukang = ?
        ORDER BY u.dibuat_pada DESC";

$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $id_tukang);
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