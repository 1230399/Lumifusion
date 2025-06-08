package services.plugins.figureDSLAnalyser;

import domain.valueObjects.DSLVersion;
import domain.valueObjects.G4File;
import repository.PluginRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controller responsible for managing DSL plugins in the system.
 * This class handles:
 * - Plugin loading and initialization
 * - Grammar file processing
 * - Plugin version management
 * - Plugin compilation and registration
 */
public class PluginController {

    private final PluginRepository pluginRepository;

    // Registo dinâmico de plugins compilados
    // Sempre que tentam "buscar" o plugin, o sistema irá compilar todos os plugins na memória e guardá-los no HashMap
    HashMap<String, FigureDSLPlugin> inMemoryPlugins = new HashMap<>();


    public PluginController() {
        this.pluginRepository = new PluginRepository();
    }


    /**
     * Regista um novo plugin, se ainda não existir para a DSLVersion.
     */
    public Plugin createFigurePlugin(DSLVersion version, G4File g4File) {
        if (pluginRepository.existsByDslVersion(version)) {
            throw new IllegalArgumentException("Plugin already registered with version: " + version.getVersion());
        }

        String pluginName = "Plugin_" + version.getVersion().replace(".", "_");

        // Guarda na base de dados
        Plugin plugin = new Plugin(version, pluginName, g4File);
        pluginRepository.save(plugin);

        return plugin;
    }

    /**
     * Retorna o plugin (compilado) para a versão especificada.
     */
    public FigureDSLPlugin getFigurePluginByVersion(DSLVersion version) {
        loadAllPluginsFromDB();
        return inMemoryPlugins.get(version.getVersion());
    }

    /**
     * Compila o .g4 e regista em memória como plugin ativo.
     */
    public void compileAndRegisterInMemoryPlugin(Plugin plugin) throws Exception {
        if (!inMemoryPlugins.containsKey(plugin.dslVersion().getVersion())) {

            // Obter o conteúdo da gramática
            String grammarContent = plugin.grammar().getCode();

            // Extrair o nome da gramática do conteúdo
            String grammarName = extractGrammarName(grammarContent);

            // Criar arquivo temporário com o nome EXATO da gramática
            Path tempDir = Files.createTempDirectory("grammars");
            Path g4Path = tempDir.resolve(grammarName + ".g4");

            // Escrever o conteúdo no arquivo
            Files.writeString(g4Path, grammarContent);

            // Compilar o plugin
            FigureDSLPlugin compiledPlugin = new DynamicFigureDSLPlugin(
                    g4Path.toAbsolutePath().toString(),
                    plugin.dslVersion().getVersion()
            );

            inMemoryPlugins.put(plugin.dslVersion().getVersion(), compiledPlugin);

            pluginRepository.save(plugin);
        }

    }

    /**
     * Extracts the grammar name from the grammar content.
     * Used for identifying and registering plugins.
     *
     * @param grammarContent The content of the grammar file
     * @return The extracted grammar name
     * @throws IllegalArgumentException if grammar name can't be found
     */
    private String extractGrammarName(String grammarContent) {
        Pattern pattern = Pattern.compile("grammar\\s+(\\w+)\\s*;");
        Matcher matcher = pattern.matcher(grammarContent);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("Grammar name not found in the grammar file");
    }

    /**
     * Para carregar plugins ao arrancar a app.
     */
    public void loadAllPluginsFromDB() {
        pluginRepository.findAll().forEach(plugin -> {
            try {
                compileAndRegisterInMemoryPlugin(plugin);
            } catch (Exception e) {
                System.err.println("Error compiling plugin for version " + plugin.dslVersion().getVersion());
            }
        });
    }

    /**
     * Extracts the DSL version from the provided code.
     *
     * @param code The DSL code to analyze
     * @return The extracted version string
     * @throws IllegalArgumentException if version can't be found in the code
     */
    public String extractDslVersion(String code) {
        Pattern p = Pattern.compile("DSL\\s+version\\s+([\\d\\.]+);");
        Matcher m = p.matcher(code);
        if (m.find()) return m.group(1);
        throw new IllegalArgumentException("DSL version Not found in code.");
    }

    /**
     * Retrieves all available plugins.
     *
     * @return A list of all Plugin objects in the system
     */
    public List<Plugin> getAllPlugins() {
        return pluginRepository.findAll();
    }

    /**
     * Retrieves all plugins as DTOs for safe data transfer.
     *
     * @return A list of PluginDTO objects representing all plugins
     */
    public List<PluginDTO> getAllPluginsDTO() {
        return pluginRepository.findAll().stream().map(PluginMapper::toDTO).toList();
    }

}
