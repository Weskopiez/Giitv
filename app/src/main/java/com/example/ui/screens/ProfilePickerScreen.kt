package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.Profile
import com.example.ui.components.GiiBrandMark
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.GiiCardSurface
import com.example.ui.theme.GiiInkSurface
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiStrokeStrong
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary
import com.example.ui.tvFocusable

@Composable
fun ProfilePickerScreen(
    activeProfile: Profile,
    onSelectProfile: (Profile) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GiiInkSurface.copy(alpha = 0.92f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
            .testTag("profile_picker_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 580.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GiiBrandMark()

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.profile_gate_title),
                style = MaterialTheme.typography.displayLarge,
                color = GiiTextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.profile_gate_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = GiiTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Profile.All.forEach { profile ->
                    val isCurrent = profile.id == activeProfile.id
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(min = 150.dp, max = 230.dp)
                            .tvFocusable(
                                shape = RoundedCornerShape(24.dp),
                                scaleOnFocus = 1.07f,
                                ringWidth = 3.dp,
                                unfocusedBorder = BorderStroke(
                                    1.dp,
                                    if (isCurrent) GiiPeriwinkle else GiiStrokeStrong
                                ),
                                onClick = { onSelectProfile(profile) }
                            )
                            .background(GiiCardSurface)
                            .padding(horizontal = 20.dp, vertical = 26.dp)
                            .testTag("profile_card_${profile.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ProfileAvatar(profile = profile, sizeDp = 76)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = GiiTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = profile.roleSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = GiiTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
