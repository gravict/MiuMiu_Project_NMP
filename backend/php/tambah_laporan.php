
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

$id_pesanan = $_POST['id_pesanan'] ?? 0;
$deskripsi = $_POST['deskripsi'] ?? '';
$foto_progres = $_POST['foto_progres'] ?? '';

if (
    $id_pesanan <= 0 ||
    $deskripsi == '' ||
    $foto_progres == ''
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

$hasil_foto = decodeFoto($foto_progres);

if ($hasil_foto === false) {
    echo json_encode([
        "result" => "error",
        "message" => "Format foto harus JPG, JPEG, atau PNG dan Base64 harus valid"
    ]);
    exit;
}

$tanggal_laporan = date("Y-m-d");

$stmt = $conn->prepare(
    "INSERT INTO laporan_harian
    (id_pesanan, foto_progres_url, deskripsi, tanggal_laporan)
    VALUES (?, '', ?, ?)"
);

$stmt->bind_param(
    "iss",
    $id_pesanan,
    $deskripsi,
    $tanggal_laporan
);

if (!$stmt->execute()) {
    echo json_encode([
        "result" => "error",
        "message" => "Gagal menyimpan data laporan"
    ]);
    exit;
}

$id_laporan = $conn->insert_id;

$folder = "images/laporan/";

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

$nama_foto = $id_laporan . "_progres." . $hasil_foto['extension'];

$simpan_foto = file_put_contents(
    $folder . $nama_foto,
    $hasil_foto['data']
);

if ($simpan_foto === false) {
    echo json_encode([
        "result" => "error",
        "message" => "Gagal menyimpan file foto ke server"
    ]);
    exit;
}

$stmt_update = $conn->prepare(
    "UPDATE laporan_harian
    SET foto_progres_url = ?
    WHERE id = ?"
);

$stmt_update->bind_param(
    "si",
    $nama_foto,
    $id_laporan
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
    "message" => "Laporan berhasil ditambahkan",
    "id_laporan" => $id_laporan,
    "foto_progres" => $nama_foto
]);

$stmt->close();
$stmt_update->close();
$conn->close();
?>
