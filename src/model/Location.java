package model;

/**
 * Lokasi tempat barang hilang / ditemukan.
 * Dibuat sebagai objek tersendiri (bukan sekadar String) supaya data lokasi rapi:
 * gedung, ruang, dan keterangan detail.
 */
public class Location {
    /** Daftar gedung kampus untuk pilihan di form dan filter pencarian. */
    public static final String[] CAMPUS_BUILDINGS = {
            // ----- Fakultas -----
            "Area Fapet", "Area Fapsi", "Area Fatisda", "Area FEB", "Area FH", "Area FIB",
            "Area Fisip", "Area FK", "Area FKIP", "Area FMIPA", "Area FP", "Area FSRD", "Area Teknik",
            "Area Pascasarjana",

            // ----- Gedung & fasilitas umum -----
            "Gedung Rektorat", "Auditorium", "Perpustakaan UNS", "Gedung Akademik", "UPT TIK",
            "UPT Bahasa", "LPPMP", "SPMB", "PPLH", "Biro Kemahasiswaan", "Student Center",
            "Graha UKM", "Masjid Nurul Huda", "GOR UNS", "Stadion UNS", "Javanologi", "Menwa",
            "UNS Inn", "Tower UNS", "Area Danau UNS",

            // ----- Gerbang -----
            "Gerbang Depan", "Gerbang Samping Barat", "Gerbang Samping Timur", "Gerbang Belakang"
    };

    private String building;   // contoh: "Gedung F FMIPA"
    private String room;       // contoh: "Lab Komputer 2"
    private String detail;     // contoh: "Di bawah meja dosen"

    public Location(String building, String room, String detail) {
        this.building = building;
        this.room = room;
        this.detail = detail;
    }

    public String getBuilding() { return building; }
    public String getRoom()     { return room; }
    public String getDetail()   { return detail; }

    public void setBuilding(String building) { this.building = building; }
    public void setRoom(String room)         { this.room = room; }
    public void setDetail(String detail)     { this.detail = detail; }

    /** Versi singkat untuk ditampilkan di tabel. */
    public String getShortText() {
        if (room == null || room.isBlank()) return building;
        return building + " - " + room;
    }

    /** Versi lengkap untuk panel detail. */
    @Override
    public String toString() {
        String text = getShortText();
        if (detail != null && !detail.isBlank()) text += " (" + detail + ")";
        return text;
    }
}
