package com.example.shop.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.shop.data.model.Product
import com.example.shop.data.repository.MockData
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.PriceRed
import com.example.shop.ui.theme.PrimaryDarkRed
import com.example.shop.ui.theme.PrimaryRed

@Composable
fun ProfileScreen(
    onNavigateToOrders: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToAddressList: () -> Unit = {},
    onProductClick: (String) -> Unit = {}
) {
    var isLoggedIn by remember { mutableStateOf(false) }

    val recommendProducts = remember { MockData.products.take(6) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            UserProfileHeader(
                isLoggedIn = isLoggedIn,
                onLoginClick = {
                    isLoggedIn = true
                    onNavigateToLogin()
                },
                onSettingClick = onNavigateToSettings
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            WalletSection()
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            OrderQuickEntry(onNavigateToOrders = onNavigateToOrders)
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            AssetsAndToolsSection(
                onNavigateToOrders = onNavigateToOrders,
                onNavigateToAddressList = onNavigateToAddressList,
                onNavigateToSettings = onNavigateToSettings
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            RecommendSection(
                products = recommendProducts,
                onProductClick = onProductClick
            )
        }
    }
}

@Composable
private fun UserProfileHeader(
    isLoggedIn: Boolean,
    onLoginClick: () -> Unit,
    onSettingClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(PrimaryRed, PrimaryDarkRed)
                )
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = "https://via.placeholder.com/100/FF69B4/FFFFFF?text=User",
                    contentDescription = "用户头像",
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "花田月下",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .clickable { }
                    ) {
                        Text(
                            text = "每日签到",
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconButton(onClick = onSettingClick) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "设置",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "消息",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "我的钱包",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "8888",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "积分",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "596.56",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "余额",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { }
                ) {
                    Text(
                        text = "查看详情",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderQuickEntry(
    onNavigateToOrders: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "我的订单",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "",
                    tint = Color.Gray,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onNavigateToOrders)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                OrderEntryItem(
                    icon = Icons.Default.AccountBalanceWallet,
                    label = "待付款",
                    count = null,
                    onClick = onNavigateToOrders
                )

                OrderEntryItem(
                    icon = Icons.Default.ReceiptLong,
                    label = "待发货",
                    count = null,
                    onClick = onNavigateToOrders
                )

                OrderEntryItem(
                    icon = Icons.Default.ShoppingBag,
                    label = "待收货",
                    count = 2,
                    onClick = onNavigateToOrders
                )

                OrderEntryItem(
                    icon = Icons.Default.StarRate,
                    label = "待评价",
                    count = null,
                    onClick = onNavigateToOrders
                )

                OrderEntryItem(
                    icon = Icons.Default.Assessment,
                    label = "售后服务",
                    count = null,
                    onClick = onNavigateToOrders
                )
            }
        }
    }
}

@Composable
private fun OrderEntryItem(
    icon: ImageVector,
    label: String,
    count: Int?,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        BadgedBox(
            badge = {
                if (count != null && count > 0) {
                    Badge {
                        Text(text = count.toString())
                    }
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.DarkGray,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.DarkGray
        )
    }
}

@Composable
private fun AssetsAndToolsSection(
    onNavigateToOrders: () -> Unit = {},
    onNavigateToAddressList: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "常用功能",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            ToolsGrid(
                onNavigateToAddressList = onNavigateToAddressList,
                onNavigateToSettings = onNavigateToSettings
            )
        }
    }
}

@Composable
private fun ToolsGrid(
    onNavigateToAddressList: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    val context = LocalContext.current

    val tools = listOf(
        ToolItem("优惠券", Icons.Default.LocalOffer, false, onClick = {
            android.widget.Toast.makeText(context, "优惠券功能开发中", android.widget.Toast.LENGTH_SHORT).show()
        }),
        ToolItem("我的收藏", Icons.Default.FavoriteBorder, false, onClick = {
            android.widget.Toast.makeText(context, "收藏功能开发中", android.widget.Toast.LENGTH_SHORT).show()
        }),
        ToolItem("积分中心", Icons.Default.StarRate, false, onClick = {
            android.widget.Toast.makeText(context, "积分中心功能开发中", android.widget.Toast.LENGTH_SHORT).show()
        }),
        ToolItem("账户安全", Icons.Default.Security, false, onClick = onNavigateToSettings),
        ToolItem("在线客服", Icons.Default.Headphones, false, onClick = {
            android.widget.Toast.makeText(context, "客服热线: 400-123-4567", android.widget.Toast.LENGTH_SHORT).show()
        }),
        ToolItem("帮助中心", Icons.Default.Help, false, onClick = {
            android.widget.Toast.makeText(context, "帮助中心功能开发中", android.widget.Toast.LENGTH_SHORT).show()
        }),
        ToolItem("意见反馈", Icons.Default.EditNote, false, onClick = {
            android.widget.Toast.makeText(context, "感谢您的反馈！", android.widget.Toast.LENGTH_SHORT).show()
        })
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tools.take(4).forEach { tool ->
                ToolGridItem(tool = tool)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tools.drop(4).forEachIndexed { index, tool ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    ToolGridItem(tool = tool)
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

data class ToolItem(
    val name: String,
    val icon: ImageVector,
    val isSpecial: Boolean,
    val onClick: () -> Unit = {}
)

@Composable
private fun ToolGridItem(
    tool: ToolItem
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = tool.onClick)
    ) {
        Icon(
            imageVector = tool.icon,
            contentDescription = tool.name,
            tint = if (tool.isSpecial) PrimaryRed else Color.DarkGray,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = tool.name,
            fontSize = 12.sp,
            color = Color.DarkGray,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun RecommendSection(
    products: List<Product>,
    onProductClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Text(
            text = "为你推荐",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height((products.size / 2 * 220).coerceAtLeast(440).dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            userScrollEnabled = false
        ) {
            items(products) { product ->
                RecommendProductCard(
                    product = product,
                    onClick = { onProductClick(product.id) }
                )
            }
        }
    }
}

@Composable
private fun RecommendProductCard(
    product: Product,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = product.image,
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = product.name,
            fontSize = 14.sp,
            color = Color.DarkGray,
            maxLines = 2,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "¥${String.format("%.0f", product.price)}",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PriceRed
        )
    }
}
