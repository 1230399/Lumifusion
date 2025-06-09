package services.plugins.model;

/**
 * Enumeration defining the different types of plugins supported by the system.
 * This enum categorizes plugins based on their functional domain and processing
 * requirements, enabling proper strategy selection and validation handling.
 * <p>
 * Each plugin type represents a distinct category of functionality:
 * <ul>
 *   <li>Language processing and validation plugins</li>
 *   <li>Domain-specific language (DSL) plugins</li>
 *   <li>Document and content processing plugins</li>
 * </ul>
 * <p>
 * Plugin types are used by the execution strategy system to determine the
 * appropriate processing approach for each plugin, ensuring that validation
 * and execution logic matches the plugin's intended purpose.
 *
 * @see services.plugins.model.Plugin
 * @see services.plugins.strategy.ExecutionStrategy
 * @see factory.PluginFactory
 *
 * @implNote This enum is designed to be extended with additional plugin types
 *           as the system evolves. New values can be added without breaking
 *           existing functionality.
 */
public enum PluginType {

    /**
     * Plugin type for drone control language processing.
     * <p>
     * This type indicates plugins that handle drone command languages,
     * including syntax validation, semantic analysis, and command interpretation
     * for autonomous drone operations.
     * <p>
     * Plugins of this type typically contain:
     * <ul>
     *   <li>ANTLR grammar definitions for drone command syntax</li>
     *   <li>Validation rules for movement and control commands</li>
     *   <li>Safety constraints and boundary checking logic</li>
     *   <li>Command sequence optimization capabilities</li>
     * </ul>
     * <p>
     * Examples of drone language commands include movement instructions,
     * rotation commands, sensor operations, and mission planning directives.
     *
     * @see services.plugins.strategy.DroneLanguageStrategy
     *
     * @apiNote Drone language plugins should implement comprehensive validation
     *          to ensure safe and valid command sequences before execution.
     */
    DRONE_LANGUAGE,

    /**
     * Plugin type for Figure Domain Specific Language (DSL) processing.
     * <p>
     * This type indicates plugins that handle geometric figure definitions,
     * mathematical expressions, and drawing command specifications using
     * specialized domain-specific languages.
     * <p>
     * Plugins of this type typically contain:
     * <ul>
     *   <li>Grammar definitions for geometric shape specifications</li>
     *   <li>Mathematical expression parsing and validation</li>
     *   <li>Coordinate system and transformation rules</li>
     *   <li>Drawing command sequence validation</li>
     *   <li>Constraint checking for geometric relationships</li>
     * </ul>
     * <p>
     * Examples of figure DSL constructs include shape definitions, coordinate
     * specifications, transformation matrices, and rendering instructions.
     *
     * @see services.plugins.strategy.FigureDSLStrategy
     *
     * @apiNote Figure DSL plugins should validate both syntactic correctness
     *          and geometric feasibility of the specified constructs.
     */
    FIGURE_DSL,

    /**
     * Plugin type for proposal document processing.
     * <p>
     * This type indicates plugins that handle proposal documents, business
     * specifications, and related content validation according to organizational
     * standards and requirements.
     * <p>
     * Plugins of this type typically contain:
     * <ul>
     *   <li>Document structure validation rules</li>
     *   <li>Business rule compliance checking</li>
     *   <li>Content format and encoding specifications</li>
     *   <li>Metadata and annotation processing logic</li>
     *   <li>Approval workflow integration capabilities</li>
     * </ul>
     * <p>
     * Examples of proposal content include project specifications, budget
     * documents, technical requirements, and implementation plans.
     *
     * @see services.plugins.strategy.ProposalStrategy
     *
     * @apiNote Proposal plugins should implement thorough validation of both
     *          document structure and business rule compliance.
     */
    PROPOSAL
}