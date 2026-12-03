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
$status_tersedia = null;

$stmt = $conn->prepare("
    SELECT status_tersedia
    FROM profil_tukang
    WHERE id_pengguna = ?
");

$stmt->bind_param("i", $id_tukang);

if (!$stmt->execute()) {
    echo json_encode([
        "result" => "error",
        "message" => $stmt->error
    ]);
} else {
    $result = $stmt->get_result();

    if ($row = $result->fetch_assoc()) {
        $status_tersedia = (int)$row['status_tersedia'];

        echo json_encode([
            "result" => "success",
            "status" => $status_tersedia
        ]);
    } else {
        echo json_encode([
            "result" => "error",
            "message" => "Data tukang tidak ditemukan"
        ]);
    }
}

$stmt->close();
$conn->close();
?>