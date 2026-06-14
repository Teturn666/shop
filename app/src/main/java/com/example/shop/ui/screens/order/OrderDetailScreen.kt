package com.example.shop.ui.screens.order

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.PriceRed
import com.example.shop.ui.viewmodel.OrderViewModel

@Composable
fun OrderDetailScreen(orderId: String, onBackClick: () -> Unit, viewModel: OrderViewModel = viewModel()) {
    LaunchedEffect(orderId) { viewModel.loadOrderDetail(orderId) }
    val order = viewModel.currentOrder
    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) { Icon(Icons.Default.ArrowBack, contentDescription = "返回") }
            Text(text = "订单详情", fontWeight = FontWeight.Bold)
        }
        if (order == null) {
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = viewModel.errorMessage ?: "加载中...", color = Color.Gray, modifier = Modifier.padding(top = 32.dp))
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
                item { Text(text = "订单号 ${order.id}", fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(12.dp)) }
                item { Text(text = "状态 ${order.status}", color = PriceRed, modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(12.dp)) }
                item { Text(text = "收货地址 ${order.address.name} ${order.address.phone} ${order.address.province}${order.address.city}${order.address.district}${order.address.detail}", modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(12.dp)) }
                items(order.items) { item ->
                    Text(text = "${item.productName} x${item.quantity}  ¥${String.format("%.2f", item.price * item.quantity)}", modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(12.dp))
                }
                item { Text(text = "支付方式 ${order.paymentMethod}  金额 ¥${String.format("%.2f", order.totalPrice)}", color = PriceRed, modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(12.dp)) }
            }
        }
    }
}
