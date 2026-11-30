package model;

import java.awt.Point;
import java.util.HashMap;

/**
 * Menyimpan posisi (x, y) setiap lokasi di gambar peta kampus (src/images/peta_uns.png).
 */
public class CampusMap {
    private HashMap<String, Point> titik = new HashMap<>();

    public CampusMap() {
        // Fakultas
        titik.put("Area Fapet", new Point(715, 615));
        titik.put("Area Fapsi", new Point(500, 378));
        titik.put("Area Fatisda", new Point(538, 475));
        titik.put("Area FEB", new Point(130, 452));
        titik.put("Area FH", new Point(250, 392));
        titik.put("Area FIB", new Point(268, 605));
        titik.put("Area Fisip", new Point(98, 348));
        titik.put("Area FK", new Point(585, 448));
        titik.put("Area FKIP", new Point(345, 230));
        titik.put("Area FMIPA", new Point(595, 548));
        titik.put("Area FP", new Point(538, 648));
        titik.put("Area FSRD", new Point(290, 526));
        titik.put("Area Teknik", new Point(200, 698));
        titik.put("Area Pascasarjana", new Point(360, 325));

        // Gedung dan fasilitas umum
        titik.put("Gedung Rektorat", new Point(400, 660));
        titik.put("Auditorium", new Point(400, 608));
        titik.put("Perpustakaan UNS", new Point(418, 505));
        titik.put("Gedung Akademik", new Point(505, 798));
        titik.put("UPT TIK", new Point(403, 420));
        titik.put("UPT Bahasa", new Point(202, 545));
        titik.put("LPPMP", new Point(305, 790));
        titik.put("SPMB", new Point(440, 775));
        titik.put("PPLH", new Point(593, 793));
        titik.put("Biro Kemahasiswaan", new Point(485, 135));
        titik.put("Student Center", new Point(483, 192));
        titik.put("Graha UKM", new Point(562, 180));
        titik.put("Masjid Nurul Huda", new Point(372, 148));
        titik.put("GOR UNS", new Point(612, 252));
        titik.put("Stadion UNS", new Point(520, 278));
        titik.put("Javanologi", new Point(710, 272));
        titik.put("Menwa", new Point(457, 865));
        titik.put("UNS Inn", new Point(307, 885));
        titik.put("Tower UNS", new Point(215, 960));
        titik.put("Area Danau UNS", new Point(535, 725));

        // Gerbang
        titik.put("Gerbang Depan", new Point(345, 955));
        titik.put("Gerbang Samping Barat", new Point(155, 238));
        titik.put("Gerbang Samping Timur", new Point(715, 205));
        titik.put("Gerbang Belakang", new Point(440, 45));

        // Pos pengambilan barang temuan
        titik.put("Pos Satpam Gerbang Belakang", new Point(434, 140));
        titik.put("Pos Satpam Gerbang Depan", new Point(375, 925));
        titik.put("Pos Utara", new Point(387, 386));
        titik.put("Pos Selatan", new Point(353, 633));
        titik.put("Pos Barat", new Point(167, 374));
        titik.put("Pos Timur", new Point(603, 388));
    }

    /** Mengembalikan posisi lokasi, atau null jika lokasi tidak ada di peta. */
    public Point getTitik(String namaLokasi) {
        return titik.get(namaLokasi);
    }

    public HashMap<String, Point> getSemuaTitik() {
        return titik;
    }

    /**
     * Mencari pos pengambilan yang paling dekat dengan sebuah lokasi.
     * Jarak dihitung lurus antar titik di peta. Jika lokasi tidak ada di peta,
     * hasilnya pos pertama di daftar.
     */
    public String cariPosTerdekat(String namaLokasi) {
        Point lokasi = getTitik(namaLokasi);
        if (lokasi == null) return FoundItem.ADMIN_POSTS[0];

        String posTerdekat = FoundItem.ADMIN_POSTS[0];
        double jarakTerkecil = Double.MAX_VALUE;
        for (String pos : FoundItem.ADMIN_POSTS) {
            Point titikPos = getTitik(pos);
            if (titikPos == null) continue;
            double jarak = lokasi.distance(titikPos);
            if (jarak < jarakTerkecil) {
                jarakTerkecil = jarak;
                posTerdekat = pos;
            }
        }
        return posTerdekat;
    }

    /** true jika nama ini adalah pos pengambilan (bukan lokasi biasa). */
    public boolean isPos(String nama) {
        for (String pos : FoundItem.ADMIN_POSTS) {
            if (pos.equals(nama)) return true;
        }
        return false;
    }
}
