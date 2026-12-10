package com.cekdulu.adapter.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.cekdulu.domain.entity.Notifikasi;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.INotifikasiRepository;

@Repository
public class JdbcNotifikasiRepository implements INotifikasiRepository {
    private static final RowMapper<Notifikasi> ROW_MAPPER = (resultSet, rowNumber) ->
            Notifikasi.fromPersistence(
                    resultSet.getLong("id"),
                    resultSet.getString("username"),
                    resultSet.getString("judul"),
                    resultSet.getString("pesan"),
                    resultSet.getString("tautan"),
                    resultSet.getBoolean("dibaca"),
                    resultSet.getTimestamp("dibuat_pada").toInstant());

    private final JdbcTemplate jdbcTemplate;

    public JdbcNotifikasiRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Notifikasi save(Notifikasi notifikasi) {
        if (notifikasi.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO notifikasi "
                                + "(username, judul, pesan, tautan, dibaca, dibuat_pada) "
                                + "VALUES (?, ?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, notifikasi.getUsername());
                statement.setString(2, notifikasi.getJudul());
                statement.setString(3, notifikasi.getPesan());
                statement.setString(4, notifikasi.getTautan());
                statement.setBoolean(5, notifikasi.isDibaca());
                statement.setTimestamp(6, Timestamp.from(notifikasi.getDibuatPada()));
                return statement;
            }, keyHolder);
            Number generatedId = keyHolder.getKey();
            if (generatedId == null) {
                throw new IllegalStateException("Database tidak mengembalikan ID notifikasi");
            }
            return Notifikasi.fromPersistence(
                    generatedId.longValue(),
                    notifikasi.getUsername(),
                    notifikasi.getJudul(),
                    notifikasi.getPesan(),
                    notifikasi.getTautan(),
                    notifikasi.isDibaca(),
                    notifikasi.getDibuatPada());
        }

        int updated = jdbcTemplate.update(
                "UPDATE notifikasi SET username = ?, judul = ?, pesan = ?, tautan = ?, "
                        + "dibaca = ?, dibuat_pada = ? WHERE id = ?",
                notifikasi.getUsername(),
                notifikasi.getJudul(),
                notifikasi.getPesan(),
                notifikasi.getTautan(),
                notifikasi.isDibaca(),
                Timestamp.from(notifikasi.getDibuatPada()),
                notifikasi.getId());
        if (updated == 0) {
            throw new EntityNotFoundException("Notifikasi tidak ditemukan");
        }
        return notifikasi;
    }

    @Override
    public Optional<Notifikasi> findById(Long id) {
        return queryOne("SELECT * FROM notifikasi WHERE id = ?", id);
    }

    @Override
    public List<Notifikasi> findAll() {
        return jdbcTemplate.query(
                "SELECT * FROM notifikasi ORDER BY dibuat_pada DESC, id DESC",
                ROW_MAPPER);
    }

    @Override
    public void deleteById(Long id) {
        if (jdbcTemplate.update("DELETE FROM notifikasi WHERE id = ?", id) == 0) {
            throw new EntityNotFoundException("Notifikasi tidak ditemukan");
        }
    }

    @Override
    public List<Notifikasi> findUntukPengguna(String username) {
        return jdbcTemplate.query(
                "SELECT * FROM notifikasi WHERE username = ? ORDER BY dibuat_pada DESC, id DESC",
                ROW_MAPPER,
                username);
    }

    @Override
    public Optional<Notifikasi> findForUser(Long id, String username) {
        return queryOne(
                "SELECT * FROM notifikasi WHERE id = ? AND username = ?",
                id,
                username);
    }

    private Optional<Notifikasi> queryOne(String sql, Object... parameters) {
        return jdbcTemplate.query(sql, ROW_MAPPER, parameters).stream().findFirst();
    }
}
