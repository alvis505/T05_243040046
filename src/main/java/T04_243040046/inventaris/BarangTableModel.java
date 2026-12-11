package T04_243040046.inventaris;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class BarangTableModel extends AbstractTableModel {
    private final String[] kolom = {"Kode", "Nama", "Kategori",
        "Jumlah", "Harga", "Nilai Persediaan"};
    private List<Barang> data = new ArrayList<>();

    public void setData(List<Barang> sumber) {
        data = new ArrayList<>(sumber);
        fireTableDataChanged();
    }

    public Barang getBarang(int barisModel) {
        return data.get(barisModel);
    }

    @Override
    public int getRowCount() { return data.size(); }

    @Override
    public int getColumnCount() { return kolom.length; }

    @Override
    public String getColumnName(int k) { return kolom[k]; }

    @Override
    public Class<?> getColumnClass(int k) {
        switch (k) {
            case 0: case 1: case 2: return String.class;
            case 3: return Integer.class;
            case 4: case 5: return Double.class;
            default: throw new IndexOutOfBoundsException("Kolom: " + k);
        }
    }

    @Override
    public Object getValueAt(int baris, int k) {
        Barang b = data.get(baris);
        switch (k) {
            case 0: return b.getKode();
            case 1: return b.getNama();
            case 2: return b.getKategori();
            case 3: return b.getJumlah();
            case 4: return b.getHarga();
            case 5: return b.getNilaiPersediaan();
            default: throw new IndexOutOfBoundsException("Kolom: " + k);
        }
    }

    @Override
    public boolean isCellEditable(int baris, int k) {
        return false;
    }
}
