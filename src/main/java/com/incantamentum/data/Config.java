package com.incantamentum.data;

import com.incantamentum.Incantamentum;
import com.incantamentum.core.Mode;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/** Ajustes y selecciones recordadas, guardados en {@code config/incantamentum.json}. */
public final class Config {
    /** Nombre del archivo de la versión anterior (EnchantCalc); solo se usa para importarlo una vez. */
    static final String LEGACY_FILE_NAME = "enchantcalc.json";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;

    /** Qué minimizan los planes. */
    public Mode mode = Mode.LEVELS;
    /** Si los paneles se muestran junto al yunque. */
    public boolean visible = true;
    /** Niveles elegidos por tipo de objeto: id del objeto → id del encantamiento → nivel. */
    public Map<String, Map<String, Integer>> selections = new LinkedHashMap<>();

    private transient boolean dirty;

    public static Config get() {
        if (instance == null) {
            instance = load(FabricLoader.getInstance().getConfigDir());
        }
        return instance;
    }

    static Path path(Path directory) {
        return directory.resolve(Incantamentum.MOD_ID + ".json");
    }

    /**
     * Carga la configuración de {@code directory}.
     *
     * <p>Si todavía no existe {@code incantamentum.json} pero sí el {@code enchantcalc.json} de la
     * versión anterior, se importa su contenido compatible: el archivo antiguo no se modifica ni se
     * borra y el resultado se guarda en el archivo nuevo. Un archivo nuevo existente nunca se
     * sustituye por el antiguo, y un JSON inválido se descarta volviendo a los valores
     * predeterminados.
     */
    static Config load(Path directory) {
        Path path = path(directory);
        Config config = null;
        if (Files.isRegularFile(path)) {
            config = read(path);
        } else {
            Path legacy = directory.resolve(LEGACY_FILE_NAME);
            if (Files.isRegularFile(legacy)) {
                config = read(legacy);
                if (config != null) {
                    Incantamentum.LOGGER.info(
                        "Importando la configuración de EnchantCalc desde {} a {}; el archivo antiguo se conserva",
                        legacy, path);
                    if (!config.save(directory)) {
                        // Lo importado sigue en memoria aunque no se pueda escribir el archivo nuevo.
                        config.markDirty();
                    }
                }
            }
        }
        if (config == null) {
            config = new Config();
        }
        if (config.mode == null) {
            config.mode = Mode.LEVELS;
        }
        if (config.selections == null) {
            config.selections = new LinkedHashMap<>();
        }
        config.selections.values().removeIf(map -> map == null);
        config.selections.values().forEach(map -> map.values().removeIf(level -> level == null || level <= 0));
        return config;
    }

    /** Lee un archivo como configuración; devuelve {@code null} si no se puede interpretar. */
    private static Config read(Path file) {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, Config.class);
        } catch (Exception e) {
            Incantamentum.LOGGER.warn("No se pudo leer {}; se usarán los valores predeterminados", file, e);
            return null;
        }
    }

    /** Los niveles guardados para un tipo de objeto; tras cambiarlos hay que llamar a {@link #markDirty()}. */
    public Map<String, Integer> selection(String itemId) {
        return selections.computeIfAbsent(itemId, id -> new LinkedHashMap<>());
    }

    public void markDirty() {
        dirty = true;
    }

    public void saveIfDirty() {
        if (!dirty) {
            return;
        }
        dirty = false;
        if (!save(FabricLoader.getInstance().getConfigDir())) {
            dirty = true;
        }
    }

    /** Escribe la configuración en {@code directory/incantamentum.json}; devuelve si se consiguió. */
    private boolean save(Path directory) {
        selections.values().removeIf(Map::isEmpty);
        Path path = path(directory);
        try {
            Files.createDirectories(path.getParent());
            Path temp = path.resolveSibling(path.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (Exception e) {
            Incantamentum.LOGGER.warn("No se pudo guardar {}", path, e);
            return false;
        }
    }
}
