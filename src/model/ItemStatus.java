package model;

/** Status sebuah laporan barang. */
public enum ItemStatus {
    OPEN("Belum Kembali"),
    FOUND("Sudah Ditemukan"),   // khusus barang hilang: sudah ketemu, menunggu diambil pemilik
    RETURNED("Sudah Kembali");

    private final String label;

    ItemStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
