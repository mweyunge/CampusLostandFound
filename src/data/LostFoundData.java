package data;

import model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Pusat pengelolaan data aplikasi (pengganti database).
 * - Akun disimpan langsung di kode (simulasi akun SSO kampus).
 * - Barang disimpan di ArrayList dan otomatis ditulis ke file items.csv
 *   setiap ada perubahan, lalu dibaca lagi saat aplikasi dibuka.
 */
public class LostFoundData implements Searchable {

    private static final String SEPARATOR = ";";

    private final File file;
    private final List<Account> accounts = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private int nextId = 1;

    public LostFoundData(String fileName) {
        this.file = new File(fileName);
        createAccounts();
        if (file.exists()) {
            loadFromFile();
        } else {
            createSampleData();   // pertama kali dibuka: isi data contoh
            saveToFile();
        }
    }

    // =====================================================================
    // AKUN
    // =====================================================================

    private void createAccounts() {
        accounts.add(new Admin("admin01", "admin123", "Pak Kokoro ", "ADM-001"));
        accounts.add(new Admin("admin02", "admin123", "Bu Sarasa ", "ADM-002"));
        accounts.add(new Student("L0125117", "123456", "Nichole Swish", "081300000001"));
        accounts.add(new Student("L0125137", "123456", "Louis Frenchio", "081300000002"));
        accounts.add(new Student("L0125099", "123456", "Chaca Joyful", "081300000003"));
    }

    /** Mengembalikan akun jika username & password cocok, selain itu null. */
    public Account login(String username, String password) {
        for (Account acc : accounts) {
            if (acc.getUsername().equalsIgnoreCase(username.trim()) && acc.checkPassword(password)) {
                return acc;
            }
        }
        return null;
    }

    public Account findAccount(String username) {
        for (Account acc : accounts) {
            if (acc.getUsername().equalsIgnoreCase(username)) return acc;
        }
        return null;
    }

    // =====================================================================
    // BARANG
    // =====================================================================

    /** Menambah laporan baru, memberi ID otomatis, lalu menyimpan ke file. */
    public void addItem(Item item) {
        item.setId(nextId++);
        items.add(item);
        saveToFile();
    }

    /** Pencarian sederhana berdasarkan nama (implementasi interface Searchable). */
    @Override
    public List<Item> searchByName(String keyword) {
        List<Item> result = new ArrayList<>();
        String key = keyword.trim().toLowerCase();
        for (Item item : items) {
            if (item.getName().toLowerCase().contains(key)) result.add(item);
        }
        return result;
    }

    /**
     * Pencarian dengan filter.
     * @param keyword    kata kunci nama (boleh kosong)
     * @param type       "LOST", "FOUND", atau null untuk semua
     * @param building   nama gedung, atau null untuk semua lokasi
     * @param category   kategori, atau null untuk semua
     * @param status     status, atau null untuk semua
     * @param newestFirst true = tanggal terbaru di atas
     */
    public List<Item> search(String keyword, String type, String building, Category category,
                             ItemStatus status, boolean newestFirst) {
        List<Item> result = new ArrayList<>();
        for (Item item : searchByName(keyword == null ? "" : keyword)) {
            if (type != null && !item.getType().equals(type)) continue;
            if (building != null && !item.getLocation().getBuilding().equalsIgnoreCase(building)) continue;
            if (category != null && item.getCategory() != category) continue;
            if (status == ItemStatus.OPEN && !item.isOpen()) continue;
            if (status != null && status != ItemStatus.OPEN && item.getStatus() != status) continue;
            result.add(item);
        }
        sortByDate(result, newestFirst);
        return result;
    }

    /** Salinan semua laporan (dipakai halaman peta untuk menghitung jumlah per lokasi). */
    public List<Item> getAllItems() {
        return new ArrayList<>(items);
    }

    /** Semua laporan milik satu pengguna. */
    public List<Item> getItemsByReporter(String username) {
        List<Item> result = new ArrayList<>();
        for (Item item : items) {
            if (item.getReporterUsername().equalsIgnoreCase(username)) result.add(item);
        }
        sortByDate(result, true);
        return result;
    }

    /** Admin mencatat serah terima: barang kembali ke pemilik (NIM penerima + tanggal). */
    public boolean markAsReturned(Item item, String receivedBy, LocalDate returnedDate) {
        if (!item.isOpen()) return false;
        item.markAsReturned(receivedBy, returnedDate);
        saveToFile();
        return true;
    }

    /** Admin menandai barang hilang sudah ditemukan, bisa diambil di pos tertentu. */
    public void markAsFound(LostItem item, String pos) {
        item.markAsFound(pos);
        saveToFile();
    }

    /** Dipanggil setelah admin mengedit laporan, supaya perubahan tersimpan ke CSV. */
    public void updateItem(Item item) {
        saveToFile();
    }

    public void deleteItem(Item item) {
        items.remove(item);
        saveToFile();
    }

    private void sortByDate(List<Item> list, boolean newestFirst) {
        Comparator<Item> byDate = Comparator.comparing(Item::getDate).thenComparing(Item::getId);
        list.sort(newestFirst ? byDate.reversed() : byDate);
    }

    // =====================================================================
    // SIMPAN & BACA FILE CSV
    // =====================================================================

    /**
     * Format satu baris:
     * id;type;name;category;description;building;room;detail;date;status;reporter;extra;receivedBy;returnedDate
     */
    private void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            bw.write("id;type;name;category;description;building;room;detail;date;status;reporter;extra;receivedBy;returnedDate");
            bw.newLine();
            for (Item item : items) {
                Location loc = item.getLocation();
                String[] cols = {
                    String.valueOf(item.getId()),
                    item.getType(),
                    item.getName(),
                    item.getCategory().name(),
                    item.getDescription(),
                    loc.getBuilding(),
                    loc.getRoom(),
                    loc.getDetail(),
                    item.getDate().toString(),          // format yyyy-MM-dd
                    item.getStatus().name(),
                    item.getReporterUsername(),
                    item.getExtraData(),
                    item.getReceivedBy(),
                    item.getReturnedDate() == null ? "" : item.getReturnedDate().toString()
                };
                for (int i = 0; i < cols.length; i++) {
                    if (i > 0) bw.write(SEPARATOR);
                    bw.write(clean(cols[i]));
                }
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line = br.readLine();   // lewati baris judul
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    Item item = parseLine(line);
                    items.add(item);
                    nextId = Math.max(nextId, item.getId() + 1);
                } catch (Exception e) {
                    System.err.println("Baris dilewati (format salah): " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca data: " + e.getMessage());
        }
    }

    /** Mengubah satu baris CSV menjadi objek LostItem / FoundItem. */
    private Item parseLine(String line) {
        String[] k = line.split(SEPARATOR, -1);
        int id = Integer.parseInt(k[0]);
        String type = k[1];
        String name = k[2];
        Category category = Category.valueOf(k[3]);
        String description = k[4];
        Location location = new Location(k[5], k[6], k[7]);
        LocalDate date = LocalDate.parse(k[8]);
        ItemStatus status = ItemStatus.valueOf(k[9]);
        String reporter = k[10];
        String extra = k.length > 11 ? k[11] : "";

        // Kolom "type" menentukan objek subclass mana yang dibuat
        Item item;
        if (type.equals("FOUND")) {
            item = new FoundItem(id, name, category, description, location, date, status, reporter, extra);
        } else {
            item = new LostItem(id, name, category, description, location, date, status, reporter, extra);
        }

        // data serah terima (kolom baru, boleh tidak ada di file versi lama)
        if (k.length > 13) {
            item.setReceivedBy(k[12]);
            if (!k[13].isBlank()) item.setReturnedDate(LocalDate.parse(k[13]));
        }
        return item;
    }

    /** Menghapus karakter yang bisa merusak format CSV. */
    private String clean(String text) {
        if (text == null) return "";
        return text.replace(SEPARATOR, ",").replace("\r", " ").replace("\n", " ").trim();
    }

    // =====================================================================
    // DATA CONTOH
    // =====================================================================

    private void createSampleData() {
        LocalDate today = LocalDate.now();
        CampusMap peta = new CampusMap();   // untuk memilih pos pengambilan terdekat

        // ----- Barang temuan -----
        addFound("Tumbler biru", Category.BOTOL_WADAH, "Tumbler stainless 750 ml warna biru",
                "Area FMIPA", "Lab Komputer 2", "Di bawah meja dosen", today.minusDays(1), "L0125117", peta);
        addFound("Dompet hitam", Category.DOMPET_UANG, "Dompet kulit hitam, ada beberapa kartu",
                "Perpustakaan UNS", "Lantai 2", "Meja baca nomor 14", today.minusDays(2), "L0125099", peta);
        addFound("Payung lipat abu-abu", Category.LAINNYA, "Payung lipat, salah satu rangka bengkok",
                "Area Teknik", "Gedung 1", "Di belakang pintu", today.minusDays(3), "L0125137", peta);
        addFound("Earphone wireless putih", Category.ELEKTRONIK, "Case putih, ada goresan kecil",
                "Area FMIPA", "Gedung B", "Di jendela", today.minusDays(4), "L0125117", peta);
        addFound("Kalkulator Casio", Category.ALAT_TULIS, "Casio fx-991, ada stiker di belakang",
                "Area Teknik", "Ruang 205", "Di laci meja", today.minusDays(8), "L0125099", peta);
        addFound("Flashdisk 32GB", Category.ELEKTRONIK, "Warna merah, ada gantungan kecil",
                "UPT TIK", "Lab 1", "Di samping komputer", today.minusDays(2), "L0125137", peta);
        addFound("Jaket almamater", Category.PAKAIAN_TAS, "Almamater ukuran M, ada pin di kerah",
                "Area FKIP", "Gedung D", "Di kursi lobi", today.minusDays(5), "L0125117", peta);
        addFound("Kunci kos", Category.KUNCI, "Dua kunci dengan gantungan boneka",
                "Area Fisip", "Gedung 2", "Di depan toilet", today.minusDays(6), "L0125099", peta);
        addFound("Botol minum hijau", Category.BOTOL_WADAH, "Botol plastik hijau, tutup retak",
                "GOR UNS", "Lapangan voli", "Di tribun", today.minusDays(3), "L0125137", peta);
        addFound("Buku Kalkulus", Category.ALAT_TULIS, "Ada nama di halaman pertama",
                "Area FEB", "Ruang 3.1", "Di meja belakang", today.minusDays(12), "L0125117", peta);
        addFound("Charger HP", Category.ELEKTRONIK, "Kepala charger putih, kabel tipe C",
                "Area Fatisda", "Lab Jaringan", "Di stopkontak", today.minusDays(1), "L0125099", peta);
        addFound("Topi hitam", Category.PAKAIAN_TAS, "Topi baseball hitam polos",
                "Stadion UNS", "Tribun timur", "", today.minusDays(9), "L0125137", peta);
        addFound("Kartu Tanda Mahasiswa (KTM)", Category.KARTU_DOKUMEN, "KTM UNS atas nama Sinta, prodi Akuntansi",
                "Masjid Nurul Huda", "Teras depan", "Dekat rak sepatu", today.minusDays(10), "L0125117", peta);
        addFound("Jaket hoodie navy", Category.PAKAIAN_TAS, "Hoodie navy ukuran L",
                "Student Center", "Lantai 1", "Di kursi dekat tangga", today.minusDays(15), "L0125137", peta);

        // ----- Laporan kehilangan -----
        addSample(new LostItem(0, "Kunci motor Honda", Category.KUNCI, "Gantungan kunci warna merah",
                new Location("Area Teknik", "Parkiran motor", "Sekitar baris C"),
                today.minusDays(1), ItemStatus.OPEN, "L0125137"));
        addSample(new LostItem(0, "Charger laptop Lenovo", Category.ELEKTRONIK, "Charger 65W, kabel agak kusut",
                new Location("Perpustakaan UNS", "Lantai 3", "Ruang diskusi 2"),
                today.minusDays(2), ItemStatus.OPEN, "L0125117"));
        addSample(new LostItem(0, "Buku catatan Metode Numerik", Category.ALAT_TULIS, "Sampul hijau",
                new Location("Area FMIPA", "Ruang 201", ""),
                today.minusDays(5), ItemStatus.OPEN, "L0125099"));
        addSample(new LostItem(0, "Jam tangan hitam", Category.AKSESORIS, "Jam digital, tali karet hitam",
                new Location("GOR UNS", "Lapangan basket", "Tribun sisi timur"),
                today.minusDays(9), ItemStatus.RETURNED, "L0125137"));
        addSample(new LostItem(0, "Dompet coklat", Category.DOMPET_UANG, "Dompet lipat coklat",
                new Location("Perpustakaan UNS", "Lantai 1", "Area loker"),
                today.minusDays(4), ItemStatus.OPEN, "L0125099"));
        addSample(new LostItem(0, "HP Android", Category.ELEKTRONIK, "Casing bening, ada stiker kucing",
                new Location("Area FMIPA", "Kantin", ""),
                today.minusDays(3), ItemStatus.OPEN, "L0125117"));
        addSample(new LostItem(0, "Tas laptop hitam", Category.PAKAIAN_TAS, "Tas ransel hitam",
                new Location("Area Teknik", "Gedung 3", "Selasar"),
                today.minusDays(20), ItemStatus.OPEN, "L0125137"));
        addSample(new LostItem(0, "Kacamata", Category.AKSESORIS, "Bingkai hitam, lensa minus",
                new Location("Area Fisip", "Ruang kuliah 1", ""),
                today.minusDays(35), ItemStatus.OPEN, "L0125099"));
    }

    /** Membantu membuat barang temuan contoh, dengan pos pengambilan terdekat dari lokasinya. */
    private void addFound(String name, Category category, String description, String building,
                          String room, String detail, LocalDate date, String reporter, CampusMap peta) {
        String pos = peta.cariPosTerdekat(building);
        addSample(new FoundItem(0, name, category, description, new Location(building, room, detail),
                date, ItemStatus.OPEN, reporter, pos));
    }

    private void addSample(Item item) {
        item.setId(nextId++);
        // barang contoh yang sudah kembali diberi data serah terima
        if (item.getStatus() == ItemStatus.RETURNED) {
            String receiver = item instanceof LostItem ? item.getReporterUsername() : "L0125099";
            item.setReceivedBy(receiver);
            item.setReturnedDate(item.getDate().plusDays(2));
        }
        items.add(item);
    }
}
