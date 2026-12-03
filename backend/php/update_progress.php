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

$id_pesanan = $id_pesanan ?? 0;
$persentase_progres = $persentase_progres ?? -1;

if ($id_pesanan <= 0 || $persentase_progres < 0 || $persentase_progres > 100) {
    echo json_encode([
        "result" => "error",
        "message" => "Data progres tidak valid"
    ]);
    $conn->close();
    exit;
}

if ($persentase_progres == 100) {
    $stmt = $conn->prepare(
        "UPDATE pesanan
         SET persentase_progres = ?,
             status_pesanan = 'waiting_approval'
         WHERE id = ?
         AND status_pesanan = 'in_progress'"
    );
} else {
    $stmt = $conn->prepare(
        "UPDATE pesanan
         SET persentase_progres = ?
         WHERE id = ?
         AND status_pesanan = 'in_progress'"
    );
}

$stmt->bind_param("ii", $persentase_progres, $id_pesanan);
$stmt->execute();

if ($stmt->affected_rows > 0) {
    echo json_encode([
        "result" => "success",
        "message" => $persentase_progres == 100
            ? "Progres selesai. Menunggu persetujuan pelanggan."
            : "Progres berhasil diperbarui",
        "persentase_progres" => $persentase_progres,
        "status_pesanan" => $persentase_progres == 100
            ? "waiting_approval"
            : "in_progress"
    ]);
} else {
    echo json_encode([
        "result" => "error",
        "message" => "Pesanan tidak ditemukan, sudah diproses, atau progres tidak berubah"
    ]);
}

$stmt->close();
$conn->close();
?>
