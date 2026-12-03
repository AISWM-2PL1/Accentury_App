package com.accentury.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.accentury.app.ui.theme.ButtonLabel
import com.accentury.app.ui.theme.Dimens
import com.accentury.app.ui.theme.LightPoint
import com.accentury.app.ui.theme.LightPointForeground
import com.accentury.app.ui.theme.Motion
import com.accentury.app.ui.theme.Radius
import com.accentury.app.ui.theme.Spacing
import com.accentury.app.ui.theme.accenturyColors
import com.accentury.app.ui.theme.isReducedMotionEnabled

/**
 * 버튼 무게 (KAN-148, 모양은 KAN-288 디자인 3).
 *
 * - [Primary] 주동작 (녹음 시작·다음·허용). 화면에서 유일하게 벽돌로 꽉 찬 면이고 종이 그림자가 있다
 * - [Secondary] 보조 (재녹음·재시도·취소). 크림 면에 잉크 1dp 테두리, 그림자 없음
 * - [Text] 이탈·종료. 흐린 잉크 글자라 무게를 가장 뺀다. 밑줄은 누르는 동안, 그리고 키보드·D-패드 포커스 중에 긋는다
 *   (KAN-311 시안 `.btn--text:active`, 포커스는 KAN-367). 웹 글자 버튼의 포커스 표시는 밑줄이 아니라 전역 `:focus-visible` outline이다
 * - [Destructive] 되돌릴 수 없는 확인 ([그만두기]·[탈퇴]). 크림 면에 벽돌 1.5dp 테두리·벽돌 글자 —
 *   벽돌 채움이면 주 버튼과 같은 무게라 "눌러도 되는 쪽"으로 읽힌다 (시안 HIG 수정 50·50b, 2026-11-16 두 앱 공통 결정)
 */
enum class ButtonVariant { Primary, Secondary, Text, Destructive }

/**
 * 공통 버튼 (KAN-148, 형태는 KAN-288 디자인 3). 웹의 `.btn`과 같은 모양·같은 값이다 —
 * 두 런타임이 한 테스트 안에서 번갈아 나오므로 버튼이 서로 다르게 생기면 바로 보인다.
 *
 * 주 버튼은 오려 낸 종이다: 오른쪽·아래로 어긋난 자리에 [paperShadow]가 단색 면 한 겹을 깔고, 누르면 본체가
 * 정확히 그만큼 내려가 그림자를 덮는다. 총 차지 높이는 눌림 전후로 같아서 옆 요소가 밀리지 않는다.
 * 그림자는 주 버튼에만 있다 — 화면에 떠 있는 종이가 둘이면 어느 쪽을 눌러야 하는지가 흐려진다.
 *
 * 비활성은 불투명도가 아니라 **모양**으로 말한다 (시안 `.btn:disabled`): 그림자색 면·흐린 잉크 테두리와 글자,
 * 그림자 없음. 동의 화면의 「동의하고 계속」처럼 "아직 못 누른다"가 화면의 정보인 자리에서 흐린 벽돌은
 * 눌리는 버튼과 구별되지 않았다.
 *
 * 최소 높이는 주 버튼이 [Dimens.controlHeightLg], 나머지가 [Dimens.touchTargetMin]이다 — 둘 다 48dp (KAN-354).
 * 라벨은 Jua다 — 주·보조·위험 확인 17, 글자 버튼 16 ([ButtonLabel], 2026-11-12 결정 KAN-311·KAN-354). 디자인 3의
 * 「버튼 라벨은 본문 산세리프」 규칙을 바꿨다. Jua는 굵기가 400 하나뿐이라 굵기를 주지 않는다(합성 볼드 방지, [Typography]).
 *
 * 눌림은 [Motion.PRESS] 75ms이고 주·보조·위험 확인 버튼이 모두 그림자 자리로 내려간다 ([sinksOnPress], KAN-369).
 * 웹 `.btn--secondary:active`도 같은 거리만큼 내려가고, 보조·위험 버튼은 [paperShadow]가 그림자 없이 자리만 비워 둬
 * 눌림 거리가 같다. 위험 확인은 웹에 전용 규칙이 없어 보조와 같게 했다 (2026-12-02 결정). 글자 버튼은 밑줄만 긋는다.
 * 움직임 줄이기([isReducedMotionEnabled])면 내려가지 않는다 — 그림자도 그대로라 눌러도 모양이 바뀌지 않는다.
 *
 * @param leading 라벨 앞 그림 (시안 「다시 시도」 새로고침, KAN-224 IdP 로고). 라벨과 8dp 사이를 두고 함께 가운데에 선다
 * @param trailing 라벨 뒤 그림 (시안 「다음 →」·「계속」 화살표). [leading]과 같은 규칙이다
 *
 * 그림의 색은 라벨 색을 따른다 — `Icon`은 [LocalContentColor]를 tint로 읽는다. 크기는 시안 20dp를 호출자가 준다.
 *
 * @param horizontalPadding 라벨 좌우 여백 (시안 `.btn` 24). 폭이 정해진 좁은 버튼(확인 창 두 칸)만 줄인다 — 라벨은 가운데라
 *   글자가 남는 폭에 들어가는 한 모양은 같고, 넘칠 때 줄바꿈되는 폭만 달라진다
 */
@Composable
fun AccenturyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    horizontalPadding: Dp = Spacing.x6,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // 키보드·D-패드 포커스도 밑줄로 보인다(KAN-367) - 테마가 ripple을 꺼 TextButton의 포커스 표시가 사라졌다.
    // clickable 포커스는 터치 모드 밖에서만 생겨 손가락 탭 뒤에는 밑줄이 남지 않는다
    val focused by interaction.collectIsFocusedAsState()

    if (variant == ButtonVariant.Text) {
        TextButton(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interaction,
            modifier = modifier.defaultMinSize(minHeight = Dimens.touchTargetMin),
        ) {
            ButtonContent(
                text = text,
                style = ButtonLabel.Text.copy(
                    textDecoration = if ((pressed || focused) && enabled) TextDecoration.Underline else TextDecoration.None,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                leading = leading,
                trailing = trailing,
            )
        }
        return
    }

    val colors = MaterialTheme.accenturyColors

    val isPrimary = variant == ButtonVariant.Primary
    // 주동작에만 가벼운 탭 (KAN-258 B안). 햅틱은 아껴 써야 뜻이 남아서 보조·텍스트 버튼은 떨지 않는다.
    val view = LocalView.current
    val click = if (isPrimary) ({ view.performHaptic(Haptic.Tap); onClick() }) else onClick
    val shape = RoundedCornerShape(Radius.md)

    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val brick = LightPoint
    // (면, 테두리, 글자). 비활성은 변형과 무관하게 한 모양이다.
    val (fill, line, label) = when {
        !enabled -> Triple(colors.primaryDim, muted, muted)
        isPrimary -> Triple(brick, brick, LightPointForeground)
        variant == ButtonVariant.Destructive -> Triple(MaterialTheme.colorScheme.background, brick, brick)
        else -> Triple(MaterialTheme.colorScheme.background, ink, ink)
    }

    // 눌림은 0..1 한 값이다 - 본체가 내려가는 거리를 x·y 따로 애니메이션하면 두 축이
    // 미세하게 어긋나 종이가 비스듬히 미끄러진다.
    val reducedMotion = isReducedMotionEnabled()
    val sink by animateFloatAsState(
        targetValue = if (sinksOnPress(variant, pressed, enabled, reducedMotion)) 1f else 0f,
        animationSpec = tween(
            durationMillis = Motion.PRESS,
            easing = Motion.easeOut,
        ),
        label = "buttonSink",
    )

    Box(
        modifier = modifier
            .paperShadow(colors.primaryDim, Radius.md, visible = isPrimary && enabled)
            .offset(x = sink * Dimens.paperShadowX, y = sink * Dimens.paperShadowY)
            .defaultMinSize(
                minWidth = MIN_BUTTON_WIDTH,
                minHeight = if (isPrimary) Dimens.controlHeightLg else Dimens.touchTargetMin,
            )
            .clip(shape)
            .background(fill)
            .border(
                width = if (variant == ButtonVariant.Destructive) DESTRUCTIVE_BORDER else BUTTON_BORDER,
                color = line,
                shape = shape,
            )
            .clickableButton(enabled, interaction, click)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        // 앞뒤 그림도 본체 안에 그려야 눌림을 함께 탄다.
        ButtonContent(text = text, style = ButtonLabel.Regular, color = label, leading = leading, trailing = trailing)
    }
}

/**
 * 누르는 동안 본체가 그림자 자리로 내려가는지 (KAN-369). 전에는 주 버튼만 내려가 보조·위험 버튼은 눌러도
 * 아무 반응이 없었다(App PR #89 리뷰) — ripple도 꺼 두었기 때문이다. 글자 버튼은 종이가 아니라 내려갈 바닥이 없다.
 */
internal fun sinksOnPress(
    variant: ButtonVariant,
    pressed: Boolean,
    enabled: Boolean,
    reducedMotion: Boolean,
): Boolean = variant != ButtonVariant.Text && pressed && enabled && !reducedMotion

/** 라벨과 앞뒤 그림 한 줄. 그림은 라벨 색을 [LocalContentColor]로 받는다 */
@Composable
private fun ButtonContent(
    text: String,
    style: TextStyle,
    color: Color,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
) {
    CompositionLocalProvider(LocalContentColor provides color) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ICON_GAP)) {
            leading?.invoke()
            Text(text, style = style, color = color)
            trailing?.invoke()
        }
    }
}

/** 시안 `.btn` gap 8px */
private val ICON_GAP = Spacing.x2

/** 라벨이 짧아도 손가락이 닿을 만큼은 넓게 잡는다 */
private val MIN_BUTTON_WIDTH = 120.dp

/** 테두리 굵기. 시안 `.btn`은 1px, 벽돌 외곽선 확인 버튼만 1.5px다 */
private val BUTTON_BORDER = 1.dp
private val DESTRUCTIVE_BORDER = 1.5.dp

/** ripple 없이 누름 상태만 받는다 - 눌림 표현은 주·보조·위험 버튼 모두 종이가 내려가는 것으로 한다 ([sinksOnPress], KAN-369) */
private fun Modifier.clickableButton(
    enabled: Boolean,
    interaction: MutableInteractionSource,
    onClick: () -> Unit,
): Modifier = this.clickable(
    interactionSource = interaction,
    indication = null,
    enabled = enabled,
    onClick = onClick,
)
