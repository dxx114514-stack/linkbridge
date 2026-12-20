package com.linkbridge.app

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** EULA 同意状态：按协议版本记录，协议更新后版本号递增会重新询问。 */
object EulaPrefs {
    private const val PREFS = "eula"
    private const val KEY_VERSION = "accepted_version"

    const val VERSION = 2

    fun accepted(context: Context): Boolean =
        prefs(context).getInt(KEY_VERSION, 0) >= VERSION

    fun accept(context: Context) {
        prefs(context).edit().putInt(KEY_VERSION, VERSION).apply()
    }

    fun text(context: Context): String = try {
        context.assets.open("EULA.md").bufferedReader().use { it.readText() }
    } catch (e: Exception) {
        "无法加载协议文本，请访问 https://lb.dxxj.de5.net 查看完整协议。"
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

/** 首次启动的协议同意页：不同意则退出应用。 */
@Composable
fun EulaGate(onAgree: () -> Unit, onDecline: () -> Unit) {
    val context = LocalContext.current
    val content = remember { EulaPrefs.text(context) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Text("最终用户许可协议", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                "使用 LinkBridge 前请阅读并同意以下条款。不同意将无法使用本应用。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = content,
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDecline, modifier = Modifier.weight(1f)) {
                    Text("不同意并退出")
                }
                Button(onClick = onAgree, modifier = Modifier.weight(1f)) {
                    Text("同意并继续")
                }
            }
        }
    }
}
