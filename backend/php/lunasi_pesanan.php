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

if (!isset($id_pesanan)) {
    echo json_encode([
        "result" => "error",
        "message" => "ID pesanan tidak ditemukan"
    ]);
    exit();
}

$stmt = $conn->prepare(
    "SELECT status_pembayaran, status_pesanan
     FROM pesanan
     WHERE id = ?"
);

$stmt->bind_param("i", $id_pesanan);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows == 0) {
    echo json_encode([
        "result" => "error",
        "message" => "Pesanan tidak ditemukan"
    ]);
    exit();
}

$data = $result->fetch_assoc();

if ($data["status_pembayaran"] == "lunas" || $data["status_pembayaran"] == "selesai") {
    echo json_encode([
        "result" => "error",
        "message" => "Pesanan sudah lunas"
    ]);
    exit();
}

$stmtUpdate = $conn->prepare(
    "UPDATE pesanan
     SET status_pembayaran = 'lunas'
     WHERE id = ?"
);

$stmtUpdate->bind_param("i", $id_pesanan);

if ($stmtUpdate->execute()) {
    echo json_encode([
        "result" => "success",
        "message" => "Pembayaran berhasil diperbarui"
    ]);
} else {
    echo json_encode([
        "result" => "error",
        "message" => "Gagal memperbarui pembayaran"
    ]);
}

$stmt->close();
$stmtUpdate->close();
$conn->close();
?>
