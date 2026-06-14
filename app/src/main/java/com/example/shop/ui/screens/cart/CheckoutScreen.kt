package com.example.shop.ui.screens.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.shop.data.model.Address
import com.example.shop.data.model.CartItem
import com.example.shop.data.network.AddressDto
import com.example.shop.data.network.OrderItemRequest
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.DividerColor
import com.example.shop.ui.theme.PriceRed
import com.example.shop.ui.theme.SurfaceWhite
import com.example.shop.ui.theme.TextHint
import com.example.shop.ui.theme.TextPrimary
import com.example.shop.ui.theme.TextSecondary
import com.example.shop.ui.viewmodel.AddressViewModel
import com.example.shop.ui.viewmodel.CartViewModel
import com.example.shop.ui.viewmodel.OrderViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

enum class DeliveryMethod(val label: String, val price: Double, val desc: String) {
    STANDARD("标准配送", 0.0, "预计3-5天送达"),
    EXPRESS("极速配送", 10.0, "预计1-2天送达")

    fun apiValue(): String = if (this == EXPRESS) "express" else "standard"
}

enum class PaymentMethod(val label: String, val icon: String) {
    WECHAT("微信支付", "💚"),
    ALIPAY("支付宝", "🔵"),
    UNIONPAY("银联卡", "🔴")

    fun apiValue(): String = when (this) {
        WECHAT -> "wechat"
        ALIPAY -> "alipay"
        UNIONPAY -> "unionpay"
    }
}

@Composable
fun CheckoutScreen(
    onBackClick: () -> Unit,
    onOrderPlaced: (orderId: String) -> Unit,
    onSelectAddress: () -> Unit,
    items: List<CartItem>? = null,
    cartViewModel: CartViewModel = viewModel(),
    addressViewModel: AddressViewModel = viewModel(),
    orderViewModel: OrderViewModel = viewModel()
) {
    val checkoutItems = items ?: cartViewModel.cartItems

    var selectedAddress by remember(addressViewModel.addresses) {
        mutableStateOf(
            addressViewModel.addresses.firstOrNull { it.isDefault } ?: addressViewModel.addresses.firstOrNull()
        )
    }

    var selectedDelivery by remember { mutableStateOf(DeliveryMethod.STANDARD) }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.WECHAT) }
    var remark by remember { mutableStateOf("") }
    var couponCount by remember { mutableIntStateOf(0) }
    var couponDiscount by remember { mutableDoubleStateOf(0.0) }

    val subtotal = checkoutItems.sumOf { it.product.price * it.quantity }
    val shippingFee = selectedDelivery.price
    val discount = couponDiscount
    val totalAmount = subtotal + shippingFee - discount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceWhite)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = TextPrimary,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBackClick() }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "确认订单",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                fontSize = 18.sp
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                AddressSection(
                    address = selectedAddress,
                    onClick = onSelectAddress
                )
            }

            item {
                ProductListSection(items = checkoutItems)
            }

            item {
                CouponSection(
                    couponCount = couponCount,
                    discount = discount,
                    onClick = { })
            }

            item {
                DeliveryMethodSection(
                    selectedMethod = selectedDelivery,
                    onMethodChanged = { selectedDelivery = it }
                )
            }

            item {
                PaymentMethodSection(
                    selectedMethod = selectedPayment,
                    onMethodChanged = { selectedPayment = it }
                )
            }

            item {
                RemarkSection(
                    remark = remark,
                    onRemarkChanged = { remark = it }
                )
            }

            item {
                OrderSummarySection(
                    subtotal = subtotal,
                    shippingFee = shippingFee,
                    discount = discount,
                    totalAmount = totalAmount
                )
            }
        }

        SubmitBar(
            totalAmount = totalAmount,
            onSubmit = {
                val address = selectedAddress ?: return@SubmitBar
                orderViewModel.createOrder(
                    items = checkoutItems.map {
                        OrderItemRequest(
                            productId = it.product.id,
                            productName = it.product.name,
                            productImage = it.product.image,
                            price = it.product.price,
                            quantity = it.quantity,
                            selectedSpec = it.selectedSpec
                        )
                    },
                    address = AddressDto(
                        id = address.id,
                        name = address.name,
                        phone = address.phone,
                        province = address.province,
                        city = address.city,
                        district = address.district,
                        detail = address.detail,
                        isDefault = address.isDefault
                    ),
                    paymentMethod = selectedPayment.apiValue(),
                    deliveryMethod = selectedDelivery.apiValue(),
                    onSuccess = onOrderPlaced
                )
            }
        )
    }
}

@Composable
private fun AddressSection(
    address: Address?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        if (address != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "地址",
                    modifier = Modifier.size(24.dp),
                    tint = PriceRed
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = address.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = address.phone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (address.isDefault) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "默认",
                                style = MaterialTheme.typography.labelSmall,
                                color = PriceRed,
                                modifier = Modifier
                                    .background(
                                        PriceRed.copy(alpha = 0.1f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${address.province}${address.city}${address.district}${address.detail}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "选择地址",
                    modifier = Modifier.size(20.dp),
                    tint = TextHint
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "地址",
                    modifier = Modifier.size(24.dp),
                    tint = TextHint
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "请选择收货地址",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextHint,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "",
                    modifier = Modifier.size(20.dp),
                    tint = TextHint
                )
            }
        }
    }
}

@Composable
private fun ProductListSection(
    items: List<CartItem>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "商品清单",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            items.forEachIndexed { index, cartItem ->
                if (index > 0) {
                    Divider(
                        color = DividerColor,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }

                CheckoutProductItem(cartItem = cartItem)
            }
        }
    }
}

@Composable
private fun CheckoutProductItem(
    cartItem: CartItem
) {
    val product = cartItem.product

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = product.image,
            contentDescription = product.name,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(6.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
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
                    color = TextHint
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "x${cartItem.quantity}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "¥${String.format("%.2f", product.price * cartItem.quantity)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = PriceRed
                )
            }
        }
    }
}

@Composable
private fun CouponSection(
    couponCount: Int,
    discount: Double,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "优惠券",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = if (couponCount > 0) "已选${couponCount}张" else "已选0张",
                style = MaterialTheme.typography.bodyMedium,
                color = if (couponCount > 0) PriceRed else TextSecondary
            )

            Spacer(modifier = Modifier.width(4.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "",
                modifier = Modifier.size(18.dp),
                tint = TextHint
            )
        }
    }
}

@Composable
private fun DeliveryMethodSection(
    selectedMethod: DeliveryMethod,
    onMethodChanged: (DeliveryMethod) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "配送方式",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            DeliveryMethod.values().forEach { method ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onMethodChanged(method) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedMethod == method,
                        onClick = { onMethodChanged(method) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = PriceRed
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = method.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = if (method.price == 0.0) "(免运费)" else "(¥${method.price})",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (method.price == 0.0) PriceRed else TextSecondary
                            )
                        }

                        Text(
                            text = method.desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextHint
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodSection(
    selectedMethod: PaymentMethod,
    onMethodChanged: (PaymentMethod) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "支付方式",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            PaymentMethod.values().forEach { method ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onMethodChanged(method) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedMethod == method,
                        onClick = { onMethodChanged(method) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = PriceRed
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "${method.icon} ${method.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun RemarkSection(
    remark: String,
    onRemarkChanged: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "订单备注",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            BasicTextField(
                value = remark,
                onValueChange = onRemarkChanged,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = TextPrimary
                ),
                singleLine = false,
                maxLines = 3,
                cursorBrush = SolidColor(TextPrimary),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                BackgroundLight,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        if (remark.isEmpty()) {
                            Text(
                                text = "选填，请输入您的备注信息...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextHint
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@Composable
private fun OrderSummarySection(
    subtotal: Double,
    shippingFee: Double,
    discount: Double,
    totalAmount: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "费用明细",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            SummaryRow(label = "商品金额", value = "¥${String.format("%.2f", subtotal)}")

            SummaryRow(label = "运费", value = if (shippingFee == 0.0) "免运费" else "¥${String.format("%.2f", shippingFee)}")

            if (discount > 0) {
                SummaryRow(label = "优惠", value = "-¥${String.format("%.2f", discount)}", isHighlight = true)
            }

            Divider(
                color = DividerColor,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "实付款      ",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                Text(
                    text = "¥${String.format("%.2f", totalAmount)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PriceRed
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isHighlight) PriceRed else TextPrimary,
            fontWeight = if (isHighlight) FontWeight.Normal else null
        )
    }
}

@Composable
private fun SubmitBar(
    totalAmount: Double,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceWhite)
    ) {
        Divider(color = DividerColor)

        Button(
            onClick = onSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PriceRed
            ),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text(
                text = "提交订单  ¥${String.format("%.2f", totalAmount)}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
