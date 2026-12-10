package com.cekdulu.adapter.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.cekdulu.domain.entity.JenisPenipuan;
import com.cekdulu.domain.entity.KartuEdukasi;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IKartuEdukasiRepository;

@Repository
public class JdbcKartuEdukasiRepository implements IKartuEdukasiRepository {
    private static final RowMapper<KartuEdukasi> ROW_MAPPER = (resultSet, rowNumber) ->
            KartuEdukasi.fromPersistence(
                    resultSet.getLong("id"),
                    JenisPenipuan.valueOf(resultSet.getString("jenis_penipuan")),
                    resultSet.getString("judul"),
                    resultSet.getString("isi"),
                    resultSet.getBoolean("aktif"));

    private final JdbcTemplate jdbcTemplate;

    public JdbcKartuEdukasiRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public KartuEdukasi save(KartuEdukasi kartu) {
        if (kartu.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO kartu_edukasi (jenis_penipuan, judul, isi, aktif) "
                                + "VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, kartu.getJenisPenipuan().name());
                statement.setString(2, kartu.getJudul());
                statement.setString(3, kartu.getIsi());
                statement.setBoolean(4, kartu.isAktif());
                return statement;
            }, keyHolder);
            Number generatedId = keyHolder.getKey();
            if (generatedId == null) {
                throw new IllegalStateException("Database tidak mengembalikan ID kartu edukasi");
            }
            return KartuEdukasi.fromPersistence(
                    generatedId.longValue(),
                    kartu.getJenisPenipuan(),
                    kartu.getJudul(),
                    kartu.getIsi(),
                    kartu.isAktif());
        }

        int updated = jdbcTemplate.update(
                "UPDATE kartu_edukasi SET jenis_penipuan = ?, judul = ?, isi = ?, aktif = ? "
                        + "WHERE id = ?",
                kartu.getJenisPenipuan().name(),
                kartu.getJudul(),
                kartu.getIsi(),
                kartu.isAktif(),
                kartu.getId());
        if (updated == 0) {
            throw new EntityNotFoundException("Kartu edukasi tidak ditemukan");
        }
        return kartu;
    }

    @Override
    public Optional<KartuEdukasi> findById(Long id) {
        return queryOne("SELECT * FROM kartu_edukasi WHERE id = ?", id);
    }

    @Override
    public List<KartuEdukasi> findAll() {
        return jdbcTemplate.query("SELECT * FROM kartu_edukasi ORDER BY id DESC", ROW_MAPPER);
    }

    @Override
    public void deleteById(Long id) {
        if (jdbcTemplate.update("DELETE FROM kartu_edukasi WHERE id = ?", id) == 0) {
            throw new EntityNotFoundException("Kartu edukasi tidak ditemukan");
        }
    }

    @Override
    public List<KartuEdukasi> findAktif() {
        return jdbcTemplate.query(
                "SELECT * FROM kartu_edukasi WHERE aktif = TRUE ORDER BY id DESC",
                ROW_MAPPER);
    }

    private Optional<KartuEdukasi> queryOne(String sql, Object... parameters) {
        return jdbcTemplate.query(sql, ROW_MAPPER, parameters).stream().findFirst();
    }
}
