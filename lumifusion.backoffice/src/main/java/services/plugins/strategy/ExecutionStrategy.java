package services.plugins.strategy;

import services.plugins.model.Plugin;
import services.plugins.model.PluginType;

import java.util.List;
import java.util.Optional;

import static java.util.Collections.emptyList;

/**
 * Strategy interface for executing different types of plugin operations.
 * This interface defines the contract for implementing various execution strategies
 * that can handle different plugin types within the system.
 * <p>
 * The ExecutionStrategy interface follows the Strategy design pattern, allowing
 * the system to:
 * <ul>
 *   <li>Support multiple plugin types through a unified interface</li>
 *   <li>Enable dynamic strategy selection based on plugin characteristics</li>
 *   <li>Provide extensibility for new plugin types without modifying existing code</li>
 *   <li>Encapsulate plugin-specific validation and processing logic</li>
 * </ul>
 * <p>
 * Implementations of this interface should be stateless and thread-safe to
 * ensure proper operation in concurrent environments.
 * <p>
 * Common implementations include strategies for drone languages, figure DSL,
 * and proposal processing, each handling their specific validation and
 * execution requirements.
 *
 *
 * @see Plugin
 * @see PluginType
 *
 * @implSpec Implementations must be thread-safe and should not maintain
 *           mutable state that could affect concurrent operations.
 *
 * @apiNote This interface is designed to be extended with additional methods
 *          as the plugin system evolves, while maintaining backward compatibility.
 */
public interface ExecutionStrategy {

    /**
     * Determines whether this strategy can handle the specified plugin.
     * <p>
     * This method is used by the plugin factory to select the appropriate
     * strategy for a given plugin. Implementations should check the plugin's
     * type and any other relevant characteristics to determine compatibility.
     * <p>
     * The decision is typically based on the {@link Plugin#getMethod()} return
     * value, but implementations may consider additional factors such as plugin
     * configuration, version, or capabilities.
     *
     * @param method the plugin to evaluate for strategy compatibility.
     *               Must not be null.
     * @return {@code true} if this strategy can process the given plugin,
     *         {@code false} otherwise
     *
     * @throws NullPointerException if the method parameter is null
     *
     * @see Plugin#getMethod()
     * @see PluginType
     *
     * @implNote Implementations should perform efficient type checking and
     *           avoid expensive operations in this method as it may be called
     *           frequently during strategy selection.
     *
     * @example
     * <pre>{@code
     * ExecutionStrategy strategy = new DroneLanguageStrategy();
     * Plugin dronePlugin = new Plugin(PluginType.DRONE_LANGUAGE);
     *
     * if (strategy.supports(dronePlugin)) {
     *     // Use this strategy for the plugin
     *     boolean isValid = strategy.validate(dronePlugin, code);
     * }
     * }</pre>
     */
    boolean supports(Plugin method);

    /**
     * Validates the provided text content according to the rules defined
     * by the specified plugin.
     * <p>
     * This method performs validation of the input text based on the plugin's
     * specific requirements, which may include:
     * <ul>
     *   <li>Syntax validation according to domain-specific languages</li>
     *   <li>Semantic analysis of content structure</li>
     *   <li>Business rule compliance checking</li>
     *   <li>Format and encoding verification</li>
     * </ul>
     * <p>
     * The validation process should be comprehensive but efficient, providing
     * accurate results without unnecessary performance overhead.
     *
     * @param plugin the plugin containing validation rules and configuration.
     *               Must not be null and should be supported by this strategy
     *               (i.e., {@link #supports(Plugin)} should return {@code true}).
     * @param text the content to validate. May be null or empty, depending on
     *             the specific plugin requirements and validation rules.
     * @return {@code true} if the text is valid according to the plugin's rules,
     *         {@code false} if validation fails or if validation is not implemented
     *
     * @throws NullPointerException if the plugin parameter is null
     * @throws IllegalArgumentException if the plugin is not supported by this strategy
     *
     * @see #supports(Plugin)
     * @see Plugin
     *
     * @implNote Implementations should handle edge cases gracefully, such as
     *           null or empty text, and provide consistent behavior across
     *           different plugin types.
     *
     * @apiNote The validation result is boolean for simplicity. Future versions
     *          may include overloaded methods that return detailed validation
     *          results with error messages and suggestions.
     *
     * @example
     * <pre>{@code
     * ExecutionStrategy strategy = new DroneLanguageStrategy();
     * Plugin dronePlugin = new Plugin(PluginType.DRONE_LANGUAGE);
     * String droneCode = "move forward 10\return right 90";
     *
     * boolean isValid = strategy.validate(dronePlugin, droneCode);
     * if (isValid) {
     *     System.out.println("Drone code is syntactically correct");
     * } else {
     *     System.out.println("Drone code contains errors");
     * }
     * }</pre>
     */
    boolean validate(Plugin plugin, String text);

    default List<String> getDroneTypes(Plugin plugin, String text){
        return emptyList();
    }
}