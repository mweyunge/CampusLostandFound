package model;

import data.LostFoundData;
import view.AdminDashboard;
import view.Dashboard;
import view.MainFrame;

/** Akun admin (petugas pos satpam / sekretariat). */
public class Admin extends Account {
    private String staffId;

    public Admin(String username, String password, String name, String staffId) {
        super(username, password, name);
        this.staffId = staffId;
    }

    public String getStaffId() { return staffId; }

    @Override
    public String getRoleLabel() { return "Admin"; }

    @Override
    public boolean canSeeFullDetail(Item item) {
        return true;   // admin perlu ciri-ciri untuk verifikasi pemilik
    }

    @Override
    public Dashboard createDashboard(MainFrame frame, LostFoundData data) {
        return new AdminDashboard(frame, data, this);
    }
}
