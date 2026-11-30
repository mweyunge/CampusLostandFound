package view;

import data.LostFoundData;
import model.CampusMap;
import model.Category;
import model.FoundItem;
import model.Item;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.List;

/**
 * Halaman "Peta Barang": sebaran barang temuan yang belum diambil.
 * - Titik biru  : lokasi ditemukan (angka = jumlah barang).
 * - Kotak hijau : pos pengambilan.
 * Klik titik untuk melihat daftar barangnya, lalu pilih barang untuk melihat
 * garis dari tempat ditemukan ke pos pengambilannya.
 */
public class MapPage extends JPanel implements Refreshable {
    private final LostFoundData data;
    private final CampusMap peta = new CampusMap();
    private final MapPanel mapPanel = new MapPanel();

    private final JComboBox<Object> cbKategori = new JComboBox<>();
    private final JLabel lblJudul = new JLabel("Klik titik di peta");
    private final DefaultListModel<FoundItem> modelDaftar = new DefaultListModel<>();
    private final JList<FoundItem> daftarBarang = new JList<>(modelDaftar);
    private final JTextArea txtInfo = new JTextArea();

    private String titikDipilih = null;

    public MapPage(LostFoundData data) {
        this.data = data;
        setLayout(new BorderLayout(14, 0));
        setOpaque(false);

        add(Theme.pageHeader("Peta Barang", ""), BorderLayout.NORTH);

        // ---------- peta ----------
        mapPanel.setSatuanJumlah("barang temuan");
        mapPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        mapPanel.setMapListener(nama -> pilihTitik(nama));
        add(mapPanel, BorderLayout.CENTER);

        // ---------- panel samping ----------
        cbKategori.addItem("Semua kategori");
        for (Category c : Category.values()) cbKategori.addItem(c);
        cbKategori.addActionListener(e -> refresh());

        lblJudul.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 15));
        lblJudul.setForeground(Theme.TEXT_DARK);

        daftarBarang.setFont(Theme.NORMAL);
        daftarBarang.setFixedCellHeight(30);
        daftarBarang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        daftarBarang.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                Item item = (Item) value;
                setText("  " + item.getName() + "   (" + item.getDate().format(Item.DATE_FORMAT) + ")");
                return this;
            }
        });
        daftarBarang.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanBarang(daftarBarang.getSelectedValue());
        });

        txtInfo.setEditable(false);
        txtInfo.setLineWrap(true);
        txtInfo.setWrapStyleWord(true);
        txtInfo.setFont(Theme.NORMAL);
        txtInfo.setBackground(new Color(0xF9FAFB));
        txtInfo.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel samping = Theme.card(new BorderLayout(0, 10));
        samping.setPreferredSize(new Dimension(290, 0));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        cbKategori.setAlignmentX(LEFT_ALIGNMENT);
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);
        cbKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        atas.add(cbKategori);
        atas.add(Box.createVerticalStrut(12));
        atas.add(lblJudul);

        JScrollPane scrollDaftar = new JScrollPane(daftarBarang);
        JScrollPane scrollInfo = new JScrollPane(txtInfo);
        scrollInfo.setPreferredSize(new Dimension(0, 200));

        samping.add(atas, BorderLayout.NORTH);
        samping.add(scrollDaftar, BorderLayout.CENTER);
        samping.add(scrollInfo, BorderLayout.SOUTH);
        add(samping, BorderLayout.EAST);

        kosongkanInfo();
    }

    /** Barang temuan yang belum diambil, sesuai kategori yang dipilih. */
    private List<FoundItem> barangTerlihat() {
        List<FoundItem> hasil = new java.util.ArrayList<>();
        Object kategori = cbKategori.getSelectedItem();
        for (Item item : data.getAllItems()) {
            if (!(item instanceof FoundItem) || !item.isOpen()) continue;
            if (kategori instanceof Category && item.getCategory() != kategori) continue;
            hasil.add((FoundItem) item);
        }
        return hasil;
    }

    /** Menghitung ulang jumlah barang di setiap lokasi dan pos. */
    @Override
    public void refresh() {
        HashMap<String, Integer> perLokasi = new HashMap<>();
        HashMap<String, Integer> perPos = new HashMap<>();
        for (FoundItem item : barangTerlihat()) {
            String lokasi = item.getLocation().getBuilding();
            perLokasi.put(lokasi, perLokasi.getOrDefault(lokasi, 0) + 1);
            String pos = item.getStoredAt();
            perPos.put(pos, perPos.getOrDefault(pos, 0) + 1);
        }
        mapPanel.setJumlahPerLokasi(perLokasi);
        mapPanel.setJumlahPerPos(perPos);
        if (titikDipilih != null) pilihTitik(titikDipilih);
    }

    /** Dipanggil saat titik di peta diklik: tampilkan barang di titik itu. */
    private void pilihTitik(String nama) {
        titikDipilih = nama;
        mapPanel.setTitikDipilih(nama);
        mapPanel.setGaris(null, null);
        modelDaftar.clear();

        boolean isPos = peta.isPos(nama);
        for (FoundItem item : barangTerlihat()) {
            String kunci = isPos ? item.getStoredAt() : item.getLocation().getBuilding();
            if (nama.equals(kunci)) modelDaftar.addElement(item);
        }

        String teksNama = nama.replace("Area ", "");
        lblJudul.setText(isPos
                ? "<html>" + teksNama + "<br><span style='font-size:9px;color:#15803d'>"
                  + modelDaftar.size() + " barang disimpan di sini</span></html>"
                : "<html>" + teksNama + "<br><span style='font-size:9px;color:#1d4ed8'>"
                  + modelDaftar.size() + " barang ditemukan di sini</span></html>");

        if (modelDaftar.isEmpty()) {
            txtInfo.setText("Belum ada barang temuan di titik ini.");
        } else {
            txtInfo.setText("Pilih barang di daftar untuk melihat lokasi pengambilannya.");
        }
    }

    /** Menampilkan info barang dan garis ke pos pengambilannya. */
    private void tampilkanBarang(FoundItem item) {
        if (item == null) return;
        mapPanel.setGaris(item.getLocation().getBuilding(), item.getStoredAt());
        txtInfo.setText(item.getPublicDetailText());
        txtInfo.setCaretPosition(0);
    }

    private void kosongkanInfo() {
        txtInfo.setText("Klik titik di peta untuk melihat barang yang ditemukan di sana.");
    }
}
