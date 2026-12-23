package com.isep.walletsaver.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.isep.walletsaver.R
import com.isep.walletsaver.ui.theme.WalletSaverTheme
import com.isep.walletsaver.ui.theme.WalletTheme

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val colors = WalletTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))

        Image(
            painter = painterResource(R.drawable.piggy_happy),
            contentDescription = null,
            modifier = Modifier.size(width = 144.dp, height = 134.dp),
        )

        Row(
            modifier = Modifier.padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.splash_title),
                style = MaterialTheme.typography.displayLarge,
                color = colors.ink,
            )
            Text(
                text = stringResource(R.string.splash_title_accent),
                style = MaterialTheme.typography.displayLarge,
                color = colors.coral,
                modifier = Modifier.padding(start = 10.dp),
            )
        }

        Text(
            text = stringResource(R.string.splash_tagline),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
            ),
            color = colors.ink2,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp),
        )

        Row(
            modifier = Modifier.padding(top = 42.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(6.dp).background(colors.primary.copy(alpha = 0.3f), CircleShape))
            Box(Modifier.size(6.dp).background(colors.primary.copy(alpha = 0.6f), CircleShape))
            Box(Modifier.size(6.dp).background(colors.primary, CircleShape))
        }

        Text(
            text = stringResource(R.string.splash_loading),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = colors.ink3,
            modifier = Modifier.padding(top = 10.dp),
        )

        Spacer(Modifier.weight(1f))

        Text(
            text = stringResource(R.string.splash_footer),
            style = MaterialTheme.typography.labelSmall,
            color = colors.ink3,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        )
    }
}

@Preview(name = "Splash - Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SplashLightPreview() {
    WalletSaverTheme(darkTheme = false) {
        SplashScreen()
    }
}

@Preview(name = "Splash - Dark", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SplashDarkPreview() {
    WalletSaverTheme(darkTheme = true) {
        SplashScreen()
    }
}
