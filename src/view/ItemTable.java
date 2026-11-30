package view;

import model.Account;
import model.Item;
import model.ItemStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Komponen yang dipakai ulang di beberapa halaman:
 * tabel daftar barang (kiri) + panel detail (kanan).
 */
public class ItemTable extends JPanel {
    /** Kolom lengkap: untuk admin dan halaman Laporan Saya. */
    private static final String[] FULL_COLUMNS =
            {"Kode", "Jenis", "Nama Barang", "Lokasi Hilang/Temuan", "Lokasi Pengambilan", "Tanggal", "Status"};
    /** Kolom publik: hanya nama, kategori, lokasi, tanggal. */
    private static final String[] PUBLIC_COLUMNS =
            {"Nama Barang", "Tanggal", "Kategori", "Lokasi Ditemukan", "Lokasi Pengambilan"};

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextArea detail = new JTextArea();
    private List<Item> items = new ArrayList<>();
    private final Account viewer;          // akun yang melihat (null = tamu)
    private final boolean publicColumns;   // true = tampilkan kolom publik saja

    public ItemTable(Account viewer, boolean publicColumns) {
        this.viewer = viewer;
        this.publicColumns = publicColumns;
        this.model = new DefaultTableModel(publicColumns ? PUBLIC_COLUMNS : FULL_COLUMNS, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        this.table = new JTable(model);
        setLayout(new BorderLayout());
        setOpaque(false);

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] widths = publicColumns ? new int[]{160, 85,  130, 190, 190} : new int[]{55, 75, 135, 160, 160, 82, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        if (!publicColumns) {
            table.getColumnModel().getColumn(1).setCellRenderer(new TypeRenderer());
            table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());
        }

        // saat baris dipilih, tampilkan detail di kanan
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetail();
        });

        detail.setEditable(false);
        detail.setFont(Theme.NORMAL);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        detail.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel detailBox = new JPanel(new BorderLayout());
        detailBox.setBackground(Theme.WHITE);
        detailBox.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        JLabel detailTitle = new JLabel("  Detail Barang");
        detailTitle.setFont(Theme.LABEL);
        detailTitle.setForeground(Color.WHITE);
        detailTitle.setOpaque(true);
        detailTitle.setBackground(Theme.NAVY);
        detailTitle.setPreferredSize(new Dimension(0, 32));
        detailBox.add(detailTitle, BorderLayout.NORTH);
        detailBox.add(new JScrollPane(detail), BorderLayout.CENTER);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, detailBox);
        split.setResizeWeight(1.0);                          // ruang lebih diberikan ke tabel
        detailBox.setPreferredSize(new Dimension(270, 0));
        detailBox.setMinimumSize(new Dimension(220, 0));
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        showDetail();
    }

    /** Mengganti isi tabel dengan daftar barang baru. */
    public void setItems(List<Item> newItems) {
        this.items = new ArrayList<>(newItems);
        model.setRowCount(0);
        for (Item item : items) {
            if (publicColumns) {
                model.addRow(new Object[]{
                    item.getName(),
                    item.getDate().format(Item.DATE_FORMAT),
                    item.getCategory().getLabel(),
                    item.getLocation().getShortText(),
                    pickupText(item)
                });
            } else {
                model.addRow(new Object[]{
                    item.getCode(),
                    item.getTypeLabel(),
                    item.getName(),
                    item.getLocation().getShortText(),
                    pickupText(item),
                    item.getDate().format(Item.DATE_FORMAT),
                    item.getStatus()
                });
            }
        }
        showDetail();
    }

    /** Lokasi pengambilan, atau "-" untuk barang hilang (polymorphism: getPickupLocation()). */
    private String pickupText(Item item) {
        String pickup = item.getPickupLocation();
        return pickup == null ? "-" : pickup;
    }

    /** Barang yang sedang dipilih, atau null. */
    public Item getSelectedItem() {
        int row = table.getSelectedRow();
        return row < 0 ? null : items.get(table.convertRowIndexToModel(row));
    }

    public int getRowCount() {
        return items.size();
    }

    private void showDetail() {
        Item item = getSelectedItem();
        if (item == null) {
            detail.setText("Detail barang yang dicari");
        } else if (!publicColumns && viewer != null && viewer.canSeeFullDetail(item)) {
            // lengkap: hanya di halaman admin & Laporan Saya
            detail.setText(item.getDetailText());
        } else {
            // halaman Cari (tamu & mahasiswa): SELALU versi publik,
            // termasuk untuk laporan milik sendiri
            detail.setText(item.getPublicDetailText());
        }
        detail.setCaretPosition(0);
    }

    /** Pewarnaan kolom Jenis. */
    private static class TypeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, focus, r, c);
            setForeground("Hilang".equals(v) ? Theme.ORANGE : Theme.BLUE);
            setFont(Theme.LABEL);
            return this;
        }
    }

    /** Pewarnaan kolom Status. */
    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, focus, r, c);
            if (v == ItemStatus.RETURNED) setForeground(Theme.GREEN);
            else if (v == ItemStatus.FOUND) setForeground(Theme.BLUE);
            else setForeground(Theme.RED);
            setFont(Theme.LABEL);
            return this;
        }
    }
}
