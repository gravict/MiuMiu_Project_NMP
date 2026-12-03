
<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json");

$servername = "localhost";
$username = "hybrid_160424077";
$password = "ubaya";
$dbname = "hybrid_160424077";

$conn = new mysqli($servername, $username, $password, $dbname);

if ($conn->connect_error) {
    echo json_encode([
        "result" => "error",
        "message" => "Koneksi database gagal"
    ]);
    exit;
}

$sql = "SELECT id, nama_kategori FROM kategori ORDER BY nama_kategori ASC";
$result = $conn->query($sql);

$data = [];

while ($row = $result->fetch_assoc()) {
    $data[] = [
        "id" => $row['id'],
        "nama_kategori" => $row['nama_kategori']
    ];
}

echo json_encode([
    "result" => "success",
    "data" => $data
]);

$conn->close();
?>
