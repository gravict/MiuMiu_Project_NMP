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
$id_pesanan = $id_pesanan ?? 0;

$stmt = $conn->prepare("SELECT id, rating, komentar
                        FROM ulasan
                        WHERE id_pesanan=?");

$stmt->bind_param("i", $id_pesanan);

if (!$stmt->execute()) {
    echo json_encode(["result" => "error", "message" => $stmt->error]);
    $stmt->close();
    $conn->close();
    exit;
}

$result = $stmt->get_result();

if ($result->num_rows > 0) {
    $data = $result->fetch_assoc();

    echo json_encode([
        "result" => "success",
        "sudah_ada" => true,
        "data" => $data
    ]);
} else {
    echo json_encode([
        "result" => "success",
        "sudah_ada" => false
    ]);
}

$stmt->close();
$conn->close();
?>