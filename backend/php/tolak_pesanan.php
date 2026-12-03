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

$id_pesanan = $id_pesanan ?? 0;

if ($id_pesanan <= 0) {
    echo json_encode([
        "result" => "error",
        "message" => "ID pesanan tidak valid"
    ]);
    $conn->close();
    exit;
}

$stmt = $conn->prepare(
    "UPDATE pesanan
     SET status_pesanan = 'rejected'
     WHERE id = ?
     AND status_pesanan = 'pending'"
);

$stmt->bind_param("i", $id_pesanan);

if ($stmt->execute()) {
    if ($stmt->affected_rows > 0) {
        echo json_encode([
            "result" => "success",
            "message" => "Pesanan berhasil ditolak"
        ]);
    } else {
        echo json_encode([
            "result" => "error",
            "message" => "Pesanan tidak ditemukan atau sudah diproses"
        ]);
    }
} else {
    echo json_encode([
        "result" => "error",
        "message" => $stmt->error
    ]);
}

$stmt->close();
$conn->close();
?>
