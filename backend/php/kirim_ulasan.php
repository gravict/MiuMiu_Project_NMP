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
$id_pelanggan = $id_pelanggan ?? 0;
$id_tukang = $id_tukang ?? 0;
$rating = $rating ?? 0;
$komentar = $komentar ?? "";

if ($rating < 1 || $rating > 5) {
    echo json_encode(["result" => "error", "message" => "Rating harus antara 1 sampai 5"]);
    $conn->close();
    exit;
}

if (trim($komentar) == "") {
    echo json_encode(["result" => "error", "message" => "Komentar tidak boleh kosong"]);
    $conn->close();
    exit;
}

$stmt = $conn->prepare("SELECT id FROM pesanan
                        WHERE id=? AND id_pelanggan=? 
                        AND id_tukang=? AND status_pesanan='done'");

$stmt->bind_param("iii", $id_pesanan, $id_pelanggan, $id_tukang);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows == 0) {
    echo json_encode(["result" => "error", "message" => "Pesanan tidak valid atau belum selesai"]);
    $stmt->close();
    $conn->close();
    exit;
}
$stmt->close();

$stmt = $conn->prepare("SELECT id FROM ulasan WHERE id_pesanan=?");
$stmt->bind_param("i", $id_pesanan);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows > 0) {
    echo json_encode(["result" => "error", "message" => "Ulasan sudah pernah dikirim"]);
    $stmt->close();
    $conn->close();
    exit;
}
$stmt->close();

$stmt = $conn->prepare("INSERT INTO ulasan
                        (id_pesanan, id_pelanggan, id_tukang, rating, komentar)
                        VALUES (?, ?, ?, ?, ?)");

$stmt->bind_param("iiiis", $id_pesanan, $id_pelanggan, $id_tukang, $rating, $komentar);

if ($stmt->execute()) {
    $stmt->close();

    $stmt = $conn->prepare("UPDATE profil_tukang
                            SET rata_rata_rating = (
                                SELECT AVG(rating)
                                FROM ulasan
                                WHERE id_tukang = ?
                            )
                            WHERE id_pengguna = ?");

    $stmt->bind_param("ii", $id_tukang, $id_tukang);

    if ($stmt->execute()) {
        echo json_encode([
            "result" => "success",
            "message" => "Ulasan berhasil dikirim dan rating berhasil diperbarui"
        ]);
    } else {
        echo json_encode([
            "result" => "error",
            "message" => "Ulasan tersimpan, tetapi rating gagal diperbarui"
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