package com.example.shop.ui.screens.product

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.CardBackground
import com.example.shop.ui.theme.DividerColor
import com.example.shop.ui.theme.PriceRed
import com.example.shop.ui.theme.TextPrimary
import com.example.shop.ui.theme.TextSecondary
import com.example.shop.ui.viewmodel.ProductViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    onBackClick: () -> Unit,
    onNavigateToCheckout: () -> Unit,
    viewModel: ProductViewModel = viewModel()
) {
    val product = viewModel.product

    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    if (viewModel.isLoading && product == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "加载中...",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        return
    }

    if (product == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "商品不存在",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        return
    }

    var isFavorite by remember { mutableStateOf(false) }
    var currentPage by remember { mutableIntStateOf(0) }
    val selectedSpecs = remember { mutableStateMapOf<String, String>() }
    val context = LocalContext.current

    LaunchedEffect(product) {
        product.specs.forEach { spec ->
            if (spec.options.isNotEmpty()) {
                selectedSpecs[spec.name] = spec.options[0]
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            ImageCarouselSection(
                images = product.images,
                onPageChanged = { page -> currentPage = page },
                onBackClick = onBackClick
            )

            ProductInfoSection(product = product)

            SpecSelectionSection(
                specs = product.specs,
                selectedSpecs = selectedSpecs
            )

            ProductDescriptionSection(description = product.description, images = product.images)
        }

        BottomActionBar(
            isFavorite = isFavorite,
            onFavoriteClick = { isFavorite = !it },
            onAddToCart = {
                viewModel.addToCart(
                    productId = product.id,
                    productName = product.name,
                    productImage = product.image,
                    price = product.price,
                    quantity = 1,
                    selectedSpec = selectedSpecs.toMap(),
                    onSuccess = {
                        android.widget.Toast.makeText(context, "已添加到购物车", android.widget.Toast.LENGTH_SHORT).show()
                    }
                )
            },
            onBuyNow = {
                viewModel.addToCart(
                    productId = product.id,
                    productName = product.name,
                    productImage = product.image,
                    price = product.price,
                    quantity = 1,
                    selectedSpec = selectedSpecs.toMap(),
                    onSuccess = onNavigateToCheckout
                )
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ImageCarouselSection(
    images: List<String>,
    onPageChanged: (Int) -> Unit,
    onBackClick: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { images.size })

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
            .background(Color.White)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(images[page])
                    .crossfade(true)
                    .build(),
                contentDescription = "商品图片 ${page + 1}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .padding(12.dp)
                .size(40.dp)
                .background(Color(0xFFE8E8E8), CircleShape)
                .align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "返回",
                tint = Color.DarkGray
            )
        }

        Row(
            modifier = Modifier
                .padding(end = 12.dp)
                .align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { },
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFE8E8E8), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "首页",
                    tint = Color.DarkGray
                )
            }

            IconButton(
                onClick = { },
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFE8E8E8), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "分享",
                    tint = Color.DarkGray
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) {
            repeat(images.size) { index ->
                Box(
                    modifier = Modifier
                        .size(if (index == pagerState.currentPage) 8.dp else 6.dp)
                        .background(
                            color = if (index == pagerState.currentPage) PriceRed else Color.White.copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

@Composable
private fun ProductInfoSection(product: Product) {
    Card(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = (-10).dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = product.name,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "优雅精致  清新可口  经典混酿  原瓶进口",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "¥",
                    color = PriceRed,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "%.0f".format(product.price),
                    color = PriceRed,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StarRating(rating: Double) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { index ->
            val filledStars = rating.toInt()
            val hasHalfStar = rating - filledStars >= 0.5

            when {
                index < filledStars -> Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color(0xFFFFB800),
                    modifier = Modifier.size(14.dp)
                )
                index == filledStars && hasHalfStar -> Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color(0xFFFFB800).copy(alpha = 0.5f),
                    modifier = Modifier.size(14.dp)
                )
                else -> Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = Color(0xFFE0E0E0),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = rating.toString(),
            color = TextSecondary,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun SpecSelectionSection(
    specs: List<com.example.shop.data.model.ProductSpec>,
    selectedSpecs: MutableMap<String, String>
) {
    if (specs.isEmpty()) return

    Card(
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            specs.forEach { spec ->
                Text(
                    text = spec.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    spec.options.forEach { option ->
                        val isSelected = selectedSpecs[spec.name] == option
                        Text(
                            text = option,
                            color = if (isSelected) PriceRed else TextPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .then(
                                    if (isSelected) {
                                        Modifier.border(1.5.dp, PriceRed, RoundedCornerShape(6.dp))
                                    } else {
                                        Modifier.border(1.dp, DividerColor, RoundedCornerShape(6.dp))
                                    }
                                )
                                .background(if (isSelected) PriceRed.copy(alpha = 0.05f) else Color.White)
                                .clickable {
                                    selectedSpecs[spec.name] = option
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                if (specs.last() != spec) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ProductDescriptionSection(
    description: String,
    images: List<String>
) {
    Card(
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "商品详情",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            images.take(3).forEachIndexed { index, imageUrl ->
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "详情图片 ${index + 1}",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                )

                if (index < images.size.coerceAtMost(3) - 1) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun BottomActionBar(
    isFavorite: Boolean,
    onFavoriteClick: (Boolean) -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFE8E8E8))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(Color.White)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Headphones,
                    contentDescription = "客服",
                    tint = Color.DarkGray,
                    modifier = Modifier.size(24.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clickable { }
            ) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = PriceRed
                        ) {
                            Text("6", fontSize = 10.sp, color = Color.White)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "购物车",
                        tint = Color.DarkGray,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onBuyNow,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5)),
                modifier = Modifier
                    .height(44.dp)
                    .width(100.dp)
            ) {
                Text(text = "立即购买", color = Color.Black, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onAddToCart,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PriceRed),
                modifier = Modifier
                    .height(44.dp)
                    .width(120.dp)
            ) {
                Text(text = "加入购物车", color = Color.White, fontSize = 15.sp)
            }
        }
    }
}

private fun formatSalesCount(sales: Int): String {
    return when {
        sales >= 10000 -> "${sales / 10000}万+"
        sales >= 1000 -> "${sales / 1000}k+"
        else -> sales.toString()
    }
}
