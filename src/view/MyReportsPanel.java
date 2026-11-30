package view;

import data.LostFoundData;
import model.Account;
import model.Item;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** Daftar laporan milik mahasiswa yang sedang login. */
public class MyReportsPanel extends JPanel implements Refreshable {
    private final LostFoundData data;
    private final Account user;
    private final ItemTable itemTable;
    private final JLabel lblCount = new JLabel();

    public MyReportsPanel(LostFoundData data, Account user) {
        this.data = data;
        this.user = user;
        this.itemTable = new ItemTable(user, false);   // laporan sendiri: kolom lengkap
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        add(Theme.pageHeader("Laporan Saya",
                "Semua laporan yang kamu buat beserta statusnya."), BorderLayout.NORTH);
        add(itemTable, BorderLayout.CENTER);

        JButton btnDelete = Theme.button("Hapus Laporan", Theme.RED);
        btnDelete.addActionListener(e -> deleteItem());

        lblCount.setFont(Theme.NORMAL);
        lblCount.setForeground(Theme.TEXT_MUTED);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(4, 0, 0, 0));
        bottom.add(lblCount, BorderLayout.WEST);
        bottom.add(btnDelete, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        List<Item> mine = data.getItemsByReporter(user.getUsername());
        itemTable.setItems(mine);
        lblCount.setText("Kamu memiliki " + mine.size() + " laporan");
    }

    /** Mahasiswa hanya boleh menghapus laporannya sendiri yang belum selesai. */
    private void deleteItem() {
        Item item = itemTable.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu laporan di tabel.", "Belum memilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!item.isOpen()) {
            JOptionPane.showMessageDialog(this, "Laporan yang sudah selesai tidak bisa dihapus.", "Tidak bisa dihapus",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus laporan " + item.getCode() + " (" + item.getName() + ")?",
                "Hapus laporan", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            data.deleteItem(item);
            refresh();
        }
    }
}
