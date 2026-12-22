package com.example.forsati.utils

object ForsatiRoutes {
    const val HOME = "forsati_home"
    const val DISCOVER = "forsati_discover"
    const val AGENT = "forsati_agent"
    const val DETAIL = "forsati_detail/{opportunityId}"
    const val SAVED = "forsati_saved"
    const val APPLICATIONS = "forsati_applications"
    const val CV_ASSISTANT = "forsati_cv_assistant"
    const val PROFILE = "forsati_profile"
    const val SETTINGS = "forsati_settings"

    fun detail(opportunityId: String): String = "forsati_detail/$opportunityId"
}
