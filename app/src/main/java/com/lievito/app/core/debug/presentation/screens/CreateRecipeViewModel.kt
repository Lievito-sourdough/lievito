package com.lievito.app.core.debug.presentation.screens

import androidx.lifecycle.ViewModel
import com.lievito.app.feature_recipe.domain.model.UserRef
import com.lievito.app.feature_recipe.domain.usecase.CreateRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetTagsUseCase
import com.lievito.app.feature_recipe.domain.usecase.UploadRecipeImageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import javax.inject.Inject

// TODO: will be removed
@HiltViewModel
class CreateRecipeViewModel @Inject constructor(
    private val supabaseClient: SupabaseClient,
    createRecipeUseCase: CreateRecipeUseCase,
    getTagsUseCase: GetTagsUseCase,
    uploadImageUseCase: UploadRecipeImageUseCase
) : ViewModel() {
    val createRecipeUseCase = createRecipeUseCase
    val getTagsUseCase = getTagsUseCase
    val uploadImageUseCase = uploadImageUseCase

    val currentUser: UserRef?
        get() {
            val session = supabaseClient.auth.currentSessionOrNull() ?: return null
            val user = session.user ?: return null
            return UserRef(
                userId = user.id,
                username = user.email ?: user.id,
                displayName = user.email ?: "User",
                avatarUrl = null
            )
        }
}
