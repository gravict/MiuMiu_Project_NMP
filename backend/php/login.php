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

$sql = "SELECT * FROM pengguna WHERE email = ? AND password = ?";
$stmt = $conn->prepare($sql);
$stmt->bind_param("ss", $email, $password);
$stmt->execute();

$result = $stmt->get_result();

if ($result->num_rows > 0) {
	$row = $result->fetch_assoc();

	$data = [
		"result" => "success",
		"id" => $row['id'],
		"nama" => $row['nama'],
		"email" => $row['email'],
		"no_hp" => $row['no_hp'],
		"alamat_url" => $row['alamat_url'],
		"lng" => $row['lng'],
		"lat" => $row['lat'],
		"peran" => $row['peran']
	];

	if ($row['peran'] == "tukang") {
		$sql2 = "SELECT pt.*, k.nama_kategori AS nama_kategori
             FROM profil_tukang pt
             INNER JOIN kategori k ON k.id = pt.kategori_id
             WHERE pt.id_pengguna = ?";

		$stmt2 = $conn->prepare($sql2);
		$stmt2->bind_param("i", $row['id']);
		$stmt2->execute();

		$result2 = $stmt2->get_result();

		if ($result2->num_rows > 0) {
			$row2 = $result2->fetch_assoc();

			$data["profil_tukang"] = [
				"id_tukang" => $row2['id'],
				"bio" => $row2['bio'],
				"lama_pengalaman" => $row2['lama_pengalaman'],
				"tarif_dasar" => $row2['tarif_dasar'],
				"status_tersedia" => $row2['status_tersedia'],
				"rata_rata_rating" => $row2['rata_rata_rating'],
				"kategori_id" => $row2['kategori_id'],
				"nama_kategori" => $row2['nama_kategori']
			];
		} else {
			echo json_encode([
				"result" => "error",
				"message" => "Profil tukang tidak ditemukan"
			]);

			$stmt2->close();
			$stmt->close();
			$conn->close();
			exit;
		}

		$stmt2->close();
	}

	echo json_encode($data);

} else {
	echo json_encode([
		"result" => "failed"
	]);
}

$stmt->close();
$conn->close();
?>