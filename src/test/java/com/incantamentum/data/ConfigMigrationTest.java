package com.incantamentum.data;

import com.incantamentum.core.Mode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Importación de la configuración de EnchantCalc ({@code enchantcalc.json}) a Incantamentum. */
class ConfigMigrationTest {
    private static final String LEGACY_JSON = """
        {
          "mode": "EXPERIENCE",
          "visible": false,
          "selections": {
            "minecraft:diamond_sword": {
              "minecraft:sharpness": 4,
              "minecraft:unbreaking": 3
            }
          }
        }
        """;

    @TempDir
    Path dir;

    @Test
    void sinArchivosUsaLosValoresPredeterminados() {
        Config config = Config.load(dir);
        assertEquals(Mode.LEVELS, config.mode);
        assertTrue(config.visible);
        assertTrue(config.selections.isEmpty());
        assertFalse(Files.exists(Config.path(dir)));
    }

    @Test
    void importaLaConfiguracionAntiguaSinTocarElOriginal() throws IOException {
        Path legacy = dir.resolve("enchantcalc.json");
        Files.writeString(legacy, LEGACY_JSON, StandardCharsets.UTF_8);

        Config config = Config.load(dir);

        assertEquals(Mode.EXPERIENCE, config.mode);
        assertFalse(config.visible);
        assertEquals(Map.of("minecraft:sharpness", 4, "minecraft:unbreaking", 3),
            config.selection("minecraft:diamond_sword"));

        // El original queda byte a byte igual.
        assertEquals(LEGACY_JSON, Files.readString(legacy, StandardCharsets.UTF_8));
        // Y la configuración importada ya está en el archivo nuevo.
        Path nuevo = Config.path(dir);
        assertTrue(Files.isRegularFile(nuevo));
        Config recargada = Config.load(dir);
        assertEquals(Mode.EXPERIENCE, recargada.mode);
        assertFalse(recargada.visible);
        assertEquals(4, recargada.selection("minecraft:diamond_sword").get("minecraft:sharpness"));
    }

    @Test
    void unaConfiguracionNuevaNoSeSustituyePorLaAntigua() throws IOException {
        Path legacy = dir.resolve("enchantcalc.json");
        Files.writeString(legacy, LEGACY_JSON, StandardCharsets.UTF_8);
        String nuevoJson = """
            {
              "mode": "PRIOR_WORK",
              "visible": true,
              "selections": {}
            }
            """;
        Path nuevo = Config.path(dir);
        Files.writeString(nuevo, nuevoJson, StandardCharsets.UTF_8);

        Config config = Config.load(dir);

        assertEquals(Mode.PRIOR_WORK, config.mode);
        assertTrue(config.visible);
        assertTrue(config.selections.isEmpty());
        assertEquals(nuevoJson, Files.readString(nuevo, StandardCharsets.UTF_8));
        assertEquals(LEGACY_JSON, Files.readString(legacy, StandardCharsets.UTF_8));
    }

    @Test
    void unJsonInvalidoEnElArchivoAntiguoNoRompeLaCarga() throws IOException {
        Path legacy = dir.resolve("enchantcalc.json");
        Files.writeString(legacy, "{ esto no es json", StandardCharsets.UTF_8);

        Config config = Config.load(dir);

        assertEquals(Mode.LEVELS, config.mode);
        assertTrue(config.visible);
        assertTrue(config.selections.isEmpty());
        assertFalse(Files.exists(Config.path(dir)));
        assertEquals("{ esto no es json", Files.readString(legacy, StandardCharsets.UTF_8));
    }

    @Test
    void unJsonInvalidoEnElArchivoNuevoUsaLosValoresPredeterminados() throws IOException {
        Files.writeString(Config.path(dir), "[1, 2, 3]", StandardCharsets.UTF_8);
        Path legacy = dir.resolve("enchantcalc.json");
        Files.writeString(legacy, LEGACY_JSON, StandardCharsets.UTF_8);

        Config config = Config.load(dir);

        assertEquals(Mode.LEVELS, config.mode);
        assertTrue(config.visible);
        assertTrue(config.selections.isEmpty());
        assertEquals(LEGACY_JSON, Files.readString(legacy, StandardCharsets.UTF_8));
    }

    @Test
    void nacenNulosOInvalidosSeDescartan() throws IOException {
        Files.writeString(Config.path(dir), """
            {
              "mode": null,
              "visible": true,
              "selections": {
                "minecraft:diamond_sword": null,
                "minecraft:diamond_helmet": {
                  "minecraft:protection": 0,
                  "minecraft:respiration": null,
                  "minecraft:unbreaking": 3
                }
              }
            }
            """, StandardCharsets.UTF_8);

        Config config = Config.load(dir);

        assertEquals(Mode.LEVELS, config.mode);
        assertEquals(Map.of("minecraft:unbreaking", 3), config.selection("minecraft:diamond_helmet"));
        assertFalse(config.selections.containsKey("minecraft:diamond_sword"));
    }
}
