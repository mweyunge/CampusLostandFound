package view;

import data.LostFoundData;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Form laporan barang. Satu class dipakai untuk dua jenis laporan:
 * isLost = true  -> Lapor Barang Hilang
 * isLost = false -> Lapor Barang Ditemukan
 */
public class ReportPanel extends JPanel {
    private final LostFoundData data;
    private final Account user;
    private final boolean isLost;

    private final JTextField txtName = new JTextField();
    private final JComboBox<Category> cbCategory = new JComboBox<>(Category.values());
    private final JTextArea txtDesc = new JTextArea(3, 20);
    private final JComboBox<String> cbBuilding = new JComboBox<>(Location.CAMPUS_BUILDINGS);
    private final JTextField txtRoom = new JTextField();
    private final JTextField txtDetail = new JTextField();
    private final JSpinner spDate = new JSpinner(new SpinnerDateModel());
    private final JComboBox<String> cbPost = new JComboBox<>(FoundItem.ADMIN_POSTS);
    private final CampusMap peta = new CampusMap();

    public ReportPanel(LostFoundData data, Account user, boolean isLost) {
        this.data = data;
        this.user = user;
        this.isLost = isLost;

        setLayout(new BorderLayout());
        setOpaque(false);

        String title = isLost ? "Lapor Barang Hilang" : "Lapor Barang Ditemukan";
        String subtitle = isLost
                ? "Isi data barangmu yang hilang agar penemu bisa mengenalinya."
                : "Isi data barang yang kamu temukan, lalu serahkan barangnya ke pos admin.";
        add(Theme.pageHeader(title, subtitle), BorderLayout.NORTH);

        // ---------- Form ----------
        JPanel form = Theme.card(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        cbBuilding.setEditable(true);   // boleh mengetik gedung lain
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setFont(Theme.NORMAL);
        spDate.setEditor(new JSpinner.DateEditor(spDate, "dd-MM-yyyy"));

        int row = 0;
        addRow(form, c, row++, "Nama barang *", txtName);
        addRow(form, c, row++, "Kategori", cbCategory);
        addRow(form, c, row++, "Deskripsi / ciri-ciri", new JScrollPane(txtDesc));
        // kolom gedung + tombol "Pilih di Peta"
        JButton btnPeta = Theme.button("Pilih di Peta", Theme.NAVY_LIGHT);
        btnPeta.addActionListener(e -> pilihDariPeta());
        JPanel barisGedung = new JPanel(new BorderLayout(8, 0));
        barisGedung.setOpaque(false);
        barisGedung.add(cbBuilding, BorderLayout.CENTER);
        barisGedung.add(btnPeta, BorderLayout.EAST);
        cbBuilding.setFont(Theme.NORMAL);
        addRow(form, c, row++, (isLost ? "Gedung tempat hilang *" : "Gedung tempat ditemukan *"), barisGedung);
        addRow(form, c, row++, "Ruang / area", txtRoom);
        addRow(form, c, row++, "Detail lokasi", txtDetail);
        addRow(form, c, row++, (isLost ? "Tanggal hilang" : "Tanggal ditemukan"), spDate);
        if (!isLost) {
            addRow(form, c, row++, "Lokasi pengambilan *", cbPost);
            // setiap gedung berubah, pilih pos pengambilan terdekat
            cbBuilding.addActionListener(e -> pilihPosTerdekat());
        }

        // ---------- Tombol ----------
        JButton btnReset = Theme.button("Kosongkan", Theme.TEXT_MUTED);
        JButton btnSave = Theme.button("Simpan Laporan", isLost ? Theme.BLUE : Theme.GREEN);
        btnReset.addActionListener(e -> resetForm());
        btnSave.addActionListener(e -> save());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnReset);
        buttons.add(btnSave);

        c.gridx = 1; c.gridy = row; c.weightx = 1;
        c.insets = new Insets(14, 6, 0, 6);
        form.add(buttons, c);

        // dorong form ke atas supaya tidak melebar ke bawah
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(form, BorderLayout.NORTH);
        add(holder, BorderLayout.CENTER);

        resetForm();
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0; c.gridy = row; c.weightx = 0;
        JLabel l = Theme.label(label);
        l.setBorder(new EmptyBorder(0, 0, 0, 12));
        form.add(l, c);
        c.gridx = 1; c.weightx = 1;
        field.setFont(Theme.NORMAL);
        form.add(field, c);
    }

    /** Teks keterangan kecil berwarna abu-abu di bawah sebuah kolom. */
    private void addHint(JPanel form, GridBagConstraints c, int row, String text) {
        JLabel hint = new JLabel(text);
        hint.setFont(new Font(Theme.FONT_NAME, Font.ITALIC, 11));
        hint.setForeground(Theme.TEXT_MUTED);
        c.gridx = 1; c.gridy = row; c.weightx = 1;
        Insets old = c.insets;
        c.insets = new Insets(0, 6, 6, 6);
        form.add(hint, c);
        c.insets = old;
    }

    /** Membuka peta, lalu mengisi kolom gedung dengan lokasi yang diklik. */
    private void pilihDariPeta() {
        Object sekarang = cbBuilding.getSelectedItem();
        String lokasi = MapPickerDialog.pilihLokasi(this, sekarang == null ? null : sekarang.toString());
        if (lokasi != null) {
            cbBuilding.setSelectedItem(lokasi);
            pilihPosTerdekat();
        }
    }

    /** Memilih pos pengambilan yang paling dekat dengan gedung yang dipilih. */
    private void pilihPosTerdekat() {
        if (isLost) return;
        Object gedung = cbBuilding.getSelectedItem();
        if (gedung != null) cbPost.setSelectedItem(peta.cariPosTerdekat(gedung.toString()));
    }

private void save() {
    String name = txtName.getText().trim();

    Object buildingObj = cbBuilding.getEditor().getItem();
    String building = buildingObj == null ? "" : buildingObj.toString().trim();

    if (name.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Nama barang wajib diisi.",
                "Data belum lengkap",
                JOptionPane.WARNING_MESSAGE);
        txtName.requestFocus();
        return;
    }

    if (building.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Gedung wajib diisi.",
                "Data belum lengkap",
                JOptionPane.WARNING_MESSAGE);
        cbBuilding.requestFocus();
        return;
    }

    if (!isLost) {
        Object postObj = cbPost.getSelectedItem();
        if (postObj == null || postObj.toString().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Lokasi pengambilan wajib dipilih.",
                    "Data belum lengkap",
                    JOptionPane.WARNING_MESSAGE);
            cbPost.requestFocus();
            return;
        }
    }

    LocalDate date = ((Date) spDate.getValue()).toInstant()
            .atZone(ZoneId.systemDefault()).toLocalDate();

    if (date.isAfter(LocalDate.now())) {
        JOptionPane.showMessageDialog(this,
                "Tanggal tidak boleh melebihi hari ini.",
                "Tanggal salah",
                JOptionPane.WARNING_MESSAGE);
        return;
    }

    Category category = (Category) cbCategory.getSelectedItem();
    Location location = new Location(
            building,
            txtRoom.getText().trim(),
            txtDetail.getText().trim()
    );

    String desc = txtDesc.getText().trim();

    try {
        Item item;

        if (isLost) {
            item = new LostItem(
                    0, name, category, desc, location, date,
                    ItemStatus.OPEN, user.getUsername()
            );
        } else {
            String post = cbPost.getSelectedItem().toString();

            item = new FoundItem(
                    0, name, category, desc, location, date,
                    ItemStatus.OPEN, user.getUsername(), post
            );
        }

        data.addItem(item);

        String msg = "Laporan berhasil disimpan!\nKode barang: "
                + item.getCode();

        if (!isLost) {
            msg += "\n\nTuliskan kode ini pada kertas, tempelkan ke barang,\n"
                    + "lalu serahkan ke: "
                    + ((FoundItem) item).getStoredAt();
        }

        JOptionPane.showMessageDialog(this, msg,
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);

        resetForm();

    } catch (RuntimeException ex) {
        JOptionPane.showMessageDialog(this,
                "Gagal menyimpan laporan. Silakan coba lagi.\n"
                        + ex.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }
}

    private void resetForm() {
        txtName.setText("");
        cbCategory.setSelectedIndex(0);
        txtDesc.setText("");
        cbBuilding.setSelectedIndex(0);
        txtRoom.setText("");
        txtDetail.setText("");
        spDate.setValue(new Date());
        cbPost.setSelectedIndex(0);
        pilihPosTerdekat();
    }
}
