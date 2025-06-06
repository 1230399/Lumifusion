package domainDTO.mapper;


import services.plugins.figureDSLAnalyser.Plugin;
import domainDTO.PluginDTO;

public abstract class PluginMapper {

    public static PluginDTO toDTO(Plugin plugin) {
        try {
            return new PluginDTO(
                    plugin.getId(),
                    plugin.name(),
                    plugin.dslVersion().getVersion(),
                    plugin.grammar().getGrammarName()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}