package model;

import data.LostFoundData;
import view.Dashboard;
import view.MainFrame;
import view.StudentDashboard;

/** Akun mahasiswa. Username = NIM. */
public class Student extends Account {
    private String phone;

    public Student(String nim, String password, String name, String phone) {
        super(nim, password, name);
        this.phone = phone;
    }

    public String getNim()   { return getUsername(); }
    public String getPhone() { return phone; }

    @Override
    public String getRoleLabel() { return "Mahasiswa"; }

    @Override
    public boolean canSeeFullDetail(Item item) {
        return item.getReporterUsername().equalsIgnoreCase(getUsername());   // hanya laporan sendiri
    }

    @Override
    public Dashboard createDashboard(MainFrame frame, LostFoundData data) {
        return new StudentDashboard(frame, data, this);
    }
}
