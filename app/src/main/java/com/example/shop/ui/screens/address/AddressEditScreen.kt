package com.example.shop.ui.screens.address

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.CardBackground
import com.example.shop.ui.theme.PrimaryRed
import com.example.shop.ui.theme.TextHint
import com.example.shop.ui.theme.TextPrimary
import com.example.shop.ui.theme.TextSecondary

@Composable
fun AddressEditScreen(
    addressId: String = "",
    isNew: Boolean = true,
    onSave: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var province by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var detailAddress by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf("") }
    var provinceError by remember { mutableStateOf("") }
    var detailError by remember { mutableStateOf("") }

    val provinces = listOf("广东省", "北京市", "上海市", "浙江省", "江苏省", "四川省")
    val cities = mapOf(
        "广东省" to listOf("深圳市", "广州市", "东莞市", "佛山市"),
        "北京市" to listOf("北京市"),
        "上海市" to listOf("上海市"),
        "浙江省" to listOf("杭州市", "宁波市", "温州市"),
        "江苏省" to listOf("南京市", "苏州市", "无锡市"),
        "四川省" to listOf("成都市", "绵阳市")
    )
    val districts = mapOf(
        "深圳市" to listOf("南山区", "福田区", "宝安区", "龙岗区"),
        "广州市" to listOf("天河区", "越秀区", "海珠区"),
        "北京市" to listOf("海淀区", "朝阳区", "东城区"),
        "上海市" to listOf("浦东新区", "黄浦区", "徐汇区"),
        "杭州市" to listOf("西湖区", "滨江区", "余杭区"),
        "南京市" to listOf("鼓楼区", "玄武区", "建邺区"),
        "成都市" to listOf("武侯区", "锦江区", "高新区")
    )

    var showProvinceDropdown by remember { mutableStateOf(false) }
    var showCityDropdown by remember { mutableStateOf(false) }
    var showDistrictDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        TopAppBar(
            isNew = isNew,
            onBackClick = onBackClick,
            onSave = {
                nameError = if (name.isBlank()) "请输入收货人姓名" else ""
                phoneError = when {
                    phone.isBlank() -> "请输入手机号码"
                    !phone.matches(Regex("^1[3-9]\\d{9}$")) -> "请输入正确的11位手机号"
                    else -> ""
                }
                provinceError = if (province.isBlank()) "请选择所在地区" else ""
                detailError = when {
                    detailAddress.isBlank() -> "请输入详细地址"
                    detailAddress.length < 5 -> "详细地址至少5个字符"
                    else -> ""
                }

                if (nameError.isEmpty() && phoneError.isEmpty() && provinceError.isEmpty() && detailError.isEmpty()) {
                    onSave()
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "*", color = PrimaryRed, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "收货人姓名", color = TextSecondary, fontSize = 14.sp)
                    }
                },
                placeholder = { Text("请输入收货人姓名", color = TextHint) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryRed,
                    unfocusedBorderColor = Color(0xFFDDDDDD),
                    cursorColor = PrimaryRed
                ),
                modifier = Modifier.fillMaxWidth(),
                isError = nameError.isNotEmpty()
            )

            if (nameError.isNotEmpty()) {
                Text(
                    text = nameError,
                    color = PrimaryRed,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(0.dp))
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "*", color = PrimaryRed, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "手机号码", color = TextSecondary, fontSize = 14.sp)
                    }
                },
                placeholder = { Text("请输入手机号码", color = TextHint) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryRed,
                    unfocusedBorderColor = Color(0xFFDDDDDD),
                    cursorColor = PrimaryRed
                ),
                modifier = Modifier.fillMaxWidth(),
                isError = phoneError.isNotEmpty()
            )

            if (phoneError.isNotEmpty()) {
                Text(
                    text = phoneError,
                    color = PrimaryRed,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(0.dp))
            }

            Text(
                text = "所在地区",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = province,
                        onValueChange = {},
                        placeholder = { Text("省份", color = TextHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            unfocusedBorderColor = if (provinceError.isNotEmpty()) PrimaryRed else Color(0xFFDDDDDD),
                            cursorColor = PrimaryRed
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showProvinceDropdown = true },
                        trailingIcon = {}
                    )
                    DropdownMenu(
                        expanded = showProvinceDropdown,
                        onDismissRequest = { showProvinceDropdown = false }
                    ) {
                        provinces.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p) },
                                onClick = {
                                    province = p
                                    city = ""
                                    district = ""
                                    showProvinceDropdown = false
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = {},
                        placeholder = { Text("城市", color = TextHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            unfocusedBorderColor = Color(0xFFDDDDDD),
                            cursorColor = PrimaryRed
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = province.isNotBlank()) {
                                if (province.isNotBlank()) showCityDropdown = true
                            },
                        trailingIcon = {}
                    )
                    DropdownMenu(
                        expanded = showCityDropdown,
                        onDismissRequest = { showCityDropdown = false }
                    ) {
                        cities[province]?.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c) },
                                onClick = {
                                    city = c
                                    district = ""
                                    showCityDropdown = false
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = district,
                        onValueChange = {},
                        placeholder = { Text("区县", color = TextHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryRed,
                            unfocusedBorderColor = Color(0xFFDDDDDD),
                            cursorColor = PrimaryRed
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = city.isNotBlank()) {
                                if (city.isNotBlank()) showDistrictDropdown = true
                            },
                        trailingIcon = {}
                    )
                    DropdownMenu(
                        expanded = showDistrictDropdown,
                        onDismissRequest = { showDistrictDropdown = false }
                    ) {
                        districts[city]?.forEach { d ->
                            DropdownMenuItem(
                                text = { Text(d) },
                                onClick = {
                                    district = d
                                    showDistrictDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            if (provinceError.isNotEmpty()) {
                Text(
                    text = provinceError,
                    color = PrimaryRed,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(0.dp))
            }

            OutlinedTextField(
                value = detailAddress,
                onValueChange = { if (it.length <= 100) detailAddress = it },
                label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "*", color = PrimaryRed, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "详细地址", color = TextSecondary, fontSize = 14.sp)
                    }
                },
                placeholder = { Text("请输入详细地址（街道、门牌号等）", color = TextHint) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryRed,
                    unfocusedBorderColor = Color(0xFFDDDDDD),
                    cursorColor = PrimaryRed
                ),
                modifier = Modifier.fillMaxWidth(),
                isError = detailError.isNotEmpty()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "${detailAddress.length}/100",
                    color = if (detailAddress.length > 100) PrimaryRed else TextHint,
                    fontSize = 12.sp
                )
            }

            if (detailError.isNotEmpty()) {
                Text(
                    text = detailError,
                    color = PrimaryRed,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(0.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "设为默认地址",
                    fontSize = 15.sp,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                Switch(
                    checked = isDefault,
                    onCheckedChange = { isDefault = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrimaryRed,
                        uncheckedThumbColor = Color.Gray,
                        uncheckedTrackColor = Color.LightGray
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    nameError = if (name.isBlank()) "请输入收货人姓名" else ""
                    phoneError = when {
                        phone.isBlank() -> "请输入手机号码"
                        !phone.matches(Regex("^1[3-9]\\d{9}$")) -> "请输入正确的11位手机号"
                        else -> ""
                    }
                    provinceError = if (province.isBlank()) "请选择所在地区" else ""
                    detailError = when {
                        detailAddress.isBlank() -> "请输入详细地址"
                        detailAddress.length < 5 -> "详细地址至少5个字符"
                        else -> ""
                    }

                    if (nameError.isEmpty() && phoneError.isEmpty() && provinceError.isEmpty() && detailError.isEmpty()) {
                        onSave()
                    }
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "保存",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun TopAppBar(
    isNew: Boolean,
    onBackClick: () -> Unit,
    onSave: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBackground)
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "返回",
                tint = TextPrimary
            )
        }

        Text(
            text = if (isNew) "新增地址" else "编辑地址",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = "保存",
            fontSize = 16.sp,
            color = PrimaryRed,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .clickable(onClick = onSave)
        )
    }
}
