package model;

import java.time.LocalDate;

/** Laporan barang HILANG (dibuat oleh pemilik barang). */
public class LostItem extends Item {
    /** Pos tempat barang bisa diambil, diisi admin saat barang sudah ditemukan. */
    private String pickupPost;

    public LostItem(int id, String name, Category category, String description,
                    Location location, LocalDate date, ItemStatus status, String reporterUsername) {
        super(id, name, category, description, location, date, status, reporterUsername);
    }

    public LostItem(int id, String name, Category category, String description,
                    Location location, LocalDate date, ItemStatus status, String reporterUsername,
                    String pickupPost) {
        this(id, name, category, description, location, date, status, reporterUsername);
        this.pickupPost = pickupPost;
    }

    /** Admin menandai barang hilang ini sudah ditemukan dan bisa diambil di pos tertentu. */
    public void markAsFound(String pos) {
        setStatus(ItemStatus.FOUND);
        this.pickupPost = pos;
    }

    public void setPickupPost(String pos) { this.pickupPost = pos; }

    @Override
    public String getPickupLocation() {
        return isBlank(pickupPost) ? null : pickupPost;
    }

    @Override
    public String getType() { return "LOST"; }

    @Override
    public String getTypeLabel() { return "Hilang"; }

    @Override
    protected String getCodePrefix() { return "L-"; }

    @Override
    protected String getDateLabel() { return "Tanggal hilang"; }

    @Override
    protected String getLocationLabel() { return "Lokasi hilang"; }

    @Override
    protected String getExtraInfo() {
        if (getStatus() == ItemStatus.FOUND) {
            return "Info: Barangmu sudah ditemukan! Ambil di " + pickupPost
                 + " dengan membawa KTM dan sebutkan kode " + getCode() + ".";
        }
        if (isOpen()) {
            return "Info: Jika kamu menemukan barang ini, serahkan ke Pos Admin "
                 + "dan sebutkan kode " + getCode() + ".";
        }
        return "Info: Barang ini sudah kembali ke pemiliknya.";
    }

    @Override
    protected String getPublicNote() {
        return "Jika kamu menemukan barang seperti ini, serahkan ke Pos Satpam / sekretariat terdekat.";
    }

    @Override
    public String getExtraData() { return pickupPost == null ? "" : pickupPost; }
}
