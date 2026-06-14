package com.example.shop.ui.screens.settings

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.CardBackground
import com.example.shop.ui.theme.DividerColor
import com.example.shop.ui.theme.PrimaryRed
import com.example.shop.ui.theme.TextPrimary
import com.example.shop.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit = {}
) {
    var notificationEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        TopAppBar(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            SettingsGroup(title = "账户设置") {
                SettingItem(
                    icon = "👤",
                    title = "个人资料",
                    onClick = { }
                )

                Divider(color = DividerColor)

                SettingItem(
                    icon = "🔐",
                    title = "修改密码",
                    onClick = { }
                )

                Divider(color = DividerColor)

                SettingItemWithSwitch(
                    icon = "🔔",
                    title = "消息通知",
                    isChecked = notificationEnabled,
                    onCheckedChange = { notificationEnabled = it }
                )

                Divider(color = DividerColor)

                SettingItem(
                    icon = "🌐",
                    title = "语言设置",
                    subtitle = "简体中文",
                    onClick = { }
                )
            }

            SettingsGroup(title = "隐私与安全") {
                SettingItem(
                    icon = "🔒",
                    title = "隐私政策",
                    onClick = { }
                )

                Divider(color = DividerColor)

                SettingItem(
                    icon = "📋",
                    title = "用户协议",
                    onClick = { }
                )

                Divider(color = DividerColor)

                SettingItem(
                    icon = "🗑️",
                    title = "清除缓存",
                    subtitle = "23.5MB",
                    onClick = { }
                )
            }

            SettingsGroup(title = "其他") {
                SettingItem(
                    icon = "⭐",
                    title = "给我们评分",
                    onClick = { }
                )

                Divider(color = DividerColor)

                SettingItem(
                    icon = "💬",
                    title = "意见反馈",
                    onClick = { }
                )

                Divider(color = DividerColor)

                SettingItem(
                    icon = "ℹ️",
                    title = "关于我们",
                    subtitle = "v1.0.0",
                    onClick = { }
                )

                Divider(color = DividerColor)

                SettingItem(
                    icon = "📱",
                    title = "检查更新",
                    onClick = { }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = PrimaryRed
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "退出登录",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "版本 1.0.0",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun TopAppBar(onBackClick: () -> Unit) {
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
            text = "设置",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardBackground)
    ) {
        content()
    }
}

@Composable
private fun SettingItem(
    icon: String,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            fontSize = 20.sp,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            fontSize = 15.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        if (subtitle != null) {
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(end = 4.dp)
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "",
            tint = Color.Gray,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingItemWithSwitch(
    icon: String,
    title: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            fontSize = 20.sp,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            fontSize = 15.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryRed,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color.LightGray
            )
        )
    }
}
