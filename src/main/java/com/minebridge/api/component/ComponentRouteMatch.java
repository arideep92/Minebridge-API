package com.minebridge.api.component;

/**
 * Matching mode for extension component and modal routes registered via {@link ComponentRegistrar}.
 */
public enum ComponentRouteMatch {
    /** Matches only an identical extension-local component or modal ID. */
    EXACT,
    /** Matches any extension-local component or modal ID starting with the registered prefix. */
    PREFIX
}
