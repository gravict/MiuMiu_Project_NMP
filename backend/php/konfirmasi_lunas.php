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
    exit();
}

$stmt = $conn->prepare("SELECT status_pembayaran FROM pesanan WHERE id = ?");
$stmt->bind_param("i", $id_pesanan);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows == 0) {
    echo json_encode([
        "result" => "error",
        "message" => "Pesanan tidak ditemukan"
    ]);
    $stmt->close();
    $conn->close();
    exit();
}

$data = $result->fetch_assoc();
$stmt->close();

if ($data["status_pembayaran"] == "belum_bayar") {
    echo json_encode([
        "result" => "error",
        "message" => "Pelanggan belum melakukan pelunasan"
    ]);
    $conn->close();
    exit();
}

if ($data["status_pembayaran"] == "selesai") {
    echo json_encode([
        "result" => "error",
        "message" => "Pembayaran sudah dikonfirmasi selesai"
    ]);
    $conn->close();
    exit();
}

$stmtUpdate = $conn->prepare(
    "UPDATE pesanan
     SET status_pembayaran = 'selesai'
     WHERE id = ? AND status_pembayaran = 'lunas'"
);
$stmtUpdate->bind_param("i", $id_pesanan);

if ($stmtUpdate->execute() && $stmtUpdate->affected_rows > 0) {
    echo json_encode([
        "result" => "success",
        "message" => "Pembayaran berhasil dikonfirmasi selesai"
    ]);
} else {
    echo json_encode([
        "result" => "error",
        "message" => "Gagal mengonfirmasi pembayaran"
    ]);
}

$stmtUpdate->close();
$conn->close();
?>