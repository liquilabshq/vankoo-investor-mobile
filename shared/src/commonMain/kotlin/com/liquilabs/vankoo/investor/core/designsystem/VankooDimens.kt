package com.liquilabs.vankoo.investor.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing, sizing and radii from the Figma library.
 *
 * The Density collection in Figma has Desktop and Mobile modes; a phone is
 * always Mobile, so the Desktop column is not represented here. That is why
 * these are plain constants rather than a mode-aware lookup.
 */
@Immutable
object VankooSpacing {
    val none = 0.dp
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 40.dp

    /** Horizontal breathing room at the screen edge. */
    val pageMargin = 16.dp

    /** Gap between sibling blocks inside a screen. */
    val gutter = 16.dp

    /** Gap between major sections. */
    val section = 32.dp

    /** Inner padding of a card. */
    val cardPadding = 16.dp
}

@Immutable
object VankooRadius {
    val none = 0.dp
    val sm = 4.dp
    val md = 8.dp
    val lg = 12.dp
    val xl = 16.dp

    /** Pill. Large enough that any realistic control ends up fully rounded. */
    val full = 999.dp
}

@Immutable
object VankooSize {
    val controlSm: Dp = 40.dp
    val controlMd: Dp = 44.dp
    val controlLg: Dp = 56.dp
    val controlPaddingX: Dp = 16.dp

    /**
     * Minimum tappable area. 44 is the floor both Apple and Android publish;
     * anything the finger drives must not go below it.
     */
    val touchMin: Dp = 44.dp

    val borderHairline: Dp = 1.dp
    val borderThick: Dp = 2.dp
    val borderFocus: Dp = 3.dp

    val iconSm: Dp = 16.dp
    val iconMd: Dp = 20.dp
    val iconLg: Dp = 24.dp
}

/**
 * Corner shapes, from the Figma radius scale.
 *
 * These exist because Material 3 rounds its buttons fully by default. Vankoo
 * is a brand language rather than a platform one, so a button here has the
 * same 8dp corner it has on the web; leaving Material's default in place
 * would make the same product look different on each surface.
 */
object VankooShapes {
    val sm = androidx.compose.foundation.shape.RoundedCornerShape(VankooRadius.sm)
    val md = androidx.compose.foundation.shape.RoundedCornerShape(VankooRadius.md)
    val lg = androidx.compose.foundation.shape.RoundedCornerShape(VankooRadius.lg)
    val xl = androidx.compose.foundation.shape.RoundedCornerShape(VankooRadius.xl)

    /** Pill. Status badges and avatars only — never an action. */
    val full = androidx.compose.foundation.shape.RoundedCornerShape(VankooRadius.full)
}

/**
 * Elevation levels, matching Elevation/1..3 in the Figma library.
 *
 * These are single Dp values because Compose models one shadow per surface
 * while Figma stacks two, so the match is in intent rather than in exact
 * geometry. Pair them with [VankooPalette] shadow colours through
 * Modifier.shadow(ambientColor =, spotColor =) where the platform supports it.
 *
 * In dark mode prefer raising the surface (surfaceRaised over surfaceBase) to
 * adding a shadow: a shadow barely reads against a dark ground.
 */
object VankooElevation {
    /** A card at rest. */
    val level1 = 2.dp

    /** Dropdown, popover. */
    val level2 = 6.dp

    /** Modal, bottom sheet. */
    val level3 = 16.dp
}
