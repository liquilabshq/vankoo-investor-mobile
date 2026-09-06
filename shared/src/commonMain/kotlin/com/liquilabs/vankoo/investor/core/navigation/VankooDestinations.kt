package com.liquilabs.vankoo.investor.core.navigation

import kotlinx.serialization.Serializable

/**
 * Destinations every context needs to reach.
 *
 * A context keeps its own screens in its own `presentation/navigation`; only
 * the entry points that another context navigates to belong here.
 */
@Serializable
data object HomeRoute
