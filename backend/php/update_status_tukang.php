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

$id_tukang = $id_tukang ?? 0;
$status_tersedia = $status_tersedia ?? -1;

if ($id_tukang <= 0 || !in_array((int)$status_tersedia, [0, 1])) {
    echo json_encode([
        "result" => "error",
        "message" => "Data tidak valid"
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
$status_tersedia = (int)$status_tersedia;

if ($ada_pesanan == 1 && $status_tersedia == 1) {
    echo json_encode([
        "result" => "error",
        "message" => "Tukang masih memiliki pesanan aktif"
    ]);
    $stmt->close();
    $conn->close();
    exit;
}

$stmt = $conn->prepare("UPDATE profil_tukang
                        SET status_tersedia = ?
                        WHERE id_pengguna = ?");

$stmt->bind_param("ii", $status_tersedia, $id_tukang);

if (!$stmt->execute()) {
    echo json_encode([
        "result" => "error",
        "message" => $stmt->error
    ]);
} else {
    echo json_encode([
        "result" => "success",
        "status_tersedia" => $status_tersedia,
        "message" => "Status ketersediaan berhasil diperbarui"
    ]);
}

$stmt->close();
$conn->close();
?>