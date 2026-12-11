package T04_243040046.inventaris;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

public class MainFrame extends JFrame {
    private static final String[] KATEGORI =
            {"Alat Tulis", "Elektronik", "Perabot"};

    private final InventarisService service = new InventarisService();
    private final BarangTableModel model = new BarangTableModel();
    private final JTable tabel = new JTable(model);

    private final JTextField txtKode = new JTextField(12);
    private final JTextField txtNama = new JTextField(12);
    private final JComboBox<String> cmbKategori = new JComboBox<>(KATEGORI);
    private final JTextField txtJumlah = new JTextField(12);
    private final JTextField txtHarga = new JTextField(12);

    private final JTextField txtCari = new JTextField(20);
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnSemua = new JButton("Tampilkan Semua");

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");
    private final JLabel status = new JLabel("Siap.");

    public MainFrame() {
        super("Inventaris Barang");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        susunTampilan();
        pasangAksi();
        muatSemua();
        pack();
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Barang"));
        String[] label = {"Kode", "Nama", "Kategori", "Jumlah", "Harga"};
        JComponent[] isi = {txtKode, txtNama, cmbKategori, txtJumlah, txtHarga};
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < label.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            g.fill = GridBagConstraints.NONE;
            g.weightx = 0;
            form.add(new JLabel(label[i]), g);
            g.gridx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1;
            form.add(isi[i], g);
        }

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.add(form, BorderLayout.NORTH);
        kiri.add(tombol, BorderLayout.CENTER);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        panelCari.setBorder(
                BorderFactory.createTitledBorder("Pencarian (kode / nama)"));
        panelCari.add(new JLabel("Kata kunci"));
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        tabel.setPreferredScrollableViewportSize(new Dimension(620, 260));

        NumberFormat nf = NumberFormat.getNumberInstance(
                Locale.forLanguageTag("id-ID"));
        nf.setMaximumFractionDigits(2);
        DefaultTableCellRenderer uang = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object nilai) {
                setText(nilai == null ? "" : nf.format(nilai));
            }
        };
        uang.setHorizontalAlignment(SwingConstants.RIGHT);
        tabel.getColumnModel().getColumn(4).setCellRenderer(uang);
        tabel.getColumnModel().getColumn(5).setCellRenderer(uang);

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(panelCari, BorderLayout.NORTH);
        add(kiri, BorderLayout.WEST);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    private void pasangAksi() {
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        btnCari.addActionListener(e -> cari());
        txtCari.addActionListener(e -> cari());
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            muatSemua();
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariPilihan();
            }
        });
    }

    /** Memuat seluruh data dari database. Tabel dikosongkan bila gagal. */
    private boolean muatSemua() {
        try {
            model.setData(service.semua());
            return true;
        } catch (IllegalStateException | PersistensiException ex) {
            model.setData(new ArrayList<>());
            galat(ex.getMessage());
            return false;
        }
    }

    private void cari() {
        try {
            model.setData(service.cari(txtCari.getText()));
            status.setText("Ditemukan " + model.getRowCount()
                    + " baris untuk kata kunci: \"" + txtCari.getText().trim()
                    + "\"");
        } catch (IllegalStateException | PersistensiException ex) {
            model.setData(new ArrayList<>());
            galat(ex.getMessage());
        }
    }

    private Barang bacaForm() {
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Jumlah harus bilangan bulat (contoh: 10).");
        }
        double harga;
        try {
            harga = new BigDecimal(txtHarga.getText().trim()).doubleValue();
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Harga harus berupa angka (pakai titik untuk desimal).");
        }
        return new Barang(txtKode.getText(), txtNama.getText(),
                (String) cmbKategori.getSelectedItem(), jumlah, harga);
    }

    private void tambah() {
        try {
            Barang b = bacaForm();
            service.tambah(b);               // gagal -> exception, baris di bawah tidak jalan
            txtCari.setText("");
            muatSemua();
            bersihkanForm();
            status.setText("Barang tersimpan di database: " + b.getKode());
        } catch (IllegalArgumentException | IllegalStateException
                 | PersistensiException ex) {
            galat(ex.getMessage());
        }
    }

    private void ubah() {
        int view = tabel.getSelectedRow();
        if (view < 0) {
            galat("Pilih satu baris terlebih dahulu.");
            return;
        }
        String kodeLama = model.getBarang(
                tabel.convertRowIndexToModel(view)).getKode();
        try {
            Barang baru = bacaForm();
            service.ubah(kodeLama, baru);
            txtCari.setText("");
            muatSemua();
            pilihBarisByKode(baru.getKode());
            status.setText("Barang diperbarui di database: " + baru.getKode());
        } catch (IllegalArgumentException | IllegalStateException
                 | PersistensiException ex) {
            galat(ex.getMessage());
        }
    }

    private void hapus() {
        int view = tabel.getSelectedRow();
        if (view < 0) {
            galat("Pilih satu baris terlebih dahulu.");
            return;
        }
        Barang b = model.getBarang(tabel.convertRowIndexToModel(view));
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus barang " + b.getKode() + " - " + b.getNama() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            status.setText("Penghapusan dibatalkan.");
            return;
        }
        try {
            service.hapus(b.getKode());
            txtCari.setText("");
            muatSemua();
            bersihkanForm();
            status.setText("Barang dihapus dari database: " + b.getKode());
        } catch (IllegalArgumentException | IllegalStateException
                 | PersistensiException ex) {
            galat(ex.getMessage());
        }
    }

    private void isiFormDariPilihan() {
        int view = tabel.getSelectedRow();
        if (view < 0) {
            return;
        }
        Barang b = model.getBarang(tabel.convertRowIndexToModel(view));
        txtKode.setText(b.getKode());
        txtNama.setText(b.getNama());
        cmbKategori.setSelectedItem(b.getKategori());
        txtJumlah.setText(String.valueOf(b.getJumlah()));
        txtHarga.setText(BigDecimal.valueOf(b.getHarga())
                .stripTrailingZeros().toPlainString());
    }

    private void pilihBarisByKode(String kode) {
        for (int m = 0; m < model.getRowCount(); m++) {
            if (model.getBarang(m).getKode().equalsIgnoreCase(kode)) {
                int view = tabel.convertRowIndexToView(m);
                if (view >= 0) {
                    tabel.setRowSelectionInterval(view, view);
                }
                return;
            }
        }
    }

    private void bersihkanForm() {
        txtKode.setText("");
        txtNama.setText("");
        cmbKategori.setSelectedIndex(0);
        txtJumlah.setText("");
        txtHarga.setText("");
        tabel.clearSelection();
        txtKode.requestFocusInWindow();
    }

    private void galat(String pesan) {
        status.setText(pesan);
        JOptionPane.showMessageDialog(this, pesan,
                "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}