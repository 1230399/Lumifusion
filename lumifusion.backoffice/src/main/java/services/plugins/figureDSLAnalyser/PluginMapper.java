package services.plugins.figureDSLAnalyser;


public abstract class PluginMapper {

    public static PluginDTO toDTO(Plugin plugin) {
        try {
            return new PluginDTO(
                    plugin.getId(),
                    plugin.name(),
                    plugin.dslVersion().getVersion(),
                    plugin.grammar().getGrammarName(),
                    plugin.grammar().getCode()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}