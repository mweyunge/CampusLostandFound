package view;

import data.LostFoundData;
import model.Student;

/** Dashboard untuk mahasiswa. */
public class StudentDashboard extends Dashboard {
    public static final String PAGE_MY_REPORTS = "MY_REPORTS";
    public static final String PAGE_MAP = "MAP";

    public StudentDashboard(MainFrame frame, LostFoundData data, Student student) {
        super(frame, student);
        addMenu(PAGE_SEARCH, "Cari Barang", new SearchPanel(data, student));
        addMenu(PAGE_MAP, "Peta Barang", new MapPage(data));
        addMenu(PAGE_REPORT_LOST, "Lapor Barang Hilang", new ReportPanel(data, student, true));
        addMenu(PAGE_REPORT_FOUND, "Lapor Barang Ditemukan", new ReportPanel(data, student, false));
        addMenu(PAGE_MY_REPORTS, "Laporan Saya", new MyReportsPanel(data, student));
    }
}
