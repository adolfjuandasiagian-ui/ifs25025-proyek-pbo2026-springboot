package com.cekdulu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {
    @TempDir
    Path tempDirectory;

    @Test
    void loadsQuotedValuesAndPreservesExistingProperties() throws IOException {
        String loadedKey = "CEKDULU_TEST_" + UUID.randomUUID().toString().replace("-", "");
        String existingKey = loadedKey + "_EXISTING";
        System.setProperty(existingKey, "existing");
        Path envFile = tempDirectory.resolve("isolated.env");
        Files.writeString(envFile, "# comment\n\n" + loadedKey + " = 'value=with-equals'\n"
                + existingKey + "=replacement\n");
        try {
            DotEnv.load(envFile);
            assertEquals("value=with-equals", System.getProperty(loadedKey));
            assertEquals("existing", System.getProperty(existingKey));
        } finally {
            System.clearProperty(loadedKey);
            System.clearProperty(existingKey);
        }
    }

    @Test
    void ignoresMissingFileAndRejectsInvalidFormat() throws IOException {
        DotEnv.load(tempDirectory.resolve("missing.env"));
        Path envFile = tempDirectory.resolve("invalid.env");
        Files.writeString(envFile, "INVALID_LINE\n");

        assertThrows(IllegalArgumentException.class, () -> DotEnv.load(envFile));
    }

    @Test
    void reportsReadFailures() {
        assertThrows(IllegalStateException.class, () -> DotEnv.load(tempDirectory));
    }
}
