package com.latihan.mobilelanjut.catalog.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProductUi(
    val id: String,
    val name: String,
    val category: String,
    val price: String
)

sealed interface CatalogContentState {
    data object Loading : CatalogContentState
    data object Empty : CatalogContentState
    data class Success(val items: List<ProductUi>) : CatalogContentState
}

data class CatalogScreenState(
    val query: String = "",
    val selectedCategory: String = "Semua",
    val cartCount: Int = 0,
    val content: CatalogContentState = CatalogContentState.Loading
)

sealed interface CatalogMessage {
    data class ShowSnackbar(val text: String) : CatalogMessage
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CatalogViewModel : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("Semua")
    private val _uiState = MutableStateFlow(CatalogScreenState())
    val uiState: StateFlow<CatalogScreenState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<CatalogMessage>()
    val messages: SharedFlow<CatalogMessage> = _messages.asSharedFlow()

    val categories = listOf("Semua", "Keyboard", "Audio", "Aksesoris")

    private val sampleCatalog = listOf(
        ProductUi("1", "Keyboard Mechanical 75%", "Keyboard", "Rp 650.000"),
        ProductUi("2", "Keycaps PBT Minimalist", "Keyboard", "Rp 185.000"),
        ProductUi("3", "Headset Wireless ANC", "Audio", "Rp 520.000"),
        ProductUi("4", "Microphone Condenser USB", "Audio", "Rp 340.000"),
        ProductUi("5", "Deskmat XL Anti-Slip", "Aksesoris", "Rp 120.000"),
        ProductUi("6", "Laptop Stand Aluminium", "Aksesoris", "Rp 210.000")
    )

    init {
        combine(
            _query.debounce(400).distinctUntilChanged(),
            _selectedCategory
        ) { key, category -> key to category }
            .flatMapLatest { (key, category) ->
                flow {
                    emit(CatalogContentState.Loading)
                    delay(300)
                    val filtered = sampleCatalog.filter { item ->
                        val matchQuery = item.name.contains(key, ignoreCase = true)
                        val matchCategory = category == "Semua" || item.category == category
                        matchQuery && matchCategory
                    }
                    emit(
                        if (filtered.isEmpty()) CatalogContentState.Empty
                        else CatalogContentState.Success(filtered)
                    )
                }
            }
            .onEach { content ->
                _uiState.update { it.copy(content = content) }
            }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(q: String) {
        _query.value = q
        _uiState.update { it.copy(query = q) }
    }

    fun onCategorySelect(category: String) {
        _selectedCategory.value = category
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onAddToCart(item: ProductUi) {
        _uiState.update { it.copy(cartCount = it.cartCount + 1) }
        viewModelScope.launch {
            _messages.emit(CatalogMessage.ShowSnackbar("${item.name} masuk keranjang"))
        }
    }

    fun onResetCart() {
        _uiState.update { it.copy(cartCount = 0) }
        viewModelScope.launch {
            _messages.emit(CatalogMessage.ShowSnackbar("Keranjang berhasil dikosongkan"))
        }
    }
}
