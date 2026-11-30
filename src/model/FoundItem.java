package model;

import java.time.LocalDate;

/** Laporan barang DITEMUKAN (dibuat oleh penemu). Barang dititipkan di pos admin. */
public class FoundItem extends Item {

    /** Daftar pos admin tempat barang temuan dititipkan. */
    public static final String[] ADMIN_POSTS = {
            "Pos Satpam Gerbang Belakang",
            "Pos Satpam Gerbang Depan",
            "Pos Utara",
            "Pos Selatan",
            "Pos Barat",
            "Pos Timur"
    };

    private String storedAt;   // pos admin tempat barang disimpan

    public FoundItem(int id, String name, Category category, String description,
                     Location location, LocalDate date, ItemStatus status,
                     String reporterUsername, String storedAt) {
        super(id, name, category, description, location, date, status, reporterUsername);
        this.storedAt = storedAt;
    }

    public String getStoredAt() { return storedAt; }
    public void setStoredAt(String storedAt) { this.storedAt = storedAt; }

    @Override
    public String getType() { return "FOUND"; }

    @Override
    public String getTypeLabel() { return "Ditemukan"; }

    @Override
    protected String getCodePrefix() { return "F-"; }

    @Override
    protected String getDateLabel() { return "Tanggal ditemukan"; }

    @Override
    protected String getLocationLabel() { return "Lokasi ditemukan"; }

    @Override
    public String getPickupLocation() { return storedAt; }

    @Override
    protected String getPublicNote() {
        return "Jika ini barangmu, datang ke lokasi pengambilan dengan membawa KTM. "
             + "Petugas akan menanyakan ciri-ciri barang untuk memastikan kepemilikan.";
    }

    @Override
    protected String getExtraInfo() {
        if (isOpen()) {
            return "Lokasi pengambilan: " + storedAt + "\n"
                 + "Cara mengambil: datang ke lokasi pengambilan membawa KTM, "
                 + "sebutkan kode " + getCode() + ", lalu jawab pertanyaan petugas "
                 + "tentang ciri-ciri barang.";
        }
        return "Lokasi pengambilan: " + storedAt + "\n"
             + "Info: Barang ini sudah diambil oleh pemiliknya.";
    }

    @Override
    public String getExtraData() { return storedAt; }
}
