package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Jendela kecil untuk memilih lokasi dengan mengklik peta.
 * Dipakai di form lapor (tombol "Pilih di Peta").
 */
public class MapPickerDialog extends JDialog {
    private final MapPanel mapPanel = new MapPanel();
    private final JLabel lblDipilih = new JLabel("Belum ada lokasi yang dipilih");
    private final JButton btnPilih = Theme.button("Pilih Lokasi Ini", Theme.BLUE);
    private String lokasiDipilih = null;
    private String hasil = null;

    private MapPickerDialog(Window owner, String lokasiAwal) {
        super(owner, "Pilih Lokasi di Peta", ModalityType.APPLICATION_MODAL);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.setBackground(Color.WHITE);

        JLabel petunjuk = new JLabel("Klik titik lokasi di peta. Arahkan kursor untuk melihat nama lokasi.");
        petunjuk.setFont(Theme.NORMAL);
        root.add(petunjuk, BorderLayout.NORTH);

        mapPanel.setTampilkanPos(false);          // yang dipilih hanya lokasi, bukan pos
        mapPanel.setSatuanJumlah("");
        mapPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        mapPanel.setMapListener(nama -> {
            lokasiDipilih = nama;
            mapPanel.setTitikDipilih(nama);
            lblDipilih.setText("Dipilih: " + nama);
            btnPilih.setEnabled(true);
        });
        root.add(mapPanel, BorderLayout.CENTER);

        lblDipilih.setFont(Theme.LABEL);
        JButton btnBatal = Theme.button("Batal", Theme.TEXT_MUTED);
        btnBatal.addActionListener(e -> dispose());
        btnPilih.addActionListener(e -> {
            hasil = lokasiDipilih;
            dispose();
        });

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnBatal);
        tombol.add(btnPilih);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(lblDipilih, BorderLayout.WEST);
        bawah.add(tombol, BorderLayout.EAST);
        root.add(bawah, BorderLayout.SOUTH);

        // jika form sudah berisi lokasi, langsung disorot
        if (lokasiAwal != null && !lokasiAwal.isBlank()) {
            lokasiDipilih = lokasiAwal;
            mapPanel.setTitikDipilih(lokasiAwal);
            lblDipilih.setText("Dipilih: " + lokasiAwal);
        } else {
            btnPilih.setEnabled(false);
        }

        setContentPane(root);
        setSize(560, 700);
        setLocationRelativeTo(owner);
    }

    /**
     * Menampilkan peta dan menunggu pengguna memilih.
     * @return nama lokasi yang dipilih, atau null jika dibatalkan
     */
    public static String pilihLokasi(Component parent, String lokasiAwal) {
        MapPickerDialog dialog = new MapPickerDialog(SwingUtilities.getWindowAncestor(parent), lokasiAwal);
        dialog.setVisible(true);   // berhenti di sini sampai dialog ditutup
        return dialog.hasil;
    }
}
