package com.example.shop.ui.screens.main

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Air
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.shop.R
import com.example.shop.data.model.CartItem
import com.example.shop.data.model.Product
import com.example.shop.ui.screens.cart.CartTab
import com.example.shop.ui.screens.category.CategoryScreen
import com.example.shop.ui.screens.discover.DiscoverScreen
import com.example.shop.ui.screens.profile.ProfileScreen
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.PriceRed
import com.example.shop.ui.theme.PrimaryRed
import com.example.shop.ui.theme.PrimaryDarkRed
import com.example.shop.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

@Composable
fun MainScreen(
    onProductClick: (String) -> Unit,
    onNavigateToCart: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToSettings: () -> Unit,
    startTab: Int = 0,
    cartItemCount: Int = 0
) {
    var selectedTabIndex by remember { mutableStateOf(startTab) }

    val items = listOf(
        BottomNavItem("首页", Icons.Default.Home),
        BottomNavItem("分类", Icons.Default.Category),
        BottomNavItem("发现", Icons.Default.Explore),
        BottomNavItem("购物车", Icons.Default.ShoppingCart),
        BottomNavItem("我的", Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp
            ) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = {
                            if (item.label == "购物车") {
                                BadgedBox(
                                    badge = {
                                        if (cartItemCount > 0) {
                                            Badge {
                                                Text(
                                                    text = if (cartItemCount > 99) "99+" else cartItemCount.toString()
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            }
                        },
                        label = { Text(text = item.label) },
                        selected = selectedTabIndex == index,
                        onClick = {
                            if (item.label == "购物车") {
                                onNavigateToCart()
                            } else {
                                selectedTabIndex = index
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryRed,
                            selectedTextColor = PrimaryRed,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .background(BackgroundLight)
                .padding(paddingValues)
        ) {
            when (selectedTabIndex) {
                0 -> HomeTab(onProductClick = onProductClick, onNavigateToCart = onNavigateToCart)
                1 -> CategoryScreen(onProductClick = onProductClick)
                2 -> CartTab(
                    onNavigateToHome = { selectedTabIndex = 0 },
                    onNavigateToCheckout = { }
                )
                3 -> DiscoverScreen()
                4 -> ProfileScreen(
                    onNavigateToOrders = onNavigateToOrders,
                    onNavigateToSettings = onNavigateToSettings,
                    onNavigateToLogin = {},
                    onNavigateToAddressList = {},
                    onProductClick = onProductClick
                )
            }
        }
    }
}

@Composable
fun HomeTab(
    onProductClick: (String) -> Unit,
    onNavigateToCart: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val flashSaleProducts = viewModel.flashSaleProducts
    val rankingProducts = viewModel.rankingProducts
    val hotRecommendProducts = viewModel.recommendProducts.take(3)
    val recommendProducts = viewModel.recommendProducts

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            TopHeaderSection(
                flashSaleProducts = flashSaleProducts,
                onProductClick = onProductClick
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
            RankingSection(products = rankingProducts, onProductClick = onProductClick)
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
            HotRecommendSection(products = hotRecommendProducts, onProductClick = onProductClick)
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
            RecommendSection(products = recommendProducts, onProductClick = onProductClick)
        }
    }
}

@Composable
private fun TopHeaderSection(
    flashSaleProducts: List<Product>,
    onProductClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFF0037),
                        Color(0xFF7C081B),
                        Color(0xFF100103)
                    )
                )
            )
    ) {
        TopSearchBar()

        BannerSection()

        FlashSaleSection(products = flashSaleProducts, onProductClick = onProductClick)
    }
}

@Composable
private fun TopSearchBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = { },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "扫码",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .clickable(onClick = { })
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "搜索",
                        tint = Color.Gray.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "搜索商品",
                        color = Color.Gray.copy(alpha = 0.6f),
                        fontSize = 14.sp
                    )
                }
            }

            IconButton(
                onClick = { },
                modifier = Modifier.size(32.dp)
            ) {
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

@Composable
private fun SearchBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFF5F5F5))
            .clickable(onClick = { })
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "搜索",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "搜索商品",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "语音搜索",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun BannerSection() {
    var currentPage by remember { mutableStateOf(0) }
    val context = LocalContext.current

    val carouselImages = listOf(
        R.drawable.u198,
        R.drawable.u199
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            currentPage = (currentPage + 1) % carouselImages.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
        ) {
            Image(
                painter = painterResource(id = carouselImages[currentPage.coerceIn(0, carouselImages.size - 1)]),
                contentDescription = "Banner",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.5f),
                contentScale = ContentScale.Crop
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(carouselImages.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == currentPage) 8.dp else 6.dp)
                            .background(
                                color = if (index == currentPage) PriceRed else Color.White.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(50)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryGrid(categories: List<com.example.shop.data.model.Category>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            categories.chunked(5).forEach { rowCategories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowCategories.forEach { category ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .padding(6.dp)
                                .indication(
                                    indication = rememberRipple(bounded = true, radius = 24.dp),
                                    interactionSource = remember { MutableInteractionSource() }
                                )
                                .clickable(onClick = { })
                        ) {
                            Text(
                                text = category.icon,
                                fontSize = 32.sp,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Text(
                                text = category.name,
                                fontSize = 14.sp,
                                color = Color.DarkGray,
                                maxLines = 1
                            )
                        }
                    }
                    if (rowCategories.size < 5) {
                        repeat(5 - rowCategories.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashSaleSection(
    products: List<Product>,
    onProductClick: (String) -> Unit
) {
    var hours by remember { mutableStateOf(23) }
    var minutes by remember { mutableStateOf(39) }
    var seconds by remember { mutableStateOf(11) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            if (seconds > 0) {
                seconds--
            } else if (minutes > 0) {
                minutes--
                seconds = 59
            } else if (hours > 0) {
                hours--
                minutes = 59
                seconds = 59
            }
        }
    }

    val flashSaleItems = listOf(
        Triple(R.drawable.u9, 99.0, 79),
        Triple(R.drawable.u21, 76.0, 51),
        Triple(R.drawable.u22, 40.0, 24)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "限时抢购",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFF3B30))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = String.format("%02d", hours),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = ":",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFF3B30))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = String.format("%02d", minutes),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = ":",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFF3B30))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = String.format("%02d", seconds),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = { })
            ) {
                Text(
                    text = "更多",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(flashSaleItems.size) { index ->
                val (imageResId, price, stock) = flashSaleItems[index]
                FlashSaleCard(
                    image = imageResId,
                    price = price,
                    stock = stock,
                    onProductClick = onProductClick
                )
            }
        }
    }
}

@Composable
private fun FlashSaleCard(image: Int, price: Double, stock: Int, onProductClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .width(105.dp)
            .clickable { onProductClick("") },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(105.dp)
                .height(100.dp)
        ) {
            Image(
                painter = painterResource(id = image),
                contentDescription = "限时抢购商品",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            if (image == R.drawable.u9) {
                Column(
                    modifier = Modifier
                        .padding(start = 4.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.9f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "",
                                tint = Color(0xFF4A90E2),
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = "360°防风",
                                fontSize = 8.sp,
                                color = Color.DarkGray
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.9f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cloud,
                                contentDescription = "",
                                tint = Color(0xFF4A90E2),
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = "亲肤棉",
                                fontSize = 8.sp,
                                color = Color.DarkGray
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.9f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Air,
                                contentDescription = "",
                                tint = Color(0xFF4A90E2),
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = "舒爽透气",
                                fontSize = 8.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "¥${String.format("%.0f", price)}",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFF3B30)
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "仅剩${stock}件",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun RankingSection(
    products: List<Product>,
    onProductClick: (String) -> Unit
) {
    val rankingImages = listOf(
        R.drawable.u9,
        R.drawable.u6,
        R.drawable.u7,
        R.drawable.u8
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "排行榜",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = { })
            ) {
                Text(
                    text = "更多",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "",
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (products.isNotEmpty()) {
            RankingFeaturedCard(
                product = products[0],
                image = rankingImages[0],
                onProductClick = onProductClick
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.height(245.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            userScrollEnabled = false
        ) {
            items(products.drop(1).size) { index ->
                RankingProductCard(
                    product = products[index + 1],
                    image = rankingImages.getOrNull(index + 1) ?: R.drawable.u9,
                    onProductClick = onProductClick
                )
            }
        }
    }
}

@Composable
private fun RankingFeaturedCard(product: Product, image: Int, onProductClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick(product.id) },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun RankingProductCard(product: Product, image: Int, onProductClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick(product.id) }
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = product.name,
            fontSize = 14.sp,
            color = Color.DarkGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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

@Composable
private fun HotRecommendSection(
    products: List<Product>,
    onProductClick: (String) -> Unit
) {
    val hotImages = listOf(
        R.drawable.u5,
        R.drawable.u3,
        R.drawable.u4
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "人气推荐",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = { })
            ) {
                Text(
                    text = "更多",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "",
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (products.isNotEmpty()) {
            Image(
                painter = painterResource(id = hotImages[0]),
                contentDescription = "人气推荐横幅",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(products.size.coerceAtMost(3)) { index ->
                HotRecommendCard(
                    product = products[index],
                    image = hotImages.getOrNull(index + 1) ?: R.drawable.u2,
                    onProductClick = onProductClick
                )
            }
        }
    }
}

@Composable
private fun HotRecommendCard(product: Product, image: Int, onProductClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable { onProductClick(product.id) }
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = product.name,
            modifier = Modifier
                .width(120.dp)
                .height(120.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = product.name,
            fontSize = 13.sp,
            color = Color.DarkGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "¥${String.format("%.0f", product.price)}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = PriceRed
        )
    }
}

@Composable
private fun RecommendSection(
    products: List<Product>,
    onProductClick: (String) -> Unit
) {
    val recommendImages = listOf(
        R.drawable.u13,
        R.drawable.u14,
        R.drawable.u15,
        R.drawable.u16,
        R.drawable.u17,
        R.drawable.u18,
        R.drawable.u19,
        R.drawable.u20
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Text(
            text = "为你推荐",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height((products.size / 2 * 260).coerceAtLeast(520).dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            userScrollEnabled = false
        ) {
            items(products.size) { index ->
                RecommendProductCard(
                    product = products[index],
                    image = recommendImages.getOrNull(index) ?: R.drawable.u13,
                    onClick = { onProductClick(products[index].id) }
                )
            }
        }
    }
}

@Composable
private fun RecommendProductCard(
    product: Product,
    image: Int,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(6.dp))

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

@Composable
private fun ProductCard(product: Product, onProductClick: (String) -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onProductClick(product.id) }
            ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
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
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "¥${String.format("%.0f", product.price)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PriceRed
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "¥${String.format("%.0f", product.originalPrice)}",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textDecoration = TextDecoration.LineThrough
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "已售 ${formatSalesCount(product.sales)}",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun MoreProductsSection(
    products: List<Product>,
    onProductClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {
        Text(
            text = "更多好物",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        products.forEach { product ->
            ProductListItem(product = product, onProductClick = onProductClick)

            if (product != products.last()) {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun ProductListItem(product: Product, onProductClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick(product.id) },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = product.image,
                contentDescription = product.name,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.name,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    maxLines = 2,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "¥${String.format("%.0f", product.price)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PriceRed
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "¥${String.format("%.0f", product.originalPrice)}",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textDecoration = TextDecoration.LineThrough
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "已售 ${formatSalesCount(product.sales)}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

private fun formatSalesCount(sales: Int): String {
    return when {
        sales >= 10000 -> String.format("%.1f万", sales / 10000.0)
        sales >= 1000 -> String.format("%.1fk", sales / 1000.0)
        else -> sales.toString()
    }
}

@Composable
fun CategoryTab() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "分类",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun DiscoverTab() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "发现",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ProfileTab(
    onNavigateToOrders: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "我的",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
    }
}
