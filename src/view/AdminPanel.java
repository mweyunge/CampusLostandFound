package view;

import data.LostFoundData;
import model.Admin;
import model.CampusMap;
import model.Category;
import model.FoundItem;
import model.Item;
import model.ItemStatus;
import model.Location;
import model.LostItem;

import javax.swing.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Halaman admin: semua laporan + tombol
 * "Tandai Sudah Kembali" dan "Hapus".
 * Mewarisi SearchPanel sehingga fitur filter & tabel tidak perlu ditulis ulang.
 */
public class AdminPanel extends SearchPanel {
    public AdminPanel(LostFoundData data, Admin admin) {
        super(data, admin, "Kelola Semua Laporan",
              "-----------------------------------------");

        // ---------- Tombol aksi admin ----------
        JButton btnReturned = Theme.button("Tandai Sudah Kembali", Theme.GREEN);
        JButton btnDelete = Theme.button("Hapus Laporan", Theme.RED);
        JButton btnEdit = Theme.button("Edit Laporan", Theme.NAVY_LIGHT);
        JButton btnFound = Theme.button("Tandai Sudah Ditemukan", Theme.BLUE);
        btnFound.addActionListener(e -> markFound());
        btnReturned.addActionListener(e -> markReturned());
        btnDelete.addActionListener(e -> deleteItem());
        btnEdit.addActionListener(e -> editItem());
        actionBar.add(btnDelete);
        actionBar.add(btnEdit);
        actionBar.add(btnFound);
        actionBar.add(btnReturned);
    }

    private void markReturned() {
        Item item = itemTable.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu laporan di tabel.", "Belum memilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!item.isOpen()) {
            JOptionPane.showMessageDialog(this, "Barang ini sudah berstatus Sudah Kembali.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        // ---------- Dialog serah terima ----------
        HandoverForm form = new HandoverForm(item);
        while (true) {
            int ok = JOptionPane.showConfirmDialog(this, form, "Serah Terima " + item.getCode(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) return;            // batal

            String error = form.validateInput();
            if (error == null) break;                            // input valid
            JOptionPane.showMessageDialog(this, error, "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
        }

        data.markAsReturned(item, form.getReceiverNim(), form.getDate());
        refresh();
        JOptionPane.showMessageDialog(this, item.getCode() + " sudah diserahkan kepada NIM "
                + form.getReceiverNim() + ".\nStatus diubah menjadi Sudah Kembali.");
    }

    /** Barang hilang sudah ketemu: admin memilih pos tempat pemilik bisa mengambilnya. */
    private void markFound() {
        Item item = itemTable.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu laporan di tabel.", "Belum memilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!(item instanceof LostItem)) {
            JOptionPane.showMessageDialog(this, "Tombol ini hanya untuk laporan barang hilang.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (item.getStatus() != ItemStatus.OPEN) {
            JOptionPane.showMessageDialog(this, "Barang ini statusnya sudah " + item.getStatus() + ".", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // pilihan pos, default pos terdekat dari lokasi hilang
        JComboBox<String> cbPos = new JComboBox<>(FoundItem.ADMIN_POSTS);
        cbPos.setSelectedItem(new CampusMap().cariPosTerdekat(item.getLocation().getBuilding()));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(new JLabel("Barang: " + item.getCode() + " - " + item.getName()));
        form.add(new JLabel("Pelapor (NIM): " + item.getReporterUsername()));
        form.add(Box.createVerticalStrut(10));
        form.add(new JLabel("Barang bisa diambil di:"));
        form.add(cbPos);

        int ok = JOptionPane.showConfirmDialog(this, form, "Tandai Sudah Ditemukan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String pos = (String) cbPos.getSelectedItem();
        data.markAsFound((LostItem) item, pos);
        refresh();
        JOptionPane.showMessageDialog(this, item.getCode() + " ditandai Sudah Ditemukan.\n"
                + "Pelapor bisa melihat info pengambilan di " + pos + " pada menu Laporan Saya.");
    }

    private void editItem() {
        Item item = itemTable.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu laporan di tabel.", "Belum memilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        EditForm form = new EditForm(item);
        while (true) {
            int ok = JOptionPane.showConfirmDialog(this, form, "Edit Laporan " + item.getCode(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) return;            // batal

            String error = form.validateInput();
            if (error == null) break;
            JOptionPane.showMessageDialog(this, error, "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
        }

        form.simpanKe(item);
        data.updateItem(item);
        refresh();
        JOptionPane.showMessageDialog(this, "Laporan " + item.getCode() + " berhasil diperbarui.");
    }

    private void deleteItem() {
        Item item = itemTable.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu laporan di tabel.", "Belum memilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus laporan " + item.getCode() + " (" + item.getName() + ")?\nData yang dihapus tidak bisa dikembalikan.",
                "Hapus laporan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            data.deleteItem(item);
            refresh();
        }
    }

    /**
     * Form edit laporan. Admin bisa membetulkan nama, kategori, ciri-ciri,
     * lokasi (boleh pilih di peta), tanggal, dan pos pengambilan (khusus barang temuan).
     */
    static class EditForm extends JPanel {
        private final JTextField txtNama = new JTextField(24);
        private final JComboBox<Category> cbKategori = new JComboBox<>(Category.values());
        private final JTextArea txtCiri = new JTextArea(3, 24);
        private final JComboBox<String> cbGedung = new JComboBox<>(Location.CAMPUS_BUILDINGS);
        private final JTextField txtRuang = new JTextField(24);
        private final JTextField txtDetail = new JTextField(24);
        private final JSpinner spTanggal = new JSpinner(new SpinnerDateModel());
        private final JComboBox<String> cbPos = new JComboBox<>(FoundItem.ADMIN_POSTS);
        private final boolean barangTemuan;
        private final boolean punyaPos;     // barang temuan, atau barang hilang yang sudah ditemukan

        EditForm(Item item) {
            barangTemuan = item instanceof FoundItem;
            punyaPos = barangTemuan || item.getStatus() == ItemStatus.FOUND;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

            // isi form dengan data lama
            txtNama.setText(item.getName());
            cbKategori.setSelectedItem(item.getCategory());
            txtCiri.setText(item.getDescription());
            txtCiri.setLineWrap(true);
            txtCiri.setWrapStyleWord(true);
            cbGedung.setEditable(true);
            cbGedung.setSelectedItem(item.getLocation().getBuilding());
            txtRuang.setText(item.getLocation().getRoom());
            txtDetail.setText(item.getLocation().getDetail());
            spTanggal.setEditor(new JSpinner.DateEditor(spTanggal, "dd-MM-yyyy"));
            spTanggal.setValue(Date.from(item.getDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
            if (punyaPos) cbPos.setSelectedItem(item.getPickupLocation());

            // tombol pilih lokasi dari peta
            JButton btnPeta = Theme.button("Pilih di Peta", Theme.NAVY_LIGHT);
            btnPeta.addActionListener(e -> {
                String lokasi = MapPickerDialog.pilihLokasi(this, String.valueOf(cbGedung.getSelectedItem()));
                if (lokasi != null) {
                    cbGedung.setSelectedItem(lokasi);
                    // barang temuan: sarankan pos terdekat dari lokasi baru
                    if (barangTemuan) cbPos.setSelectedItem(new CampusMap().cariPosTerdekat(lokasi));
                }
            });
            JPanel barisGedung = new JPanel(new java.awt.BorderLayout(6, 0));
            barisGedung.add(cbGedung, java.awt.BorderLayout.CENTER);
            barisGedung.add(btnPeta, java.awt.BorderLayout.EAST);

            add(left(new JLabel("Nama barang:")));
            add(left(txtNama));
            add(left(new JLabel("Kategori:")));
            add(left(cbKategori));
            add(left(new JLabel("Ciri-ciri:")));
            add(left(new JScrollPane(txtCiri)));
            add(Box.createVerticalStrut(6));
            add(left(new JLabel(barangTemuan ? "Gedung tempat ditemukan:" : "Gedung tempat hilang:")));
            add(left(barisGedung));
            add(left(new JLabel("Ruang / area:")));
            add(left(txtRuang));
            add(left(new JLabel("Detail lokasi:")));
            add(left(txtDetail));
            add(left(new JLabel(barangTemuan ? "Tanggal ditemukan:" : "Tanggal hilang:")));
            add(left(spTanggal));
            if (punyaPos) {
                add(left(new JLabel("Lokasi pengambilan:")));
                add(left(cbPos));
            }
        }

        private JComponent left(JComponent c) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            return c;
        }

        private String getGedung() {
            Object g = cbGedung.getEditor().getItem();
            return g == null ? "" : g.toString().trim();
        }

        private LocalDate getTanggal() {
            return ((Date) spTanggal.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }

        /** Mengembalikan pesan error, atau null jika input valid. */
        String validateInput() {
            if (txtNama.getText().trim().isEmpty()) return "Nama barang wajib diisi.";
            if (getGedung().isEmpty()) return "Gedung wajib diisi.";
            if (getTanggal().isAfter(LocalDate.now())) return "Tanggal tidak boleh melebihi hari ini.";
            return null;
        }

        /** Menyalin isi form ke objek barang. */
        void simpanKe(Item item) {
            item.setName(txtNama.getText().trim());
            item.setCategory((Category) cbKategori.getSelectedItem());
            item.setDescription(txtCiri.getText().trim().replace("\n", " "));
            item.setLocation(new Location(getGedung(), txtRuang.getText().trim(), txtDetail.getText().trim()));
            item.setDate(getTanggal());
            if (barangTemuan) ((FoundItem) item).setStoredAt((String) cbPos.getSelectedItem());
            else if (punyaPos) ((LostItem) item).setPickupPost((String) cbPos.getSelectedItem());
        }
    }

    /**
     * Form serah terima: admin mencocokkan ciri-ciri, mencatat NIM penerima
     * dan tanggal, lalu mencentang bahwa KTM sudah diperiksa.
     */
    static class HandoverForm extends JPanel {
        private final JTextField txtNim = new JTextField(18);
        private final JSpinner spDate = new JSpinner(new SpinnerDateModel());
        private final JCheckBox chkVerified =
                new JCheckBox("KTM sudah diperiksa dan ciri-ciri barang sudah cocok");

        HandoverForm(Item item) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

            JTextArea ciri = new JTextArea(item.getDescription() == null || item.getDescription().isBlank()
                    ? "-" : item.getDescription(), 3, 30);
            ciri.setEditable(false);
            ciri.setLineWrap(true);
            ciri.setWrapStyleWord(true);
            ciri.setFont(Theme.NORMAL);
            ciri.setBackground(new java.awt.Color(0xFEF9C3));

            // barang hilang: penerimanya biasanya pelapor sendiri
            if (item instanceof LostItem) txtNim.setText(item.getReporterUsername());
            spDate.setEditor(new JSpinner.DateEditor(spDate, "dd-MM-yyyy"));

            add(left(Theme.label("Barang: " + item.getCode() + " - " + item.getName())));
            add(Box.createVerticalStrut(10));
            add(left(new JLabel("Ciri-ciri tercatat (cocokkan dengan jawaban pengambil):")));
            add(left(new JScrollPane(ciri)));
            add(Box.createVerticalStrut(10));
            add(left(new JLabel("NIM penerima:")));
            add(left(txtNim));
            add(Box.createVerticalStrut(6));
            add(left(new JLabel("Tanggal serah terima:")));
            add(left(spDate));
            add(Box.createVerticalStrut(10));
            add(left(chkVerified));
        }

        private JComponent left(JComponent c) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            return c;
        }

        /** Mengembalikan pesan error, atau null jika input valid. */
        String validateInput() {
            if (getReceiverNim().isEmpty()) return "NIM penerima wajib diisi.";
            if (getDate().isAfter(LocalDate.now())) return "Tanggal tidak boleh melebihi hari ini.";
            if (!chkVerified.isSelected()) return "Centang dulu bahwa KTM dan ciri-ciri barang sudah dicek.";
            return null;
        }

        String getReceiverNim() {
            return txtNim.getText().trim().toUpperCase();
        }

        LocalDate getDate() {
            return ((Date) spDate.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
    }
}
