package com.gvelesiani.budgy.presentation.screen.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gvelesiani.budgy.domain.model.Category
import com.gvelesiani.budgy.domain.usecase.category.AddCategoryUseCase
import com.gvelesiani.budgy.domain.usecase.category.DeleteCategoryUseCase
import com.gvelesiani.budgy.domain.usecase.category.GetCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true
)

data class AddCategoryForm(
    val name: String = "",
    val selectedColor: Long = PRESET_COLORS.first(),
    val selectedIcon: String = PRESET_EMOJIS.first(),
    val isSaved: Boolean = false,
    val error: String? = null
)

val PRESET_COLORS = listOf(
    0xFFE53935L, 0xFF1E88E5L, 0xFF8E24AAL, 0xFFFF6F00L,
    0xFF43A047L, 0xFF00ACC1L, 0xFF6D4C41L, 0xFF3949ABL,
    0xFF00897BL, 0xFF757575L, 0xFFD81B60L, 0xFFFFB300L
)

val PRESET_ICONS = listOf(
    "restaurant", "directions_car", "shopping_bag", "movie",
    "favorite", "bolt", "home", "school",
    "flight", "category", "sports", "pets"
)

val PRESET_EMOJIS = listOf(
    "🍕", "🍔", "🍜", "🥗", "☕", "🍺",
    "🚗", "🚌", "✈️", "🚂", "🛵", "⛽",
    "🛍️", "👔", "💻", "📱", "⌚", "👟",
    "🎬", "🎮", "🎵", "🎯", "🎲", "📺",
    "❤️", "💊", "🏃", "🧘", "🏋️", "🩺",
    "🏠", "💡", "🔧", "🧹", "💧", "🛋️",
    "📚", "🎓", "✏️", "🔬", "📖", "🖊️",
    "🌍", "🏖️", "🏔️", "🗺️", "🎒", "🛂",
    "💰", "💳", "💵", "🏦", "📈", "🪙",
    "🐕", "🐈", "🌱", "🌊", "🔥", "⭐"
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    getCategories: GetCategoriesUseCase,
    private val addCategory: AddCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase
) : ViewModel() {

    val uiState: StateFlow<CategoriesUiState> = getCategories()
        .map { CategoriesUiState(it, false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CategoriesUiState())

    private val _form = MutableStateFlow(AddCategoryForm())
    val form: StateFlow<AddCategoryForm> = _form.asStateFlow()

    fun onNameChange(v: String) = _form.update { it.copy(name = v) }
    fun onColorChange(v: Long) = _form.update { it.copy(selectedColor = v) }
    fun onIconChange(v: String) = _form.update { it.copy(selectedIcon = v) }
    fun clearError() = _form.update { it.copy(error = null) }
    fun resetForm() = _form.update { AddCategoryForm() }

    fun save() {
        val f = _form.value
        if (f.name.isBlank()) { _form.update { it.copy(error = "Name is required") }; return }

        viewModelScope.launch {
            runCatching {
                addCategory(Category(name = f.name.trim(), iconName = f.selectedIcon, color = f.selectedColor))
            }.onSuccess {
                _form.update { AddCategoryForm(isSaved = true) }
            }.onFailure { e ->
                _form.update { it.copy(error = e.message ?: "Failed to save category") }
            }
        }
    }

    fun delete(id: Long) = viewModelScope.launch {
        runCatching { deleteCategory(id) }
    }
}
