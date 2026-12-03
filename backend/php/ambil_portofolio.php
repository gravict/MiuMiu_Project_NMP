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

$stmt = $conn->prepare("SELECT * FROM portofolio WHERE id_profil_tukang=? ORDER BY dibuat_pada DESC");
$stmt->bind_param("i", $id_profil_tukang);
$stmt->execute();

$result = $stmt->get_result();
$data = [];

while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

if (count($data) > 0) {
    echo json_encode(["result" => "success", "data" => $data]);
} else {
    echo json_encode(["result" => "success", "data" => []]);
}

$stmt->close();
$conn->close();
?>