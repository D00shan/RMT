package db;

import common.domain.Trka;
import common.dto.TrkaDTO;
import org.sqlite.SQLiteConfig;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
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
        String query = """
                SELECT t.trka_id, t.naziv, t.vreme_odrzavanja, t.max_mesta,
                       t.max_mesta - COUNT(p.prijava_id) AS slobodna_mesta
                FROM Trka t
                LEFT JOIN Prijava p ON p.trka_id = t.trka_id
                GROUP BY t.trka_id, t.naziv, t.vreme_odrzavanja, t.max_mesta
                """;
        List<TrkaDTO> trke = new ArrayList<>();


        try(var statement = conn.createStatement();
            var rs = statement.executeQuery(query)) {

            while (rs.next()) {
                Trka trka = new Trka(rs.getInt("max_mesta"), LocalDateTime.parse(rs.getString("vreme_odrzavanja")), rs.getString("naziv"), rs.getLong("trka_id"));

                trke.add(new TrkaDTO(trka, rs.getInt("slobodna_mesta")));
            }

        }

        return trke;
    }
}
