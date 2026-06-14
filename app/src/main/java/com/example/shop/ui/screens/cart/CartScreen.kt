package com.example.shop.ui.screens.cart

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.shop.data.model.CartItem
import com.example.shop.data.model.CartManager
import com.example.shop.data.model.Product
import com.example.shop.data.repository.MockData
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.DividerColor
import com.example.shop.ui.theme.PriceRed
import com.example.shop.ui.theme.SurfaceWhite
import com.example.shop.ui.theme.TextHint
import com.example.shop.ui.theme.TextPrimary
import com.example.shop.ui.theme.TextSecondary

@Composable
fun CartScreen(
    onNavigateToHome: () -> Unit = {},
    onNavigateToCheckout: (List<CartItem>) -> Unit = {}
) {
    var cartItems by remember { mutableStateOf<List<CartItem>>(MockData.products.take(4).map { product ->
        CartItem(
            product = product,
            quantity = if (product.id == "1") 2 else 1,
            selectedSpec = if (product.specs.isNotEmpty()) {
                mapOf(product.specs[0].name to product.specs[0].options.first())
            } else emptyMap()
        )
    })}
    var selectedIds by remember { mutableStateOf<Set<String>>(cartItems.map { it.product.id }.toSet()) }

    val allSelected = cartItems.isNotEmpty() && cartItems.all { selectedIds.contains(it.product.id) }
    val selectedCount = selectedIds.size
    val totalPrice = cartItems.filter { selectedIds.contains(it.product.id) }.sumOf { it.product.price * it.quantity }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        if (cartItems.isEmpty()) {
            EmptyCartState(onNavigateToHome = onNavigateToHome)
        } else {
            Column(modifier = Modifier.weight(1f)) {
                CartHeader(
                    allSelected = allSelected,
                    onSelectAllChanged = { selected ->
                        selectedIds = if (selected) {
                            cartItems.map { it.product.id }.toSet()
                        } else {
                            emptySet()
                        }
                    },
                    itemCount = cartItems.size
                )

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        items = cartItems,
                        key = { _, item -> item.product.id }
                    ) { index, cartItem ->
                        CartItemCard(
                            cartItem = cartItem,
                            isSelected = selectedIds.contains(cartItem.product.id),
                            onSelectionChanged = { selected ->
                                selectedIds = if (selected) {
                                    selectedIds + cartItem.product.id
                                } else {
                                    selectedIds - cartItem.product.id
                                }
                            },
                            onQuantityChanged = { newQuantity ->
                                val updatedItems = cartItems.toMutableList()
                                updatedItems[index] = updatedItems[index].copy(quantity = newQuantity.coerceIn(1, 99))
                                cartItems = updatedItems
                            },
                            onDelete = {
                                val updatedItems = cartItems.toMutableList()
                                updatedItems.removeAt(index)
                                cartItems = updatedItems
                                selectedIds = selectedIds - cartItem.product.id
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }

            CartBottomBar(
                totalPrice = totalPrice,
                selectedCount = selectedCount,
                allSelected = allSelected,
                onSelectAllChanged = { selected ->
                    selectedIds = if (selected) {
                        cartItems.map { it.product.id }.toSet()
                    } else {
                        emptySet()
                    }
                },
                onCheckout = {
                    val selectedItems = cartItems.filter { selectedIds.contains(it.product.id) }
                    if (selectedItems.isNotEmpty()) {
                        onNavigateToCheckout(selectedItems)
                    }
                }
            )
        }
    }
}

private fun toggleSelectAll(cartItems: List<CartItem>, currentSelection: Set<String>): Set<String> {
    return if (cartItems.all { currentSelection.contains(it.product.id) }) {
        emptySet()
    } else {
        cartItems.map { it.product.id }.toSet()
    }
}

private fun toggleSelect(itemId: String, currentSelection: Set<String>): Set<String> {
    return if (currentSelection.contains(itemId)) {
        currentSelection - itemId
    } else {
        currentSelection + itemId
    }
}

private fun updateQuantity(items: List<CartItem>, itemId: String, delta: Int): List<CartItem> {
    return items.map { item ->
        if (item.product.id == itemId) {
            item.copy(quantity = (item.quantity + delta).coerceIn(1, 99))
        } else {
            item
        }
    }
}

private fun removeItem(items: List<CartItem>, itemId: String): List<CartItem> {
    return items.filter { it.product.id != itemId }
}

private fun getTotalPrice(items: List<CartItem>, selectedIds: Set<String>): Double {
    return items.filter { selectedIds.contains(it.product.id) }.sumOf { it.product.price * it.quantity }
}

@Composable
private fun EmptyCartState(
    onNavigateToHome: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "空购物车",
                modifier = Modifier.size(120.dp),
                tint = TextHint
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "购物车还是空的",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "快去挑选心仪的商品吧~",
                style = MaterialTheme.typography.bodyMedium,
                color = TextHint
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onNavigateToHome,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PriceRed
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "去逛逛",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun CartHeader(
    allSelected: Boolean,
    onSelectAllChanged: (Boolean) -> Unit,
    itemCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceWhite)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = allSelected,
            onCheckedChange = onSelectAllChanged,
            colors = CheckboxDefaults.colors(
                checkedColor = PriceRed
            )
        )

        Text(
            text = "全选",
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "共$itemCount 件商品",
            style = MaterialTheme.typography.bodySmall,
            color = TextHint
        )
    }
}

@Composable
private fun CartItemCard(
    cartItem: CartItem,
    isSelected: Boolean,
    onSelectionChanged: (Boolean) -> Unit,
    onQuantityChanged: (Int) -> Unit,
    onDelete: () -> Unit
) {
    val product = cartItem.product

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = onSelectionChanged,
                modifier = Modifier.padding(top = 24.dp),
                colors = CheckboxDefaults.colors(
                    checkedColor = PriceRed
                )
            )

            AsyncImage(
                model = product.image,
                contentDescription = product.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = TextPrimary
                )

                if (cartItem.selectedSpec.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = cartItem.selectedSpec.values.joinToString(" "),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextHint,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "¥${String.format("%.2f", product.price)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PriceRed
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuantitySelector(
                        quantity = cartItem.quantity,
                        onQuantityChanged = onQuantityChanged
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "小计: ¥${String.format("%.2f", product.price * cartItem.quantity)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PriceRed
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除",
                        modifier = Modifier
                            .size(24.dp)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = { onDelete() }
                                )
                            }
                            .clickable { onDelete() },
                        tint = TextHint
                    )
                }
            }
        }
    }
}

@Composable
private fun QuantitySelector(
    quantity: Int,
    onQuantityChanged: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .border(
                width = 1.dp,
                color = DividerColor,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (quantity <= 1) BackgroundLight else Color.Transparent)
                .clickable(enabled = quantity > 1) {
                    onQuantityChanged(quantity - 1)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "减少",
                modifier = Modifier.size(16.dp),
                tint = if (quantity <= 1) TextHint else TextPrimary
            )
        }

        Box(
            modifier = Modifier
                .width(40.dp)
                .height(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = TextPrimary
            )
        }

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(4.dp))
                .clickable(enabled = quantity < 99) {
                    onQuantityChanged(quantity + 1)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "增加",
                modifier = Modifier.size(16.dp),
                tint = if (quantity >= 99) TextHint else TextPrimary
            )
        }
    }
}

@Composable
private fun CartBottomBar(
    totalPrice: Double,
    selectedCount: Int,
    allSelected: Boolean,
    onSelectAllChanged: (Boolean) -> Unit,
    onCheckout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceWhite)
    ) {
        Divider(color = DividerColor)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = allSelected,
                onCheckedChange = onSelectAllChanged,
                colors = CheckboxDefaults.colors(
                    checkedColor = PriceRed
                )
            )

            Text(
                text = "全选",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "合计: ",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
            Text(
                text = "¥${String.format("%.2f", totalPrice)}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = PriceRed
            )

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onCheckout,
                enabled = selectedCount > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PriceRed,
                    disabledContainerColor = PriceRed.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                modifier = Modifier.height(44.dp)
            ) {
                Text(
                    text = "结算($selectedCount)",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
