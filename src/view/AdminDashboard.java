package view;

import data.LostFoundData;
import model.Admin;

/** Dashboard untuk admin. */
public class AdminDashboard extends Dashboard {
    public static final String PAGE_ALL_REPORTS = "ALL_REPORTS";
    public static final String PAGE_MAP = "MAP";
    public static final String PAGE_HOTSPOT = "HOTSPOT";

    public AdminDashboard(MainFrame frame, LostFoundData data, Admin admin) {
        super(frame, admin);
        addMenu(PAGE_ALL_REPORTS, "Kelola Semua Laporan", new AdminPanel(data, admin));
        addMenu(PAGE_REPORT_FOUND, "Catat Barang Temuan", new ReportPanel(data, admin, false));
        addMenu(PAGE_SEARCH, "Cari Barang", new SearchPanel(data, admin));
        addMenu(PAGE_MAP, "Peta Barang", new MapPage(data));
        addMenu(PAGE_HOTSPOT, "Peta Titik Rawan", new HotspotPage(data));
    }
}
