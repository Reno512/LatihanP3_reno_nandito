package com.latihan.mobilelanjut.catalog.presentation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.latihan.mobilelanjut.R

@Composable
fun CatalogScreen(vm: CatalogViewModel = viewModel()) {
    val accent = Color(0xFF4338CA)
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackHost = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            if (msg is CatalogMessage.ShowSnackbar) {
                snackHost.showSnackbar(msg.text)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackHost) },
        containerColor = Color(0xFFF8FAFC)
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = accent)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.student_identity),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Katalog Setup & Aksesoris Reaktif",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White
                    ) {
                        Text(
                            text = "Cart: ${state.cartCount}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                label = { Text("Cari produk setup...") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                vm.categories.forEach { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { vm.onCategorySelect(category) },
                        label = { Text(category) }
                    )
                }
                if (state.cartCount > 0) {
                    OutlinedButton(
                        onClick = vm::onResetCart,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Reset Keranjang")
                    }
                }
            }

            when (val content = state.content) {
                CatalogContentState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = accent)
                    }
                }
                CatalogContentState.Empty -> {
                    Text("Produk tidak ditemukan.", color = Color.Gray)
                }
                is CatalogContentState.Success -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(content.items, key = { it.id }) { item ->
                            ElevatedCard(
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.name, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${item.category} • ${item.price}",
                                            fontSize = 13.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Button(
                                        onClick = { vm.onAddToCart(item) },
                                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("+ Beli")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
