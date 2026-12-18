package model;

import data.LostFoundData;
import view.Dashboard;
import view.MainFrame;

/**
 * Class induk (abstract) untuk semua akun.
 * Subclass: Student dan Admin.
 */
public abstract class Account {
    private String username;
    private String password;
    private String name;

    public Account(String username, String password, String name) {
        this.username = username;
        this.password = password;
        this.name = name;
    }

    public boolean checkPassword(String input) {
        return password != null && password.equals(input);
    }

    public String getUsername() { return username; }
    public String getName()     { return name; }

    /**
     * POLYMORPHISM: apakah akun ini boleh melihat detail lengkap sebuah barang
     * (ciri-ciri rahasia dan NIM pelapor)? Admin selalu boleh,
     * mahasiswa hanya untuk laporannya sendiri.
     */
    public abstract boolean canSeeFullDetail(Item item);

    /** Label peran: "Mahasiswa" / "Admin". */
    public abstract String getRoleLabel();

    /**
     * POLYMORPHISM: setiap jenis akun membuat dashboard-nya sendiri.
     * MainFrame cukup memanggil account.createDashboard(...)
     * tanpa perlu if-else untuk mengecek role.
     */
    public abstract Dashboard createDashboard(MainFrame frame, LostFoundData data);
}
