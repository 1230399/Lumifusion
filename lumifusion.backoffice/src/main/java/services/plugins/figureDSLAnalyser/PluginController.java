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
    public Plugin createFigurePlugin(DSLVersion version, G4File g4File){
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
        if (!inMemoryPlugins.containsKey(plugin.dslVersion().getVersion())){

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

    public String extractDslVersion(String code) {
        Pattern p = Pattern.compile("DSL\\s+version\\s+([\\d\\.]+);");
        Matcher m = p.matcher(code);
        if (m.find()) return m.group(1);
        throw new IllegalArgumentException("DSL version Not found in code.");
    }

    public List<Plugin> getAllPlugins() {
        return pluginRepository.findAll();
    }

    public List<PluginDTO> getAllPluginsDTO() {
        return pluginRepository.findAll().stream().map(PluginMapper::toDTO).toList();
    }

}
