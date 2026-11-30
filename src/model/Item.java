package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Class induk (abstract) untuk semua barang.
 * - ABSTRACTION : Item tidak bisa dibuat langsung, harus LostItem atau FoundItem.
 * - ENCAPSULATION: semua atribut private, diakses lewat getter/setter.
 * - POLYMORPHISM : method abstract di bawah diisi berbeda oleh tiap subclass.
 */
public abstract class Item {
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private int id;
    private String name;
    private Category category;
    private String description;
    private Location location;
    private LocalDate date;            // tanggal hilang / ditemukan
    private ItemStatus status;
    private String reporterUsername;   // NIM / username pelapor

    // diisi saat serah terima (status RETURNED)
    private String receivedBy;         // NIM penerima barang
    private LocalDate returnedDate;    // tanggal serah terima

    public Item(int id, String name, Category category, String description,
                Location location, LocalDate date, ItemStatus status, String reporterUsername) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.status = status;
        this.reporterUsername = reporterUsername;
    }

    // ===== Method abstract: wajib diisi oleh subclass (polymorphism) =====

    /** "LOST" atau "FOUND", dipakai saat menyimpan ke CSV. */
    public abstract String getType();

    /** Label jenis untuk GUI: "Hilang" / "Ditemukan". */
    public abstract String getTypeLabel();

    /** Awalan kode barang: "L-" / "F-". */
    protected abstract String getCodePrefix();

    /** Label tanggal: "Tanggal hilang" / "Tanggal ditemukan". */
    protected abstract String getDateLabel();

    /** Informasi tambahan khusus tiap jenis barang. */
    protected abstract String getExtraInfo();

    /** Data tambahan khusus subclass yang ikut disimpan ke CSV (boleh kosong). */
    public abstract String getExtraData();

    /**
     * Petunjuk singkat untuk publik, berbeda untuk barang hilang dan temuan.
     * Tidak memuat data barang apa pun selain arahan.
     */
    protected abstract String getPublicNote();

    /** Label lokasi kejadian: "Lokasi hilang" / "Lokasi ditemukan". */
    protected abstract String getLocationLabel();

    /**
     * Lokasi pengambilan barang (pos admin tempat barang disimpan).
     * Default null: barang hilang belum punya lokasi pengambilan.
     * FoundItem meng-override method ini.
     */
    public String getPickupLocation() {
        return null;
    }

    // ===== Method umum =====

    /** Kode yang mudah dibaca, contoh: F-0003. */
    public String getCode() {
        return getCodePrefix() + String.format("%04d", id);
    }

    /** Belum selesai = belum diserahkan ke pemilik (status OPEN atau FOUND). */
    public boolean isOpen() {
        return status != ItemStatus.RETURNED;
    }

    /** Serah terima: barang diterima oleh NIM tertentu pada tanggal tertentu. */
    public void markAsReturned(String receivedBy, LocalDate returnedDate) {
        this.status = ItemStatus.RETURNED;
        this.receivedBy = receivedBy;
        this.returnedDate = returnedDate;
    }

    /** Detail LENGKAP: untuk admin dan pelapornya sendiri. */
    public String getDetailText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Kode: ").append(getCode()).append("\n");
        sb.append("Jenis: Barang ").append(getTypeLabel()).append("\n");
        sb.append("Nama barang: ").append(name).append("\n");
        sb.append("Kategori: ").append(category.getLabel()).append("\n");
        sb.append(getLocationLabel()).append(": ").append(location).append("\n");
        sb.append(getDateLabel()).append(": ").append(date.format(DATE_FORMAT)).append("\n");
        sb.append("Status: ").append(status.getLabel()).append("\n");
        sb.append("Pelapor (NIM): ").append(reporterUsername).append("\n\n");
        sb.append("Deskripsi / ciri-ciri:\n").append(isBlank(description) ? "-" : description).append("\n\n");

        if (status == ItemStatus.RETURNED && !isBlank(receivedBy)) {
            sb.append("Serah terima:\n")
              .append("Diterima oleh NIM ").append(receivedBy)
              .append(returnedDate == null ? "" : " pada " + returnedDate.format(DATE_FORMAT))
              .append("\n\n");
        }
        sb.append(getExtraInfo());
        return sb.toString();
    }

    /**
     * Detail PUBLIK: untuk tamu dan mahasiswa lain.
     * Hanya nama barang, kategori, lokasi umum, dan tanggal.
     */
    public String getPublicDetailText() {
        return "Nama barang: " + name + "\n"
             + "Kategori: " + category.getLabel() + "\n"
             + getLocationLabel() + ": " + location.getShortText() + "\n"
             + (getPickupLocation() == null ? "" : "Lokasi pengambilan: " + getPickupLocation() + "\n")
             + "Tanggal: " + date.format(DATE_FORMAT) + "\n\n"
             + getPublicNote();
    }

    protected static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    // ===== Getter & Setter =====
    public int getId()                   { return id; }
    public String getName()              { return name; }
    public Category getCategory()        { return category; }
    public String getDescription()       { return description; }
    public Location getLocation()        { return location; }
    public LocalDate getDate()           { return date; }
    public ItemStatus getStatus()        { return status; }
    public String getReporterUsername()  { return reporterUsername; }
    public String getReceivedBy()        { return receivedBy; }
    public LocalDate getReturnedDate()   { return returnedDate; }

    public void setId(int id)                       { this.id = id; }
    public void setName(String name)                { this.name = name; }
    public void setCategory(Category category)      { this.category = category; }
    public void setDescription(String description)  { this.description = description; }
    public void setLocation(Location location)      { this.location = location; }
    public void setDate(LocalDate date)             { this.date = date; }
    public void setStatus(ItemStatus status)        { this.status = status; }
    public void setReceivedBy(String receivedBy)    { this.receivedBy = receivedBy; }
    public void setReturnedDate(LocalDate d)        { this.returnedDate = d; }
}
