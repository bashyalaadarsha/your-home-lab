package np.com.aadarshabashyal.yourhomelab.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Clean Blue & Light-Blue Visual Identity
val PrimaryBlue = Color(0xFF1565C0)
val OnPrimaryWhite = Color(0xFFFFFFFF)
val PrimaryContainerLightBlue = Color(0xFFD6E8FF)
val OnPrimaryContainerDeepBlue = Color(0xFF001D36)

val SecondarySlateBlue = Color(0xFF4A607A)
val SecondaryContainerSoft = Color(0xFFDCE7F5)
val TertiaryTeal = Color(0xFF006A6A)
val TertiaryContainerSoft = Color(0xFFBCEBEB)

val NeutralBackgroundLight = Color(0xFFF7F9FC)
val NeutralSurfaceLight = Color(0xFFFFFFFF)
val NeutralSurfaceVariantLight = Color(0xFFEAF0F7)
val NeutralOutlineLight = Color(0xFFC4CEDB)

val NeutralBackgroundDark = Color(0xFF0F141A)
val NeutralSurfaceDark = Color(0xFF161D26)
val NeutralSurfaceVariantDark = Color(0xFF212B38)
val NeutralOutlineDark = Color(0xFF3A4656)

val StatusOnlineGreen = Color(0xFF1E8E3E)
val StatusWarningAmber = Color(0xFFE37400)
val StatusErrorRed = Color(0xFFD93025)

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerLightBlue,
    onPrimaryContainer = OnPrimaryContainerDeepBlue,
    secondary = SecondarySlateBlue,
    secondaryContainer = SecondaryContainerSoft,
    tertiary = TertiaryTeal,
    tertiaryContainer = TertiaryContainerSoft,
    background = NeutralBackgroundLight,
    surface = NeutralSurfaceLight,
    surfaceVariant = NeutralSurfaceVariantLight,
    outline = NeutralOutlineLight,
    error = StatusErrorRed
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD6E8FF),
    secondary = Color(0xFFB5C7DE),
    secondaryContainer = Color(0xFF334861),
    tertiary = Color(0xFF80CBC4),
    background = NeutralBackgroundDark,
    surface = NeutralSurfaceDark,
    surfaceVariant = NeutralSurfaceVariantDark,
    outline = NeutralOutlineDark,
    error = Color(0xFFF28B82)
)

val HomeLabTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
)

@Composable
fun HomeLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = HomeLabTypography,
        content = content
    )
}
