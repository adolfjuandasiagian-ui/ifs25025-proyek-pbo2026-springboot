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
import org.springframework.transaction.annotation.Transactional;

import com.cekdulu.domain.entity.JenisInput;
import com.cekdulu.domain.entity.RiwayatPeriksa;
import com.cekdulu.domain.entity.TingkatRisiko;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IRiwayatRepository;

@Repository
public class JdbcRiwayatRepository implements IRiwayatRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcRiwayatRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public RiwayatPeriksa save(RiwayatPeriksa riwayat) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO riwayat_periksa "
                            + "(username, jenis, isi, skor, tingkat_risiko, penjelasan, dibuat_pada) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, riwayat.getUsername());
            statement.setString(2, riwayat.getJenis().name());
            statement.setString(3, riwayat.getIsi());
            statement.setDouble(4, riwayat.getSkor());
            statement.setString(5, riwayat.getTingkatRisiko().name());
            statement.setString(6, riwayat.getPenjelasan());
            statement.setTimestamp(7, Timestamp.from(riwayat.getDibuatPada()));
            return statement;
        }, keyHolder);
        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("Database tidak mengembalikan ID riwayat");
        }

        List<String> indikator = riwayat.getIndikator();
        if (!indikator.isEmpty()) {
            jdbcTemplate.batchUpdate(
                    "INSERT INTO riwayat_indikator (riwayat_id, indikator) VALUES (?, ?)",
                    indikator,
                    50,
                    (statement, value) -> {
                        statement.setLong(1, generatedId.longValue());
                        statement.setString(2, value);
                    });
        }
        return restore(generatedId.longValue(), riwayat, riwayat.getDibuatPada());
    }

    @Override
    public Optional<RiwayatPeriksa> findById(Long id) {
        return queryOne("SELECT * FROM riwayat_periksa WHERE id = ?", id);
    }

    @Override
    public List<RiwayatPeriksa> findAll() {
        return jdbcTemplate.query(
                "SELECT * FROM riwayat_periksa ORDER BY dibuat_pada DESC, id DESC",
                rowMapper());
    }

    @Override
    public List<RiwayatPeriksa> findForUser(String username) {
        return jdbcTemplate.query(
                "SELECT * FROM riwayat_periksa WHERE username = ? "
                        + "ORDER BY dibuat_pada DESC, id DESC",
                rowMapper(),
                username);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM riwayat_indikator WHERE riwayat_id = ?", id);
        if (jdbcTemplate.update("DELETE FROM riwayat_periksa WHERE id = ?", id) == 0) {
            throw new EntityNotFoundException("Riwayat pemeriksaan tidak ditemukan");
        }
    }

    @Override
    @Transactional
    public boolean deleteForUser(Long id, String username) {
        List<Long> matches = jdbcTemplate.query(
                "SELECT id FROM riwayat_periksa WHERE id = ? AND username = ?",
                (resultSet, rowNumber) -> resultSet.getLong("id"),
                id,
                username);
        if (matches.isEmpty()) {
            return false;
        }
        jdbcTemplate.update("DELETE FROM riwayat_indikator WHERE riwayat_id = ?", id);
        return jdbcTemplate.update(
                "DELETE FROM riwayat_periksa WHERE id = ? AND username = ?",
                id,
                username) > 0;
    }

    private Optional<RiwayatPeriksa> queryOne(String sql, Object... parameters) {
        return jdbcTemplate.query(sql, rowMapper(), parameters).stream().findFirst();
    }

    private RowMapper<RiwayatPeriksa> rowMapper() {
        return (resultSet, rowNumber) -> {
            long id = resultSet.getLong("id");
            List<String> indikator = jdbcTemplate.query(
                    "SELECT indikator FROM riwayat_indikator WHERE riwayat_id = ? ORDER BY indikator",
                    (indicatorRow, index) -> indicatorRow.getString("indikator"),
                    id);
            return new RiwayatPeriksa(
                    id,
                    resultSet.getString("username"),
                    JenisInput.valueOf(resultSet.getString("jenis")),
                    resultSet.getString("isi"),
                    resultSet.getDouble("skor"),
                    TingkatRisiko.valueOf(resultSet.getString("tingkat_risiko")),
                    indikator,
                    resultSet.getString("penjelasan"),
                    resultSet.getTimestamp("dibuat_pada").toInstant());
        };
    }

    private RiwayatPeriksa restore(Long id, RiwayatPeriksa source, java.time.Instant createdAt) {
        return new RiwayatPeriksa(
                id,
                source.getUsername(),
                source.getJenis(),
                source.getIsi(),
                source.getSkor(),
                source.getTingkatRisiko(),
                source.getIndikator(),
                source.getPenjelasan(),
                createdAt);
    }
}
