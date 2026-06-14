package com.example.shop.ui.screens.order

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun OrderListScreen(
    onOrderClick: (orderId: String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: OrderViewModel = viewModel()
) {
    val tabs = listOf("全部" to null, "待付款" to "PENDING_PAYMENT", "待发货" to "PAID", "待收货" to "SHIPPED", "已完成" to "COMPLETED")
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedTab) { viewModel.loadOrders(tabs[selectedTab].second) }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) { Icon(Icons.Default.ArrowBack, contentDescription = "返回") }
            Text(text = "我的订单", fontWeight = FontWeight.Bold)
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            tabs.forEachIndexed { index, tab ->
                Text(text = tab.first, color = if (selectedTab == index) PriceRed else Color.Gray, modifier = Modifier.clickable { selectedTab = index })
            }
        }
        Spacer(modifier = Modifier.padding(top = 8.dp))
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(viewModel.orders) { order ->
                Column(modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).clickable { onOrderClick(order.id) }.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = order.id, fontWeight = FontWeight.Bold)
                        Text(text = order.status, color = PriceRed)
                    }
                    Spacer(modifier = Modifier.padding(top = 8.dp))
                    Text(text = order.items.firstOrNull()?.productName ?: "无商品")
                    Text(text = "共 ${order.items.sumOf { it.quantity }} 件商品", color = Color.Gray)
                    Text(text = "合计 ¥${String.format("%.2f", order.totalPrice)}", color = PriceRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
