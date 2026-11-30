package view;

import data.LostFoundData;
import model.Item;
import model.Location;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Halaman admin "Peta Titik Rawan": lokasi yang paling sering muncul di laporan
 * dalam periode tertentu. Semakin merah dan besar titiknya, semakin rawan.
 */
public class HotspotPage extends JPanel implements Refreshable {
    private final LostFoundData data;
    private final MapPanel mapPanel = new MapPanel();

    private final JComboBox<String> cbPeriode =
            new JComboBox<>(new String[]{"7 hari terakhir", "30 hari terakhir", "Semua waktu"});
    private final JComboBox<String> cbJenis =
            new JComboBox<>(new String[]{"Laporan kehilangan", "Barang temuan", "Semua laporan"});
    private final DefaultListModel<String> modelPeringkat = new DefaultListModel<>();
    private final JList<String> daftarPeringkat = new JList<>(modelPeringkat);
    private final JLabel lblTotal = new JLabel();

    public HotspotPage(LostFoundData data) {
        this.data = data;
        setLayout(new BorderLayout(14, 0));
        setOpaque(false);

        add(Theme.pageHeader("Peta Titik Rawan", ""), BorderLayout.NORTH);

        mapPanel.setModeRawan(true);
        mapPanel.setTampilkanPos(false);
        mapPanel.setSatuanJumlah("laporan");
        mapPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        mapPanel.setMapListener(nama -> mapPanel.setTitikDipilih(nama));
        add(mapPanel, BorderLayout.CENTER);

        // ---------- panel samping ----------
        cbPeriode.setSelectedIndex(1);   // default 30 hari
        cbPeriode.addActionListener(e -> refresh());
        cbJenis.addActionListener(e -> refresh());

        daftarPeringkat.setFont(Theme.NORMAL);
        daftarPeringkat.setFixedCellHeight(28);
        daftarPeringkat.addListSelectionListener(e -> {
            // pilih baris peringkat -> sorot lokasinya di peta
            String baris = daftarPeringkat.getSelectedValue();
            if (baris != null && baris.contains(". ")) {
                String nama = baris.substring(baris.indexOf(". ") + 2, baris.lastIndexOf(" ("));
                mapPanel.setTitikDipilih(cariNamaAsli(nama));
            }
        });

        lblTotal.setFont(Theme.NORMAL);
        lblTotal.setForeground(Theme.TEXT_MUTED);

        JPanel filter = new JPanel(new GridLayout(0, 1, 0, 6));
        filter.setOpaque(false);
        filter.add(Theme.label("Periode"));
        filter.add(cbPeriode);
        filter.add(Theme.label("Jenis laporan"));
        filter.add(cbJenis);

        JLabel judulPeringkat = Theme.label("Lokasi terbanyak");
        judulPeringkat.setBorder(new EmptyBorder(12, 0, 6, 0));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(filter, BorderLayout.NORTH);
        atas.add(judulPeringkat, BorderLayout.SOUTH);

        JPanel samping = Theme.card(new BorderLayout(0, 6));
        samping.setPreferredSize(new Dimension(270, 0));
        samping.add(atas, BorderLayout.NORTH);
        samping.add(new JScrollPane(daftarPeringkat), BorderLayout.CENTER);
        samping.add(lblTotal, BorderLayout.SOUTH);
        add(samping, BorderLayout.EAST);
    }

    @Override
    public void refresh() {
        // batas tanggal sesuai periode
        LocalDate batas = null;
        if (cbPeriode.getSelectedIndex() == 0) batas = LocalDate.now().minusDays(7);
        if (cbPeriode.getSelectedIndex() == 1) batas = LocalDate.now().minusDays(30);

        String jenis = null;                      // null = semua laporan
        if (cbJenis.getSelectedIndex() == 0) jenis = "LOST";
        if (cbJenis.getSelectedIndex() == 1) jenis = "FOUND";

        // hitung jumlah laporan per lokasi
        HashMap<String, Integer> perLokasi = new HashMap<>();
        int total = 0;
        for (Item item : data.getAllItems()) {
            if (jenis != null && !item.getType().equals(jenis)) continue;
            if (batas != null && item.getDate().isBefore(batas)) continue;
            String lokasi = item.getLocation().getBuilding();
            perLokasi.put(lokasi, perLokasi.getOrDefault(lokasi, 0) + 1);
            total++;
        }
        mapPanel.setJumlahPerLokasi(perLokasi);
        mapPanel.setTitikDipilih(null);

        // urutkan lokasi dari yang paling banyak (bubble sort sederhana)
        List<String> urutan = new ArrayList<>();
        for (String lokasi : Location.CAMPUS_BUILDINGS) {
            if (perLokasi.getOrDefault(lokasi, 0) > 0) urutan.add(lokasi);
        }
        for (int i = 0; i < urutan.size(); i++) {
            for (int j = 0; j < urutan.size() - 1 - i; j++) {
                if (perLokasi.get(urutan.get(j)) < perLokasi.get(urutan.get(j + 1))) {
                    String tmp = urutan.get(j);
                    urutan.set(j, urutan.get(j + 1));
                    urutan.set(j + 1, tmp);
                }
            }
        }

        modelPeringkat.clear();
        for (int i = 0; i < urutan.size(); i++) {
            String lokasi = urutan.get(i);
            modelPeringkat.addElement((i + 1) + ". " + lokasi.replace("Area ", "")
                    + " (" + perLokasi.get(lokasi) + ")");
        }
        if (urutan.isEmpty()) modelPeringkat.addElement("Tidak ada laporan pada periode ini.");
        lblTotal.setText("Total: " + total + " laporan");
    }

    /** Mengembalikan nama lokasi lengkap dari nama yang sudah dipendekkan ("FMIPA" -> "Area FMIPA"). */
    private String cariNamaAsli(String namaPendek) {
        for (String lokasi : Location.CAMPUS_BUILDINGS) {
            if (lokasi.replace("Area ", "").equals(namaPendek)) return lokasi;
        }
        return namaPendek;
    }
}
