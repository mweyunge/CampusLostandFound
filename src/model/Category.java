package model;

/** Kategori barang. Label dipakai untuk ditampilkan di GUI. */
public enum Category {
    ELEKTRONIK("Elektronik"),
    DOMPET_UANG("Dompet & Uang"),
    KARTU_DOKUMEN("Kartu & Dokumen"),
    KUNCI("Kunci"),
    PAKAIAN_TAS("Pakaian & Tas"),
    ALAT_TULIS("Alat Tulis & Buku"),
    BOTOL_WADAH("Botol & Tempat Makan"),
    AKSESORIS("Aksesoris & Perhiasan"),
    LAINNYA("Lainnya");

    private final String label;

    Category(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }   // agar JComboBox menampilkan label
}
