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

$stmt = $conn->prepare("SELECT status_pesanan, status_pembayaran
                        FROM pesanan
                        WHERE id=?");

$stmt->bind_param("i", $id_pesanan);

if (!$stmt->execute()) {
    echo json_encode(["result" => "error", "message" => $stmt->error]);
    $stmt->close();
    $conn->close();
    exit;
}

$result = $stmt->get_result();

if ($result->num_rows == 0) {
    echo json_encode(["result" => "error", "message" => "Pesanan tidak ditemukan"]);
    $stmt->close();
    $conn->close();
    exit;
}

$row = $result->fetch_assoc();
$stmt->close();

if ($row['status_pesanan'] != 'waiting_approval' ||
    $row['status_pembayaran'] != 'selesai') {
    echo json_encode([
        "result" => "error",
        "message" => "Pesanan belum dapat diselesaikan"
    ]);
    $conn->close();
    exit;
}

$stmt = $conn->prepare("UPDATE pesanan
                        SET status_pesanan='done'
                        WHERE id=?");

$stmt->bind_param("i", $id_pesanan);

if ($stmt->execute()) {
    echo json_encode([
        "result" => "success",
        "message" => "Pesanan berhasil diselesaikan"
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