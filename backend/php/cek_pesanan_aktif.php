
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
    echo json_encode([
        "result" => "error",
        "message" => "Connection failed"
    ]);
    exit;
}

extract($_POST);

$id_tukang = $id_tukang ?? 0;

if ($id_tukang <= 0) {
    echo json_encode([
        "result" => "error",
        "message" => "ID tukang tidak valid"
    ]);
    $conn->close();
    exit;
}

$stmt = $conn->prepare(
    "SELECT id FROM pesanan
     WHERE id_tukang = ?
     AND (status_pesanan = 'in_progress' OR status_pesanan = 'waiting_approval')
     LIMIT 1"
);

$stmt->bind_param("i", $id_tukang);
$stmt->execute();

$result = $stmt->get_result();

$ada_pesanan = ($result->num_rows > 0) ? 1 : 0;

echo json_encode([
    "result" => "success",
    "ada_pesanan" => $ada_pesanan,
    "message" => $ada_pesanan
        ? "Tukang memiliki pesanan aktif"
        : "Tukang tidak memiliki pesanan aktif"
]);

$stmt->close();
$conn->close();
?>
