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

import com.cekdulu.domain.entity.JenisPenipuan;
import com.cekdulu.domain.entity.PolaPenipuan;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IPolaPenipuanRepository;

@Repository
public class JdbcPolaPenipuanRepository implements IPolaPenipuanRepository {
    private static final RowMapper<PolaPenipuan> ROW_MAPPER = (resultSet, rowNumber) ->
            PolaPenipuan.fromPersistence(
                    resultSet.getLong("id"),
                    JenisPenipuan.valueOf(resultSet.getString("jenis_penipuan")),
                    resultSet.getString("kata_kunci"),
                    resultSet.getString("deskripsi"),
                    resultSet.getBoolean("aktif"),
                    resultSet.getTimestamp("dibuat_pada").toInstant());

    private final JdbcTemplate jdbcTemplate;

    public JdbcPolaPenipuanRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PolaPenipuan save(PolaPenipuan pola) {
        if (pola.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO pola_penipuan "
                                + "(jenis_penipuan, kata_kunci, deskripsi, aktif, dibuat_pada) "
                                + "VALUES (?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, pola.getJenisPenipuan().name());
                statement.setString(2, pola.getKataKunci());
                statement.setString(3, pola.getDeskripsi());
                statement.setBoolean(4, pola.isAktif());
                statement.setTimestamp(5, Timestamp.from(pola.getDibuatPada()));
                return statement;
            }, keyHolder);
            Number generatedId = keyHolder.getKey();
            if (generatedId == null) {
                throw new IllegalStateException("Database tidak mengembalikan ID pola");
            }
            return PolaPenipuan.fromPersistence(
                    generatedId.longValue(),
                    pola.getJenisPenipuan(),
                    pola.getKataKunci(),
                    pola.getDeskripsi(),
                    pola.isAktif(),
                    pola.getDibuatPada());
        }

        int updated = jdbcTemplate.update(
                "UPDATE pola_penipuan SET jenis_penipuan = ?, kata_kunci = ?, "
                        + "deskripsi = ?, aktif = ?, dibuat_pada = ? WHERE id = ?",
                pola.getJenisPenipuan().name(),
                pola.getKataKunci(),
                pola.getDeskripsi(),
                pola.isAktif(),
                Timestamp.from(pola.getDibuatPada()),
                pola.getId());
        if (updated == 0) {
            throw new EntityNotFoundException("Pola penipuan tidak ditemukan");
        }
        return pola;
    }

    @Override
    public Optional<PolaPenipuan> findById(Long id) {
        return queryOne("SELECT * FROM pola_penipuan WHERE id = ?", id);
    }

    @Override
    public List<PolaPenipuan> findAll() {
        return jdbcTemplate.query(
                "SELECT * FROM pola_penipuan ORDER BY id DESC", ROW_MAPPER);
    }

    @Override
    public void deleteById(Long id) {
        if (jdbcTemplate.update("DELETE FROM pola_penipuan WHERE id = ?", id) == 0) {
            throw new EntityNotFoundException("Pola penipuan tidak ditemukan");
        }
    }

    @Override
    public List<PolaPenipuan> findAktif() {
        return jdbcTemplate.query(
                "SELECT * FROM pola_penipuan WHERE aktif = TRUE ORDER BY id DESC",
                ROW_MAPPER);
    }

    private Optional<PolaPenipuan> queryOne(String sql, Object... parameters) {
        return jdbcTemplate.query(sql, ROW_MAPPER, parameters).stream().findFirst();
    }
}
