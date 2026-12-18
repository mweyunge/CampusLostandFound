
package view;

import data.LostFoundData;
import model.Account;
import model.Admin;
import model.Category;
import model.Item;
import model.ItemStatus;
import model.Location;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Halaman pencarian barang hilang dan temuan.
 * Mendukung filter, pengurutan, dan pencarian berdasarkan nama.
 */
public class SearchPanel extends JPanel implements Refreshable {

    protected final LostFoundData data;
    protected final ItemTable itemTable;

    protected final JPanel actionBar =
            new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    protected final JPanel topArea =
            new JPanel(new BorderLayout(0, 10));

    private final JTextField txtKeyword = new JTextField(16);
    private final JComboBox<String> cbType =
            new JComboBox<>(new String[]{"Semua", "Hilang", "Ditemukan"});
    private final JComboBox<String> cbBuilding = new JComboBox<>();
    private final JComboBox<Object> cbCategory = new JComboBox<>();
    private final JComboBox<Object> cbStatus =
            new JComboBox<>(new Object[]{
                    "Semua", ItemStatus.OPEN,
                    ItemStatus.FOUND, ItemStatus.RETURNED
            });

    private final boolean publicView;

    private final JComboBox<String> cbSort =
            new JComboBox<>(new String[]{"Terbaru", "Terlama"});

    private final JLabel lblCount = new JLabel();
    private boolean resetting = false;

    public SearchPanel(LostFoundData data, Account viewer) {
        this(data, viewer, "Cari Barang",
                viewer instanceof Admin
                        ? "Cari dan kelola barang hilang atau temuan."
                        : "Cari barang temuan berdasarkan nama, kategori, atau lokasi.");
    }

    protected SearchPanel(
            LostFoundData data,
            Account viewer,
            String title,
            String subtitle) {

        this.data = data;
        this.publicView = !(viewer instanceof Admin);
        this.itemTable = new ItemTable(viewer, publicView);

        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        initializeFilters();
        buildInterface(title, subtitle);
        registerListeners();

        refresh();
    }

    private void initializeFilters() {
        cbCategory.addItem("Semua");

        for (Category category : Category.values()) {
            cbCategory.addItem(category);
        }

        cbStatus.setSelectedItem(ItemStatus.OPEN);

        cbBuilding.addItem("Semua");

        for (String building : Location.CAMPUS_BUILDINGS) {
            cbBuilding.addItem(building);
        }

        txtKeyword.setFont(Theme.NORMAL);
        txtKeyword.setToolTipText("Masukkan nama atau kata kunci barang");
    }

    private void buildInterface(String title, String subtitle) {

        JButton btnSearch = Theme.button("Cari", Theme.BLUE);
        JButton btnReset = Theme.button("Reset", Theme.TEXT_MUTED);

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row1.setOpaque(false);

        row1.add(Theme.label("Nama barang:"));
        row1.add(txtKeyword);
        row1.add(btnSearch);
        row1.add(btnReset);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row2.setOpaque(false);

        row2.add(Theme.label("Lokasi:"));
        row2.add(cbBuilding);
        row2.add(Theme.label("Kategori:"));
        row2.add(cbCategory);
        row2.add(Theme.label("Urutkan:"));
        row2.add(cbSort);

        JPanel filters = Theme.card(new GridLayout(0, 1, 0, 4));

        filters.add(row1);
        filters.add(row2);

        if (!publicView) {
            JPanel row3 = new JPanel(
                    new FlowLayout(FlowLayout.LEFT, 8, 2));

            row3.setOpaque(false);
            row3.add(Theme.label("Jenis:"));
            row3.add(cbType);
            row3.add(Theme.label("Status:"));
            row3.add(cbStatus);

            filters.add(row3);
        }

        topArea.setOpaque(false);
        topArea.add(Theme.pageHeader(title, subtitle), BorderLayout.NORTH);
        topArea.add(filters, BorderLayout.SOUTH);

        lblCount.setFont(Theme.NORMAL);
        lblCount.setForeground(Theme.TEXT_MUTED);

        actionBar.setOpaque(false);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(4, 0, 0, 0));

        bottom.add(lblCount, BorderLayout.WEST);
        bottom.add(actionBar, BorderLayout.EAST);

        add(topArea, BorderLayout.NORTH);
        add(itemTable, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> refresh());
        btnReset.addActionListener(e -> resetFilters());
    }

    private void registerListeners() {

        txtKeyword.addActionListener(e -> refresh());

        cbType.addActionListener(e -> refresh());
        cbBuilding.addActionListener(e -> refresh());
        cbCategory.addActionListener(e -> refresh());
        cbStatus.addActionListener(e -> refresh());
        cbSort.addActionListener(e -> refresh());
    }

    @Override
    public void refresh() {

        if (resetting) {
            return;
        }

        String type = null;

        if (publicView) {
            type = "FOUND";
        } else if (cbType.getSelectedIndex() == 1) {
            type = "LOST";
        } else if (cbType.getSelectedIndex() == 2) {
            type = "FOUND";
        }

        String building = null;

        if (cbBuilding.getSelectedIndex() > 0) {
            building = (String) cbBuilding.getSelectedItem();
        }

        Category category = null;

        if (cbCategory.getSelectedItem() instanceof Category) {
            category = (Category) cbCategory.getSelectedItem();
        }

        ItemStatus status = null;

        if (publicView) {
            status = ItemStatus.OPEN;
        } else if (cbStatus.getSelectedItem() instanceof ItemStatus) {
            status = (ItemStatus) cbStatus.getSelectedItem();
        }

        boolean newestFirst = cbSort.getSelectedIndex() == 0;

        try {
            List<Item> results = data.search(
                    txtKeyword.getText().trim(),
                    type,
                    building,
                    category,
                    status,
                    newestFirst
            );

            itemTable.setItems(results);

            lblCount.setText(
                    "Ditemukan " + results.size() + " data"
            );

        } catch (RuntimeException ex) {
            lblCount.setText("Pencarian gagal. Silakan coba lagi.");
        }
    }

    private void resetFilters() {

        resetting = true;

        try {
            txtKeyword.setText("");
            cbType.setSelectedIndex(0);
            cbBuilding.setSelectedIndex(0);
            cbCategory.setSelectedIndex(0);
            cbStatus.setSelectedItem(ItemStatus.OPEN);
            cbSort.setSelectedIndex(0);

        } finally {
            resetting = false;
        }

        refresh();
    }
}
