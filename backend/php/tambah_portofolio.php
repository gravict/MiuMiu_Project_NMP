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
        "message" => "Koneksi database gagal"
    ]);
    exit;
}

$id_profil_tukang = $_POST['id_profil_tukang'] ?? 0;
$judul = $_POST['judul'] ?? '';
$deskripsi = $_POST['deskripsi'] ?? '';
$durasi_hari = $_POST['durasi_hari'] ?? 1;
$estimasi_biaya = $_POST['estimasi_biaya'] ?? 0;
$foto_sebelum = $_POST['foto_sebelum'] ?? '';
$foto_sesudah = $_POST['foto_sesudah'] ?? '';

if (
    $id_profil_tukang <= 0 ||
    $judul == '' ||
    $durasi_hari <= 0 ||
    $estimasi_biaya <= 0 ||
    $foto_sebelum == '' ||
    $foto_sesudah == ''
) {
    echo json_encode([
        "result" => "error",
        "message" => "Data belum lengkap"
    ]);
    exit;
}

function decodeFoto($base64) {
    if (strpos($base64, ',') !== false) {
        $base64 = substr($base64, strpos($base64, ',') + 1);
    }

    $base64 = preg_replace('/\s+/', '', $base64);

    $data = base64_decode($base64, true);

    if ($data === false) {
        return false;
    }

    $info = getimagesizefromstring($data);

    if ($info === false) {
        return false;
    }

    $mime = $info['mime'];

    if ($mime == 'image/jpeg') {
        $extension = 'jpg';
    } elseif ($mime == 'image/png') {
        $extension = 'png';
    } else {
        return false;
    }

    return [
        "data" => $data,
        "extension" => $extension
    ];
}

$hasil_sebelum = decodeFoto($foto_sebelum);
$hasil_sesudah = decodeFoto($foto_sesudah);

if ($hasil_sebelum === false || $hasil_sesudah === false) {
    echo json_encode([
        "result" => "error",
        "message" => "Format foto harus JPG, JPEG, atau PNG dan Base64 harus valid"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "INSERT INTO portofolio
    (id_profil_tukang, judul, deskripsi, foto_sebelum_url,
    foto_sesudah_url, durasi_hari, estimasi_biaya)
    VALUES (?, ?, ?, '', '', ?, ?)"
);

$stmt->bind_param(
    "issid",
    $id_profil_tukang,
    $judul,
    $deskripsi,
    $durasi_hari,
    $estimasi_biaya
);

if (!$stmt->execute()) {
    echo json_encode([
        "result" => "error",
        "message" => "Gagal menyimpan data portofolio"
    ]);
    exit;
}

$id_portofolio = $conn->insert_id;

$folder = "images/portofolio/";

if (!is_dir($folder)) {
    mkdir($folder, 0777, true);
}

if (!is_dir($folder) || !is_writable($folder)) {
    echo json_encode([
        "result" => "error",
        "message" => "Folder foto tidak tersedia atau tidak bisa ditulisi"
    ]);
    exit;
}

$nama_sebelum = $id_portofolio . "_sebelum." . $hasil_sebelum['extension'];
$nama_sesudah = $id_portofolio . "_sesudah." . $hasil_sesudah['extension'];

$simpan_sebelum = file_put_contents(
    $folder . $nama_sebelum,
    $hasil_sebelum['data']
);

$simpan_sesudah = file_put_contents(
    $folder . $nama_sesudah,
    $hasil_sesudah['data']
);

if ($simpan_sebelum === false || $simpan_sesudah === false) {
    echo json_encode([
        "result" => "error",
        "message" => "Gagal menyimpan file foto ke server"
    ]);
    exit;
}

$stmt_update = $conn->prepare(
    "UPDATE portofolio
    SET foto_sebelum_url = ?, foto_sesudah_url = ?
    WHERE id = ?"
);

$stmt_update->bind_param(
    "ssi",
    $nama_sebelum,
    $nama_sesudah,
    $id_portofolio
);

if (!$stmt_update->execute()) {
    echo json_encode([
        "result" => "error",
        "message" => "Foto tersimpan tetapi gagal update database"
    ]);
    exit;
}

echo json_encode([
    "result" => "success",
    "message" => "Portofolio berhasil ditambahkan",
    "id_portofolio" => $id_portofolio,
    "foto_sebelum" => $nama_sebelum,
    "foto_sesudah" => $nama_sesudah
]);

$stmt->close();
$stmt_update->close();
$conn->close();
?>
