package T04_243040046.inventaris;

import java.util.List;

public class InventarisService {
    private final BarangDao dao = new BarangDao();

    public List<Barang> semua() {
        return dao.semua();
    }

    public List<Barang> cari(String kataKunci) {
        String k = kataKunci == null ? "" : kataKunci.trim();
        if (k.isEmpty()) {
            return dao.semua();
        }
        return dao.cari(k);
    }

    public void tambah(Barang barang) {
        dao.tambah(barang);
    }

    public void ubah(String kodeLama, Barang baru) {
        dao.ubah(kodeLama.trim(), baru);
    }

    public void hapus(String kode) {
        dao.hapus(kode.trim());
    }
}