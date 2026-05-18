package io.github.kanotis.aodbrightplus.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.kanotis.aodbrightplus.data.AodConfigStore
import io.github.kanotis.aodbrightplus.data.AodUiConfig
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MiuixTheme {
                MainScreen(
                    initial = AodConfigStore.read(contentResolver),
                    onSave = { cfg -> AodConfigStore.write(contentResolver, cfg) },
                    onOpenUrl = { url ->
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                )
            }
        }
    }
}

@OptIn(FlowPreview::class)
@Composable
private fun MainScreen(
    initial: AodUiConfig,
    onSave: (AodUiConfig) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var runningMultiplier by remember {
        mutableFloatStateOf(clampMultiplier(initial.runningMultiplier))
    }
    var wallpaperBrightness by remember {
        mutableFloatStateOf(clampWallpaperBrightness(initial.wallpaperBrightness))
    }
    val currentOnSave by rememberUpdatedState(onSave)

    LaunchedEffect(Unit) {
        snapshotFlow { AodUiConfig(
            runningMultiplier = clampMultiplier(runningMultiplier),
            wallpaperBrightness = clampWallpaperBrightness(wallpaperBrightness),
        ) }
            .debounce(300)
            .distinctUntilChanged()
            .collect { cfg ->
                currentOnSave(cfg)
            }
    }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = "OplusAOD亮度增强",
                color = MiuixTheme.colorScheme.secondaryContainer,
            )
        },
        containerColor = MiuixTheme.colorScheme.secondaryContainer,
    ) { paddingValues: PaddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SliderSetting(
                title = "AOD 自动亮度",
                valueText = "${formatMultiplier(runningMultiplier)}x",
                description = "越往右，息屏显示的自动亮度越高。",
                value = runningMultiplier,
                onValueChange = { runningMultiplier = clampMultiplier(it) },
                valueRange = 1.0f..2.0f,
                steps = 9,
                textFieldLabel = "倍率（1.0 - 2.0）",
                normalizeSlider = ::stepMultiplier,
                normalizeInput = ::clampMultiplier,
                format = ::formatMultiplier,
            )

            SliderSetting(
                title = "AOD 壁纸亮度",
                valueText = formatWallpaperBrightness(wallpaperBrightness),
                description = "越往右，壁纸遮罩越弱，整体观感越亮。",
                value = wallpaperBrightness,
                onValueChange = { wallpaperBrightness = clampWallpaperBrightness(it) },
                valueRange = 0.0f..1.0f,
                steps = 9,
                textFieldLabel = "亮度（0.0 - 1.0）",
                normalizeSlider = ::stepWallpaperBrightness,
                normalizeInput = ::clampWallpaperBrightness,
                format = ::formatWallpaperBrightness,
            )

            Text("修改后自动保存，通常需要重启 SystemUI 或设备后生效。")
            Text("项目链接")

            LinkRow("OplusAODBrightPlus", "https://github.com/KanoTis/OplusAODBrightPlus", onOpenUrl)
            LinkRow("原项目 ColorOS_Aod_Enhance", "https://github.com/Qjj7679/ColorOS_Aod_Enhance", onOpenUrl)
        }
    }
}

@Composable
private fun SliderSetting(
    title: String,
    valueText: String,
    description: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    textFieldLabel: String,
    normalizeSlider: (Float) -> Float,
    normalizeInput: (Float) -> Float,
    format: (Float) -> String,
) {
    var inputText by remember {
        mutableStateOf(format(value))
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title)
            Text(valueText)
        }
        Text(description)
        Slider(
            value = value,
            onValueChange = {
                val normalized = normalizeSlider(it)
                inputText = format(normalized)
                onValueChange(normalized)
            },
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = inputText,
            onValueChange = { input ->
                inputText = input
                input.toFloatOrNull()?.let { onValueChange(normalizeInput(it)) }
            },
            label = textFieldLabel,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}

@Composable
private fun LinkRow(
    title: String,
    url: String,
    onOpenUrl: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenUrl(url) }
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(title)
        Text(url)
    }
}

private fun clampMultiplier(value: Float): Float =
    value.coerceIn(1.0f, 2.0f)

private fun stepMultiplier(value: Float): Float {
    val stepped = (value.coerceIn(1.0f, 2.0f) * 10).roundToInt()
    return stepped / 10f
}

private fun formatMultiplier(value: Float): String =
    formatDecimal(clampMultiplier(value))

private fun clampWallpaperBrightness(value: Float): Float =
    value.coerceIn(0.0f, 1.0f)

private fun stepWallpaperBrightness(value: Float): Float {
    val stepped = (value.coerceIn(0.0f, 1.0f) * 10).roundToInt()
    return stepped / 10f
}

private fun formatWallpaperBrightness(value: Float): String =
    formatDecimal(clampWallpaperBrightness(value))

private fun formatDecimal(value: Float): String =
    String.format(Locale.ROOT, "%.3f", value).trimEnd('0').trimEnd('.')
