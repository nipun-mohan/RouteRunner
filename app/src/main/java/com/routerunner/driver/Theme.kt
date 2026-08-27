package com.routerunner.driver
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val Ink=Color(0xFF111827); val BrandBlue=Color(0xFF4255E8); val BrandGreen=Color(0xFF12A66A); val WarmOrange=Color(0xFFFF7A45); val Mist=Color(0xFFF4F6FB)
private val colors=lightColorScheme(primary=BrandBlue,onPrimary=Color.White,secondary=BrandGreen,tertiary=WarmOrange,background=Mist,surface=Color.White,onBackground=Ink,onSurface=Ink,outline=Color(0xFFDDE2EE))
@Composable fun RouteRunnerTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme=colors,typography=Typography(),content=content)
