package T04_243040046.inventaris;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BarangDao {
    private static final int ERR_DUPLIKAT = 1062;
    private static final int ERR_CHECK = 3819;

    private static final String SQL_SEMUA =
            "SELECT kode, nama, kategori, jumlah, harga "
            + "FROM barang ORDER BY kode";
    private static final String SQL_CARI =
            "SELECT kode, nama, kategori, jumlah, harga FROM barang "
            + "WHERE kode LIKE ? OR nama LIKE ? ORDER BY kode";
    private static final String SQL_TAMBAH =
            "INSERT INTO barang (kode, nama, kategori, jumlah, harga) "
            + "VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_UBAH =
            "UPDATE barang SET kode = ?, nama = ?, kategori = ?, "
            + "jumlah = ?, harga = ? WHERE kode = ?";
    private static final String SQL_HAPUS =
            "DELETE FROM barang WHERE kode = ?";

    public List<Barang> semua() {
        try (Connection c = Db.buka();
             PreparedStatement ps = c.prepareStatement(SQL_SEMUA);
             ResultSet rs = ps.executeQuery()) {
            return petakan(rs);
        } catch (SQLException e) {
            throw gagal("memuat data", e);
        }
    }

    public List<Barang> cari(String kataKunci) {
        String pola = "%" + escapeLike(kataKunci) + "%";
        try (Connection c = Db.buka();
             PreparedStatement ps = c.prepareStatement(SQL_CARI)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                return petakan(rs);
            }
        } catch (SQLException e) {
            throw gagal("mencari data", e);
        }
    }

    public void tambah(Barang b) {
        try (Connection c = Db.buka();
             PreparedStatement ps = c.prepareStatement(SQL_TAMBAH)) {
            ps.setString(1, b.getKode());
            ps.setString(2, b.getNama());
            ps.setString(3, b.getKategori());
            ps.setInt(4, b.getJumlah());
            ps.setBigDecimal(5, BigDecimal.valueOf(b.getHarga()));
            int n = ps.executeUpdate();
            if (n != 1) {
                throw new PersistensiException(
                        "Data tidak tersimpan (baris terdampak: " + n + ").");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERR_DUPLIKAT) {
                throw new IllegalArgumentException(
                        "Kode sudah dipakai: " + b.getKode());
            }
            if (e.getErrorCode() == ERR_CHECK) {
                throw new IllegalArgumentException(
                        "Data melanggar batasan basis data.");
            }
            throw gagal("menyimpan data", e);
        }
    }

    public void ubah(String kodeLama, Barang b) {
        try (Connection c = Db.buka();
             PreparedStatement ps = c.prepareStatement(SQL_UBAH)) {
            ps.setString(1, b.getKode());
            ps.setString(2, b.getNama());
            ps.setString(3, b.getKategori());
            ps.setInt(4, b.getJumlah());
            ps.setBigDecimal(5, BigDecimal.valueOf(b.getHarga()));
            ps.setString(6, kodeLama);
            int n = ps.executeUpdate();
            if (n == 0) {
                throw new IllegalArgumentException(
                        "Barang dengan kode " + kodeLama
                        + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERR_DUPLIKAT) {
                throw new IllegalArgumentException(
                        "Kode sudah dipakai: " + b.getKode());
            }
            if (e.getErrorCode() == ERR_CHECK) {
                throw new IllegalArgumentException(
                        "Data melanggar batasan basis data.");
            }
            throw gagal("mengubah data", e);
        }
    }

    public void hapus(String kode) {
        try (Connection c = Db.buka();
             PreparedStatement ps = c.prepareStatement(SQL_HAPUS)) {
            ps.setString(1, kode);
            int n = ps.executeUpdate();
            if (n == 0) {
                throw new IllegalArgumentException(
                        "Barang dengan kode " + kode + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw gagal("menghapus data", e);
        }
    }

    private static List<Barang> petakan(ResultSet rs) throws SQLException {
        List<Barang> hasil = new ArrayList<>();
        while (rs.next()) {
            hasil.add(new Barang(
                    rs.getString("kode"),
                    rs.getString("nama"),
                    rs.getString("kategori"),
                    rs.getInt("jumlah"),
                    rs.getBigDecimal("harga").doubleValue()));
        }
        return hasil;
    }

    // % dan _ dianggap huruf biasa, bukan wildcard buatan pengguna
    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private static PersistensiException gagal(String aksi, SQLException e) {
        return new PersistensiException(
                "Gagal " + aksi + ". Periksa koneksi database, konfigurasi, "
                + "dan izin akun. (SQLState: " + e.getSQLState()
                + ", kode: " + e.getErrorCode() + ")", e);
    }
}