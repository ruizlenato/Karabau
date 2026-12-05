package com.ruizlenato.karabau.data.model

data class CreateListRequest(
    val name: String,
    val icon: String,
    val description: String? = null,
    val parentId: String? = null,
    val type: String = "manual",
    val query: String? = null
)

data class SavedListItem(
    val id: String,
    val name: String,
    val description: String?,
    val icon: String,
    val parentId: String?,
    val type: String,
    val query: String?,
    val isPublic: Boolean,
    val hasCollaborators: Boolean,
    val userRole: String
)
