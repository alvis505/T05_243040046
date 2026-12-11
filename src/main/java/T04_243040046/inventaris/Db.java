package T04_243040046.inventaris;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Db {
    private Db() { }

    private static String wajibEnv(String nama) {
        String nilai = System.getenv(nama);
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Konfigurasi environment belum diisi: " + nama);
        }
        return nilai;
    }

    public static Connection buka() throws SQLException {
        String url = wajibEnv("PP2_DB_URL");
        String user = wajibEnv("PP2_DB_USER");
        String password = wajibEnv("PP2_DB_PASSWORD");
        return DriverManager.getConnection(url, user, password);
    }
}