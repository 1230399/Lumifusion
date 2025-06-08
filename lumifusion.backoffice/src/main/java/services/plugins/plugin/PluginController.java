package services.plugins.plugin;

import domain.proposalTemplate.Document;
import domain.valueObjects.DSLVersion;
import domain.valueObjects.G4File;
import repository.PluginRepository;
import services.plugins.DSLAnalyzer;
import services.plugins.DSLValidator;
import services.plugins.DSLValidatorFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controller responsible for managing DSL plugins in the system.
 * This class handles:
 * - Plugin loading and initialization
 * - Grammar file processing and compilation
 * - Plugin version management
 * - Plugin registration and caching
 */
public class PluginController {

    private final PluginRepository pluginRepository;

    // Cache thread-safe para plugins compilados em memória
    private final Map<String, CompiledPlugin> compiledPluginsCache = new ConcurrentHashMap<>();

    // Flag para controlar se os plugins foram carregados
    private volatile boolean pluginsLoaded = false;

    public PluginController() {
        this.pluginRepository = new PluginRepository();
    }

    /**
     * Regista um novo plugin, se ainda não existir para a DSLVersion.
     */
    public Plugin createPlugin(DSLVersion version, G4File g4File) {
        if (pluginRepository.existsByDslVersion(version)) {
            throw new IllegalArgumentException("Plugin already registered with version: " + version.getVersion());
        }

        String pluginName = generatePluginName(version);
        validateGrammarFile(g4File);

        Plugin plugin = new Plugin(version, pluginName, g4File);
        pluginRepository.save(plugin);

        // Limpa o cache para forçar recarrega mento
        clearPluginCache();

        return plugin;
    }

    /**
     * Retorna o plugin compilado para a versão especificada.
     */
    public CompiledPlugin getCompiledPluginByVersion(DSLVersion version) {
        ensurePluginsLoaded();
        return compiledPluginsCache.get(version.getVersion());
    }

    /**
     * Retorna o plugin (entidade) para a versão especificada.
     */
    public Plugin getPluginByVersion(DSLVersion version) {
        return pluginRepository.findByDslVersion(version);
    }



    /**
     * Extrai a versão DSL do código fornecido.
     */
    public String extractDslVersion(String code) {
        Pattern pattern = Pattern.compile("DSL\\s+version\\s+([\\d\\.]+);");
        Matcher matcher = pattern.matcher(code);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("DSL version not found in code.");
    }

    /**
     * Retorna todos os plugins disponíveis.
     */
    public List<Plugin> getAllPlugins() {
        return pluginRepository.findAll();
    }

    /**
     * Retorna todos os plugins como DTOs.
     */
    public List<PluginDTO> getAllPluginsDTO() {
        return pluginRepository.findAll().stream()
                .map(PluginMapper::toDTO)
                .toList();
    }

    /**
     * Carrega todos os plugins da base de dados e compila-os.
     */
    public synchronized void loadAllPluginsFromDB() {
        if (pluginsLoaded) {
            return;
        }

        List<Plugin> plugins = pluginRepository.findAll();
        for (Plugin plugin : plugins) {
            try {
                CompiledPlugin compiled = compilePlugin(plugin);
                compiledPluginsCache.put(plugin.dslVersion().getVersion(), compiled);
            } catch (Exception e) {
                System.err.println("Error compiling plugin for version " +
                        plugin.dslVersion().getVersion() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }

        pluginsLoaded = true;
    }


    private void ensurePluginsLoaded() {
        if (!pluginsLoaded) {
            loadAllPluginsFromDB();
        }
    }

    private void clearPluginCache() {
        compiledPluginsCache.clear();
        pluginsLoaded = false;
    }

    private String generatePluginName(DSLVersion version) {
        return "Plugin_" + version.getVersion().replace(".", "_");
    }

    private void validateGrammarFile(G4File g4File) {
        if (g4File == null || g4File.getCode() == null || g4File.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Grammar file cannot be null or empty");
        }

        // Valida se o arquivo contém uma definição de gramática válida
        if (!g4File.getCode().contains("grammar ")) {
            throw new IllegalArgumentException("Invalid grammar file - missing grammar declaration");
        }
    }

    private CompiledPlugin compilePlugin(Plugin plugin) throws Exception {
        G4File grammar = plugin.grammar();

        // Cria validator e analyzer
        DSLValidator validator = DSLValidatorFactory.createFromPlugin(plugin, "prog");
        DSLAnalyzer analyzer = DSLValidatorFactory.createAnalyzerFromPlugin(plugin, "prog");

        return new CompiledPlugin(
                plugin.getId(),
                plugin.name(),
                plugin.dslVersion(),
                grammar,
                validator,
                analyzer
        );
    }

    /**
     * Valida o conteúdo DSL de uma Figura.
     *
     * @param code O código da figura
     * @return true se o conteúdo é válido
     * @throws IllegalArgumentException se a versão não for encontrada
     */
    public boolean validateFigureContent(String code) {
        String version = extractDslVersion(code);
        Plugin plugin = pluginRepository.findByDslVersion(new DSLVersion(version));
        if (plugin == null) {
            throw new IllegalArgumentException("No Plugin registered with DSLVersion: " + version);
        }

        try {
            DSLValidator validator = DSLValidatorFactory.createFromPlugin(plugin, "prog");
            return validator.validate(code);
        } catch (Exception e) {
            System.err.println("Error validating figure: " + e.getMessage());
            return false;
        }
    }

    /**
     * Valida o conteúdo do Document (template).
     *
     * @param document O documento com gramática e conteúdo
     * @return true se for válido
     */
    public boolean validateDocumentContent(Document document) {
        try {
            DSLValidator validator = DSLValidatorFactory.createFromDocument(document, "template");
            return validator.validate(document.getContent());
        } catch (Exception e) {
            System.err.println("Error validating figure: " + e.getMessage());
            return false;
        }
    }


}
