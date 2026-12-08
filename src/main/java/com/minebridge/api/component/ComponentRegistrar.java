package com.minebridge.api.component;

/**
 * Extension-scoped contract for registering and unregistering interactive Discord component
 * and modal routes.
 *
 * <p>Extensions supply extension-local route patterns; {@code MineBridge-Core} enforces the
 * {@code mb:<extensionId>:} wire namespace and isolates routes per extension.
 */
public interface ComponentRegistrar {

    /**
     * Registers a button interaction route owned by this extension.
     *
     * @param routePattern non-blank local route pattern (exact ID or prefix)
     * @param match matching strategy ({@link ComponentRouteMatch#EXACT} or {@link ComponentRouteMatch#PREFIX})
     * @param handler the {@link ButtonInteractionHandler} to invoke
     * @throws NullPointerException if any argument is {@code null}
     * @throws IllegalArgumentException if {@code routePattern} is invalid or {@code (routePattern, match)} is already registered
     * @throws IllegalStateException if the extension is not enabled/reloading or exceeds Core's route limit
     */
    void registerButton(String routePattern, ComponentRouteMatch match, ButtonInteractionHandler handler);

    /**
     * Registers a select menu interaction route owned by this extension.
     *
     * @param routePattern non-blank local route pattern (exact ID or prefix)
     * @param match matching strategy
     * @param handler the {@link SelectMenuInteractionHandler} to invoke
     */
    void registerSelectMenu(String routePattern, ComponentRouteMatch match, SelectMenuInteractionHandler handler);

    /**
     * Registers a modal submission route owned by this extension.
     *
     * @param routePattern non-blank local route pattern (exact ID or prefix)
     * @param match matching strategy
     * @param handler the {@link ModalSubmitHandler} to invoke
     */
    void registerModal(String routePattern, ComponentRouteMatch match, ModalSubmitHandler handler);

    /**
     * Unregisters a button route owned by this extension.
     *
     * @param routePattern the registered route pattern
     * @param match the matching strategy
     * @return {@code true} if a matching route was removed
     */
    boolean unregisterButton(String routePattern, ComponentRouteMatch match);

    /**
     * Unregisters a select menu route owned by this extension.
     *
     * @param routePattern the registered route pattern
     * @param match the matching strategy
     * @return {@code true} if a matching route was removed
     */
    boolean unregisterSelectMenu(String routePattern, ComponentRouteMatch match);

    /**
     * Unregisters a modal route owned by this extension.
     *
     * @param routePattern the registered route pattern
     * @param match the matching strategy
     * @return {@code true} if a matching route was removed
     */
    boolean unregisterModal(String routePattern, ComponentRouteMatch match);

    /**
     * Unregisters all button, select menu, and modal routes owned by this extension.
     */
    void unregisterAll();
}
