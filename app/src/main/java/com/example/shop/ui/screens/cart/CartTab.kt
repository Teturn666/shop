package com.example.shop.ui.screens.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.shop.data.model.CartItem
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.PriceRed
import com.example.shop.ui.viewmodel.CartViewModel

@Composable
fun CartTab(
    onNavigateToHome: () -> Unit = {},
    onNavigateToCheckout: (List<CartItem>) -> Unit = {},
    onBackClick: () -> Unit = {},
    viewModel: CartViewModel = viewModel()
) {
    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回") }
            Text(text = "购物车", fontWeight = FontWeight.Bold)
        }
        when {
            viewModel.isLoading && viewModel.cartItems.isEmpty() -> {
                Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(color = PriceRed)
                }
            }
            viewModel.cartItems.isEmpty() -> {
                Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(text = viewModel.errorMessage ?: "购物车还是空的", color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onNavigateToHome) { Text("去逛逛") }
                }
            }
            else -> {
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(viewModel.cartItems) { item ->
                        CartRow(item = item, onMinus = { viewModel.updateQuantity(item, item.quantity - 1) }, onPlus = { viewModel.updateQuantity(item, item.quantity + 1) }, onDelete = { viewModel.removeItem(item) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "合计 ¥${String.format("%.2f", viewModel.totalPrice)}", fontWeight = FontWeight.Bold, color = PriceRed)
                    Button(onClick = { onNavigateToCheckout(viewModel.cartItems) }) { Text("去结算") }
                }
            }
        }
    }
}

@Composable
private fun CartRow(item: CartItem, onMinus: () -> Unit, onPlus: () -> Unit, onDelete: () -> Unit) {
    Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = item.product.image, contentDescription = item.product.name, contentScale = ContentScale.Crop, modifier = Modifier.size(88.dp).clip(RoundedCornerShape(10.dp)))
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(text = item.product.name, maxLines = 2)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "¥${String.format("%.2f", item.product.price)}", color = PriceRed, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "删除") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMinus) { Icon(Icons.Default.Remove, contentDescription = "减少") }
            Text(text = item.quantity.toString(), modifier = Modifier.padding(horizontal = 8.dp))
            IconButton(onClick = onPlus) { Icon(Icons.Default.Add, contentDescription = "增加") }
        }
    }
}
