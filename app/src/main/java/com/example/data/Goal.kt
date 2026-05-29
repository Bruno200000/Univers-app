package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LifeDomain(
    val title: String,
    val iconName: String,
    val colorHex: String,
    val defaultUnit: String
) {
    SANTE("Santé & Corps", "Favorite", "#FF4F6C", "séances"),
    CARRIERE("Carrière & Pro", "Work", "#3D82F6", "heures"),
    FINANCES("Finances & Budget", "Savings", "#10B981", "FCFA"),
    PERSO("Développement", "AutoStories", "#8B5CF6", "livres"),
    RELATIONS("Relations & Social", "Group", "#F59E0B", "activités"),
    LOISIRS("Loisirs & Projets", "Palette", "#EC4899", "heures")
}

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val domain: LifeDomain,
    val startDate: Long = System.currentTimeMillis(),
    val targetDate: Long,
    val targetValue: Float,
    val currentValue: Float = 0f,
    val unit: String,
    val isCompleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)
