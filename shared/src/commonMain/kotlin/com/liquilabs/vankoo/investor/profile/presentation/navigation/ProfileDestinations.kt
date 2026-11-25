package com.liquilabs.vankoo.investor.profile.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * The investor's onboarding: the KYC form and what follows it.
 *
 * Outside the tab shell on purpose — no bar, a header with the logo and «Salir» — as
 * the mockups draw it: it is the antechamber of the app, on the same side as sign-in.
 */
@Serializable
data object KycRoute
