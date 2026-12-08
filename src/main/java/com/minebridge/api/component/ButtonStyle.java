package com.minebridge.api.component;

/**
 * Visual style and interaction behavior of a Discord {@link ButtonDefinition}.
 */
public enum ButtonStyle {
    /** Blurple primary action button (interactive, requires local ID). */
    PRIMARY,
    /** Grey secondary action button (interactive, requires local ID). */
    SECONDARY,
    /** Green positive/confirmation button (interactive, requires local ID). */
    SUCCESS,
    /** Red destructive/danger button (interactive, requires local ID). */
    DANGER,
    /** External hyperlink button (non-interactive, requires URL, forbids local ID). */
    LINK
}
