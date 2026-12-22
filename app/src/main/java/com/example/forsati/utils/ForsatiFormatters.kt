package com.example.forsati.utils

import com.example.forsati.types.Opportunity
import com.example.forsati.types.OpportunityCategory
import com.example.forsati.types.UserProfile

object ForsatiFormatters {
    fun calculateProfileCompleteness(profile: UserProfile): Int {
        val checks = listOf(
            profile.fullName.isNotBlank(),
            profile.headline.isNotBlank(),
            profile.email.isNotBlank(),
            profile.location.isNotBlank(),
            profile.educationLevel.isNotBlank(),
            profile.fieldOfStudy.isNotBlank(),
            profile.experienceSummary.isNotBlank(),
            profile.careerGoal.isNotBlank(),
            profile.skills.isNotEmpty(),
            profile.languages.isNotEmpty()
        )
        return ((checks.count { it }.toFloat() / checks.size) * 100).toInt()
    }

    fun filterOpportunities(
        items: List<Opportunity>,
        query: String,
        category: OpportunityCategory?,
        remoteOnly: Boolean
    ): List<Opportunity> {
        val normalized = query.trim().lowercase()
        return items.filter { opp ->
            val matchesCategory = category == null || opp.category == category
            val matchesRemote = !remoteOnly || opp.workMode == com.example.forsati.types.WorkMode.REMOTE
            val matchesQuery = normalized.isEmpty() ||
                opp.title.lowercase().contains(normalized) ||
                opp.organization.lowercase().contains(normalized) ||
                opp.location.lowercase().contains(normalized) ||
                opp.summary.lowercase().contains(normalized) ||
                opp.category.labelAr.lowercase().contains(normalized) ||
                opp.tags.any { it.lowercase().contains(normalized) }
            matchesCategory && matchesRemote && matchesQuery
        }
    }
}
