package com.infirmary.view.components;

import javafx.scene.paint.Color;

/** Shared colors and the stylesheet location. */
public final class Theme {
    public static final Color NAVY = Color.web("#1B2F55");
    public static final Color TEAL = Color.web("#48BFC9");
    public static final Color MINT = Color.web("#DCFAFC");
    public static final Color YELLOW = Color.web("#FFDD57");

    private static String stylesheet;

    private Theme() {
    }

    /** Add this to every Scene and Dialog so they all look the same. */
    public static String stylesheet() {
        if (stylesheet == null) {
            stylesheet = Theme.class.getResource("/com/infirmary/view/styles.css").toExternalForm();
        }
        return stylesheet;
    }
}
