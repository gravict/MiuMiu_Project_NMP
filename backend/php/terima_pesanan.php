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
$id_tukang = $id_tukang ?? 0;

if ($id_pesanan <= 0 || $id_tukang <= 0) {
    echo json_encode([
        "result" => "error",
        "message" => "Data pesanan tidak valid"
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

if ($ada_pesanan == 1) {
    echo json_encode([
        "result" => "error",
        "message" => "Tukang sudah memiliki pesanan aktif"
    ]);
    $stmt->close();
    $conn->close();
    exit;
}


$stmt = $conn->prepare(
    "UPDATE pesanan
     SET status_pesanan = 'in_progress'
     WHERE id = ?
     AND id_tukang = ?
     AND status_pesanan = 'pending'"
);

$stmt->bind_param("ii", $id_pesanan, $id_tukang);
$stmt->execute();

if ($stmt->affected_rows <= 0) {
    echo json_encode([
        "result" => "error",
        "message" => "Pesanan tidak ditemukan atau sudah diproses"
    ]);
    $stmt->close();
    $conn->close();
    exit;
}

$stmt->close();

$stmt = $conn->prepare(
    "UPDATE pesanan
     SET status_pesanan = 'rejected'
     WHERE id_tukang = ?
     AND status_pesanan = 'pending'"
);

$stmt->bind_param("i", $id_tukang);
$stmt->execute();
$stmt->close();

$stmt = $conn->prepare(
    "UPDATE profil_tukang
     SET status_tersedia = 0
     WHERE id_pengguna = ?"
);

$stmt->bind_param("i", $id_tukang);
$stmt->execute();
$stmt->close();

echo json_encode([
    "result" => "success",
    "message" => "Pesanan diterima. Pesanan pending lainnya ditolak dan tukang menjadi tidak tersedia."
]);

$conn->close();
?>