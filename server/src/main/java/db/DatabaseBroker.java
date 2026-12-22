package db;

import common.domain.*;
import common.dto.TrkaDTO;
import org.sqlite.SQLiteConfig;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public enum DatabaseBroker {
    INSTANCE;
    private Connection conn;

    private final Path DB_PATH = Path.of(
            System.getProperty("user.home"),
            ".rmt",
            "maraton.db"
    );

    public void init() throws IOException {
        Files.createDirectories(DB_PATH.getParent());

        if(Files.notExists(DB_PATH)) {
            try(var in = DatabaseBroker.class
                    .getResourceAsStream("/template.db");) {

                if(in == null) {
                    throw new FileNotFoundException("Template database file missing");
                }

                Files.copy(in, DB_PATH);
            }
        }
    }

    public void connect() throws SQLException {
        var config = new SQLiteConfig();
        config.enforceForeignKeys(true);

        conn = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH,
                config.toProperties());
    }

    public void disconnect() throws SQLException {
        if(conn != null)
            conn.close();
    }

    public void beginTransaction() throws SQLException {
        if(conn != null)
            conn.setAutoCommit(false);
        else
            throw new RuntimeException("Attempted to begin transaction without an initialized connection");
    }

    public void commit() throws SQLException {
        if(conn != null)
            conn.commit();
        else
            throw new RuntimeException("Attempted to commit transaction without an initialized connection");
    }

    public void rollback() throws SQLException {
        if(conn != null)
            conn.rollback();
        else
            throw new RuntimeException("Attempted to rollback transaction without an initialized connection");
    }

    public synchronized <T> T executeTransaction(Transaction<T> transaction) throws Exception {
        connect();

        T result;

        try {

            beginTransaction();

            result = transaction.execute();

            commit();

        } catch (Exception e) {
            rollback();
            throw e;
        } finally {
            disconnect();
        }

        return result;
    }

    public List<TrkaDTO> getAllTrka() throws SQLException {
        return getAllTrka(null);
    }

    public List<TrkaDTO> getAllTrka(Long izuzetaPrijavaID) throws SQLException {
        String query = """
                SELECT t.trka_id, t.naziv, t.vreme_odrzavanja, t.max_mesta,
                       t.max_mesta - COUNT(p.prijava_id) FILTER (WHERE r.start_paket IS NOT 'VIP') AS slobodna_mesta,
                       5 - COUNT(*) FILTER (WHERE r.start_paket = 'VIP') AS slobodna_vip_mesta
                FROM Trka t
                LEFT JOIN Prijava p ON p.trka_id = t.trka_id AND p.prijava_id IS NOT ?
                LEFT JOIN RegistrovanaPrijava r ON r.prijava_id = p.prijava_id
                GROUP BY t.trka_id, t.naziv, t.vreme_odrzavanja, t.max_mesta
                """;
        List<TrkaDTO> trke = new ArrayList<>();

        try (var statement = conn.prepareStatement(query)) {
            statement.setObject(1, izuzetaPrijavaID);
            try (var rs = statement.executeQuery()) {
                while (rs.next()) {
                    Trka trka = new Trka(rs.getInt("max_mesta"), LocalDateTime.parse(rs.getString("vreme_odrzavanja")),
                            rs.getString("naziv"), rs.getLong("trka_id"));
                    trke.add(new TrkaDTO(trka, rs.getInt("slobodna_mesta"), rs.getInt("slobodna_vip_mesta")));
                }
            }
        }

        return trke;
    }

    public Gradjanin getGradjanin(JMBG jmbg) throws SQLException {
        try (var stmt = conn.prepareStatement("SELECT ime, prezime FROM Gradjanin WHERE jmbg = ?")) {
            stmt.setString(1, jmbg.toString());
            try (var rs = stmt.executeQuery()) {
                if (!rs.next()) return null;
                return new Gradjanin(jmbg, rs.getString("ime"), rs.getString("prezime"));
            }
        }
    }

    public Korisnik getKorisnik(String username, String password) throws SQLException {
        String query = """
                SELECT k.korisnik_id, k.username, k.email, g.jmbg, g.ime, g.prezime
                FROM Korisnik k
                JOIN Gradjanin g ON g.jmbg = k.jmbg
                WHERE k.username = ? AND k.password = ?
                """;
        try (var stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            try (var rs = stmt.executeQuery()) {
                if (!rs.next()) return null;

                Gradjanin gradjanin = new Gradjanin(new JMBG(rs.getString("jmbg")),
                        rs.getString("ime"), rs.getString("prezime"));
                return new Korisnik(rs.getLong("korisnik_id"), rs.getString("username"), null,
                        new Email(rs.getString("email")), gradjanin);
            }
        }
    }

    public boolean postojiUsername(String username) throws SQLException {
        try (var stmt = conn.prepareStatement("SELECT 1 FROM Korisnik WHERE username = ?")) {
            stmt.setString(1, username);
            try (var rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean postojiKorisnik(JMBG jmbg) throws SQLException {
        try (var stmt = conn.prepareStatement("SELECT 1 FROM Korisnik WHERE jmbg = ?")) {
            stmt.setString(1, jmbg.toString());
            try (var rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insertKorisnik(Korisnik korisnik) throws SQLException {
        String query = "INSERT INTO Korisnik (username, password, email, jmbg) VALUES (?, ?, ?, ?)";
        try (var stmt = conn.prepareStatement(query)) {
            stmt.setString(1, korisnik.getUsername());
            stmt.setString(2, korisnik.getPassword());
            stmt.setString(3, korisnik.getEmail().toString());
            stmt.setString(4, korisnik.getGradjanin().getJmbg().toString());
            stmt.executeUpdate();
        }
    }

    public boolean imaPrijavu(JMBG jmbg, LocalDate datum, Long izuzetaPrijavaID) throws SQLException {
        String query = """
                SELECT 1 FROM Prijava p
                JOIN Trka t ON t.trka_id = p.trka_id
                LEFT JOIN AnonimnaPrijava a ON a.prijava_id = p.prijava_id
                LEFT JOIN RegistrovanaPrijava r ON r.prijava_id = p.prijava_id
                LEFT JOIN Korisnik k ON k.korisnik_id = r.korisnik_id
                WHERE date(t.vreme_odrzavanja) = ? AND (a.jmbg = ? OR k.jmbg = ?)
                AND p.prijava_id IS NOT ?
                LIMIT 1
                """;
        try (var stmt = conn.prepareStatement(query)) {
            stmt.setString(1, datum.toString());
            stmt.setString(2, jmbg.toString());
            stmt.setString(3, jmbg.toString());
            stmt.setObject(4, izuzetaPrijavaID);
            try (var rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int getSledeciStartniBroj(long trkaID) throws SQLException {
        String query = "SELECT COALESCE(MAX(startni_broj), 0) + 1 FROM Prijava WHERE trka_id = ?";
        try (var stmt = conn.prepareStatement(query)) {
            stmt.setLong(1, trkaID);
            try (var rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void insertPrijava(Prijava prijava) throws SQLException {
        String query = """
                INSERT INTO Prijava (startni_broj, velicina_majice, datum_prijave, trka_id)
                VALUES (?, ?, ?, ?) RETURNING prijava_id
                """;
        try (var stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, prijava.getStartniBroj());
            stmt.setString(2, prijava.getVelicinaMajice().name());
            stmt.setString(3, prijava.getDatumPrijave().toString());
            stmt.setLong(4, prijava.getTrka().getTrkaID());
            try (var rs = stmt.executeQuery()) {
                rs.next();
                prijava.setPrijavaID(rs.getLong(1));
            }
        }
    }

    public void insertAnonimnaPrijava(AnonimnaPrijava prijava) throws SQLException {
        insertPrijava(prijava);

        String anonimna = "INSERT INTO AnonimnaPrijava (prijava_id, email, jmbg) VALUES (?, ?, ?)";
        try (var stmt = conn.prepareStatement(anonimna)) {
            stmt.setLong(1, prijava.getPrijavaID());
            stmt.setString(2, prijava.getEmail().toString());
            stmt.setString(3, prijava.getGradjanin().getJmbg().toString());
            stmt.executeUpdate();
        }
    }

    public void insertRegistrovanaPrijava(RegistrovanaPrijava prijava) throws SQLException {
        insertPrijava(prijava);

        String query = "INSERT INTO RegistrovanaPrijava (prijava_id, start_paket, korisnik_id) VALUES (?, ?, ?)";
        try (var stmt = conn.prepareStatement(query)) {
            stmt.setLong(1, prijava.getPrijavaID());
            stmt.setString(2, prijava.getStartPaket().name());
            stmt.setLong(3, prijava.getKorisnik().getKorisnikID());
            stmt.executeUpdate();
        }
    }

    public void updateRegistrovanaPrijava(RegistrovanaPrijava prijava) throws SQLException {
        String query = "UPDATE Prijava SET trka_id = ?, startni_broj = ?, velicina_majice = ? WHERE prijava_id = ?";
        try (var stmt = conn.prepareStatement(query)) {
            stmt.setLong(1, prijava.getTrka().getTrkaID());
            stmt.setInt(2, prijava.getStartniBroj());
            stmt.setString(3, prijava.getVelicinaMajice().name());
            stmt.setLong(4, prijava.getPrijavaID());
            stmt.executeUpdate();
        }

        String paket = "UPDATE RegistrovanaPrijava SET start_paket = ? WHERE prijava_id = ?";
        try (var stmt = conn.prepareStatement(paket)) {
            stmt.setString(1, prijava.getStartPaket().name());
            stmt.setLong(2, prijava.getPrijavaID());
            stmt.executeUpdate();
        }
    }

    public void deletePrijava(long prijavaID) throws SQLException {
        try (var stmt = conn.prepareStatement("DELETE FROM Prijava WHERE prijava_id = ?")) {
            stmt.setLong(1, prijavaID);
            if (stmt.executeUpdate() != 1)
                throw new SQLException("Prijava nije obrisana.");
        }
    }

    public List<Prijava> getPrijave(JMBG jmbg, Email email) throws SQLException {
        String query = """
                SELECT p.prijava_id, p.startni_broj, p.velicina_majice, p.datum_prijave,
                       t.trka_id, t.naziv, t.vreme_odrzavanja, t.max_mesta, g.ime, g.prezime,
                       u.korisnik_id, u.username, u.start_paket
                FROM (
                    SELECT a.prijava_id, a.jmbg, a.email, NULL AS korisnik_id, NULL AS username, NULL AS start_paket
                    FROM AnonimnaPrijava a
                    UNION ALL
                    SELECT r.prijava_id, k.jmbg, k.email, k.korisnik_id, k.username, r.start_paket
                    FROM RegistrovanaPrijava r
                    JOIN Korisnik k ON k.korisnik_id = r.korisnik_id
                ) u
                JOIN Prijava p ON p.prijava_id = u.prijava_id
                JOIN Trka t ON t.trka_id = p.trka_id
                JOIN Gradjanin g ON g.jmbg = u.jmbg
                WHERE u.jmbg = ? AND u.email = ?
                ORDER BY p.datum_prijave DESC
                """;
        List<Prijava> prijave = new ArrayList<>();

        try (var statement = conn.prepareStatement(query)) {
            statement.setString(1, jmbg.toString());
            statement.setString(2, email.toString());

            try (var rs = statement.executeQuery()) {
                while (rs.next()) {
                    Gradjanin gradjanin = new Gradjanin(jmbg, rs.getString("ime"), rs.getString("prezime"));
                    Trka trka = new Trka(rs.getInt("max_mesta"), LocalDateTime.parse(rs.getString("vreme_odrzavanja")),
                            rs.getString("naziv"), rs.getLong("trka_id"));
                    long prijavaID = rs.getLong("prijava_id");
                    int startniBroj = rs.getInt("startni_broj");
                    Velicina velicina = Velicina.valueOf(rs.getString("velicina_majice"));
                    LocalDateTime datum = LocalDateTime.parse(rs.getString("datum_prijave"));

                    Prijava prijava;
                    long korisnikID = rs.getLong("korisnik_id");
                    if (rs.wasNull()) {
                        prijava = new AnonimnaPrijava(prijavaID, startniBroj, velicina, datum, trka, email, gradjanin);
                    } else {
                        Korisnik korisnik = new Korisnik(korisnikID, rs.getString("username"), null, email, gradjanin);
                        StartPaket paket = StartPaket.valueOf(rs.getString("start_paket"));
                        prijava = new RegistrovanaPrijava(prijavaID, startniBroj, velicina, datum, trka, paket, korisnik);
                    }

                    prijave.add(prijava);
                }
            }
        }

        return prijave;
    }
}
