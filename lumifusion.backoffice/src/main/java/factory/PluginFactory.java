package factory;

import services.plugins.model.Plugin;
import services.plugins.strategy.DroneLanguageStrategy;
import services.plugins.strategy.ExecutionStrategy;
import services.plugins.strategy.FigureDSLStrategy;
import services.plugins.strategy.ProposalStrategy;

import java.util.List;

/**
 * Factory class responsible for loading and managing DSL and grammar plugins.
 * This class handles the creation and initialization of language processors for both
 * drone control languages and figure DSL specifications.
 * <p>
 * The factory provides:
 * <ul>
 *   <li>Loading and initialization of drone language grammar plugins</li>
 *   <li>Management of figure DSL parser plugins</li>
 *   <li>Validation and error handling for plugin operations</li>
 * </ul>
 * <p>
 * All plugin loading operations are isolated to ensure proper resource management
 * and error handling.
 * <p>
 * This factory implements the Strategy pattern to provide different execution strategies
 * for various plugin types, ensuring extensibility and maintainability of the plugin system.
 *
 * @see ExecutionStrategy
 * @see DroneLanguageStrategy
 * @see FigureDSLStrategy
 * @see ProposalStrategy
 * @see Plugin
 */
public class PluginFactory {

    /**
     * List of available execution strategies for different plugin types.
     * This list is immutable and contains all supported strategy implementations:
     * <ul>
     *   <li>{@link DroneLanguageStrategy} - Handles drone language processing</li>
     *   <li>{@link FigureDSLStrategy} - Manages figure DSL operations</li>
     *   <li>{@link ProposalStrategy} - Processes proposal-related plugins</li>
     * </ul>
     *
     */
    private final List<ExecutionStrategy> strategies = List.of(
            new DroneLanguageStrategy(),
            new FigureDSLStrategy(),
            new ProposalStrategy()
    );

    /**
     * Retrieves the appropriate execution strategy for the given plugin.
     * <p>
     * This method iterates through all available strategies and returns the first one
     * that supports the provided plugin type. The strategy selection is based on the
     * {@link ExecutionStrategy#supports(Plugin)} method implementation of each strategy.
     *
     * @param method the plugin for which to find a suitable execution strategy.
     *               Must not be null.
     * @return the {@link ExecutionStrategy} instance that supports the given plugin
     *
     * @throws IllegalArgumentException if no strategy is found that supports the given plugin.
     *                                  This typically occurs when:
     *                                  <ul>
     *                                    <li>The plugin type is not recognized</li>
     *                                    <li>The plugin is null</li>
     *                                    <li>No strategy has been implemented for the plugin type</li>
     *                                  </ul>
     *
     *
     * @see ExecutionStrategy#supports(Plugin)
     * @see DroneLanguageStrategy
     * @see FigureDSLStrategy
     * @see ProposalStrategy
     *
     * @apiNote This method is thread-safe as it only performs read operations on immutable data.
     *
     * @implNote The strategy selection uses a linear search through the strategies list.
     *           For better performance with a large number of strategies, consider using
     *           a Map-based lookup in future versions.
     *
     * @example
     * <pre>{@code
     * PluginFactory factory = new PluginFactory();
     * Plugin dronePlugin = new Plugin(PluginType.DRONE_LANGUAGE);
     * ExecutionStrategy strategy = factory.getStrategy(dronePlugin);
     * boolean isValid = strategy.validate(dronePlugin, "move forward 10");
     * }</pre>
     */
    public ExecutionStrategy getStrategy(Plugin method) {
        return strategies.stream()
                .filter(s -> s.supports(method))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No strategy for: " + method));
    }
}