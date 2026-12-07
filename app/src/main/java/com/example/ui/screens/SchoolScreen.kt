package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AquaSoundEngine
import com.example.data.AquaDroidEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.LocalAppStrings
import com.example.i18n.localizedName
import com.example.model.DroidMood
import com.example.model.EvolutionStage
import com.example.model.GrowthStage
import com.example.model.SchoolCurriculumCatalog
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.AmbientAeroWaterOverlay
import com.example.ui.components.AquaDroidAvatar
import com.example.ui.components.AquaDropsBadge
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.theme.AeroCoral
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanBright
import com.example.ui.theme.AeroCyanDeep
import com.example.ui.theme.AeroMint
import com.example.ui.theme.AeroSolarAmber
import kotlinx.coroutines.delay

@Composable
fun SchoolScreen(
    activeDroid: AquaDroidEntity?,
    progress: PlayerProgressEntity,
    onEnroll: (Boolean) -> Unit,
    onStudyLesson: () -> Unit,
    onMingleForFriend: () -> Unit,
    onRespondFriendRequest: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeDroid == null) return
    val strings = LocalAppStrings.current
    val stage = activeDroid.growthStage

    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val bgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF06162B), Color(0xFF0B2747), Color(0xFF051426)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFD6F7FF), Color(0xFFF0FBFF), Color(0xFFC8F2FF)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_marine_school_bg),
            contentDescription = stringResource(R.string.cd_marine_school_bg),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isDark) 0.22f else 0.34f)
        )
        AmbientAeroWaterOverlay()

        // 1. Restricted for EGG & BABY ("los menores bebés no pueden ir")
        if (stage == GrowthStage.EGG || stage == GrowthStage.BABY) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                AeroGlassCard(
                    accentGlow = AeroSolarAmber,
                    cornerRadius = 30.dp,
                    contentPadding = PaddingValues(22.dp),
                    modifier = Modifier.fillMaxWidth().testTag("school_baby_locked_card")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AeroSolarAmber.copy(alpha = 0.22f),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = AeroSolarAmber, modifier = Modifier.size(34.dp))
                            }
                        }
                        Text(strings.schoolBabyLockedTitle, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${activeDroid.name} (${stage.localizedName(strings.language)}): ${strings.schoolBabyLockedDesc}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AquaDroidAvatar(
                            elementType = activeDroid.elementType,
                            stage = activeDroid.stage,
                            growthStage = activeDroid.growthStage,
                            mood = activeDroid.mood,
                            hueShift = activeDroid.hueShift,
                            avatarSize = 140.dp
                        )
                    }
                }
            }
            return
        }

        // 2. First-Person Enrollment Flow (for Primaria in CHILD or Secundaria upgrade in TEEN/ADULT)
        val isSecondary = stage == GrowthStage.TEEN || stage == GrowthStage.ADULT
        val needsEnrollment = if (isSecondary) !activeDroid.isEnrolledHighSchool else !activeDroid.isEnrolledElementary

        if (needsEnrollment) {
            FirstPersonEnrollmentFlow(
                droid = activeDroid,
                isHighSchool = isSecondary,
                hapticsEnabled = progress.hapticsEnabled,
                onCompleteEnroll = { onEnroll(isSecondary) }
            )
            return
        }

        // 3. Live Public Classroom + Real-time Topics + CPU Classmates
        val availableTopics = remember(stage) { SchoolCurriculumCatalog.topicsForStage(stage) }
        val subjects = remember(availableTopics) { availableTopics.map { it.subject }.distinct() }
        var selectedSubject by remember(stage) { mutableStateOf<String?>(null) }
        val filteredTopics = remember(availableTopics, selectedSubject) {
            if (selectedSubject == null) availableTopics else availableTopics.filter { it.subject == selectedSubject }
        }
        var topicIndex by remember(selectedSubject, stage) { mutableIntStateOf(0) }
        val currentTopic = filteredTopics.getOrElse(topicIndex % filteredTopics.size.coerceAtLeast(1)) { availableTopics.first() }
        var liveStepIndex by remember(currentTopic.id) { mutableIntStateOf(0) }

        // Real-time blackboard step progression
        LaunchedEffect(currentTopic.id) {
            liveStepIndex = 0
            while (true) {
                delay(2800L)
                liveStepIndex = (liveStepIndex + 1) % currentTopic.explainSteps.size.coerceAtLeast(1)
            }
        }

        val classmates = remember(stage) { SchoolCurriculumCatalog.classmatesForStage(stage) }
        val pendingFriend = SchoolCurriculumCatalog.classmateById(activeDroid.pendingFriendRequestId)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSecondary) strings.highSchoolTitle else strings.schoolTitle,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${strings.schoolGradePrefix} ${activeDroid.schoolGrade}° · ${availableTopics.size} ${strings.schoolTopicsSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AquaDropsBadge(drops = progress.aquaDrops)
                }
            }

            // Pending CPU Friend Request Banner (2 buttons: Accept / Reject)
            if (pendingFriend != null) {
                item {
                    AeroGlassCard(
                        accentGlow = AeroMint,
                        cornerRadius = 26.dp,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("school_friend_request_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AquaDroidAvatar(
                                    elementType = pendingFriend.elementType,
                                    stage = EvolutionStage.NUCLEO,
                                    growthStage = if (pendingFriend.isSecondary) GrowthStage.TEEN else GrowthStage.CHILD,
                                    mood = DroidMood.EMOCIONADO,
                                    hueShift = pendingFriend.hueShift,
                                    avatarSize = 68.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${pendingFriend.name} (${pendingFriend.gradeLabel})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(pendingFriend.inviteLine, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = strings.friendRequestTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExpressiveSpringButton(
                                    text = strings.friendAccept,
                                    icon = Icons.Rounded.Check,
                                    onClick = { onRespondFriendRequest(true) },
                                    containerColor = AeroMint,
                                    hapticsEnabled = progress.hapticsEnabled,
                                    testTag = "school_accept_friend",
                                    modifier = Modifier.weight(1f)
                                )
                                ExpressiveSpringButton(
                                    text = strings.friendReject,
                                    icon = Icons.Rounded.Close,
                                    onClick = { onRespondFriendRequest(false) },
                                    containerColor = AeroCoral,
                                    hapticsEnabled = progress.hapticsEnabled,
                                    testTag = "school_reject_friend",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Live Public Classroom Visual Stage + Real-time Holo-Blackboard
            item {
                AeroGlassCard(
                    accentGlow = AeroCyanBright,
                    cornerRadius = 28.dp,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.School, contentDescription = null, tint = AeroCyanDeep, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.schoolLiveBoardTitle, style = MaterialTheme.typography.titleSmall)
                            }
                            Surface(shape = CircleShape, color = AeroCyan.copy(alpha = 0.2f)) {
                                Text(
                                    text = currentTopic.subject,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Glowing Holo-Chalkboard
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF0A3248), Color(0xFF062035))))
                                .border(2.dp, Color(0xFF6FE7FF).copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${topicIndex + 1}/${filteredTopics.size} · ${currentTopic.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF9BF6FF),
                                    fontWeight = FontWeight.Bold
                                )
                                AnimatedContent(
                                    targetState = currentTopic.explainSteps.getOrElse(liveStepIndex) { "" },
                                    label = "board_step_anim"
                                ) { stepText ->
                                    Text(
                                        text = stepText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    currentTopic.explainSteps.indices.forEach { idx ->
                                        Box(
                                            modifier = Modifier
                                                .height(5.dp)
                                                .weight(1f)
                                                .clip(CircleShape)
                                                .background(if (idx == liveStepIndex) AeroMint else Color.White.copy(alpha = 0.25f))
                                        )
                                    }
                                }
                            }
                        }

                        // Public Classroom Desks: Active AquaDroid + CPU Classmates
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AquaDroidAvatar(
                                    elementType = activeDroid.elementType,
                                    stage = activeDroid.stage,
                                    growthStage = activeDroid.growthStage,
                                    mood = DroidMood.EMOCIONADO,
                                    hueShift = activeDroid.hueShift,
                                    equippedClothingId = activeDroid.equippedClothingId,
                                    equippedAccessoryId = activeDroid.equippedAccessoryId,
                                    avatarSize = 76.dp
                                )
                                Text(activeDroid.name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            classmates.take(3).forEach { peer ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AquaDroidAvatar(
                                        elementType = peer.elementType,
                                        stage = EvolutionStage.NUCLEO,
                                        growthStage = if (peer.isSecondary) GrowthStage.TEEN else GrowthStage.CHILD,
                                        mood = DroidMood.FELIZ,
                                        hueShift = peer.hueShift,
                                        avatarSize = 62.dp
                                    )
                                    Text(peer.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExpressiveSpringButton(
                                text = strings.schoolTakeNotesButton,
                                icon = Icons.Rounded.MenuBook,
                                onClick = onStudyLesson,
                                containerColor = AeroMint,
                                hapticsEnabled = progress.hapticsEnabled,
                                testTag = "school_study_button",
                                modifier = Modifier.weight(1.25f)
                            )
                            ExpressiveSpringButton(
                                text = strings.schoolNextTopicButton,
                                icon = Icons.Rounded.FastForward,
                                onClick = {
                                    AquaSoundEngine.playTapBubble()
                                    topicIndex = (topicIndex + 1) % filteredTopics.size.coerceAtLeast(1)
                                },
                                containerColor = AeroCyanDeep,
                                hapticsEnabled = progress.hapticsEnabled,
                                testTag = "school_next_topic_button",
                                modifier = Modifier.weight(0.95f)
                            )
                        }
                    }
                }
            }

            // Subject Filter Chips
            item {
                Text(strings.schoolSubjectsTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSubject == null,
                            onClick = { selectedSubject = null },
                            label = { Text("${strings.catAll} (${availableTopics.size})") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AeroCyan.copy(alpha = 0.28f))
                        )
                    }
                    items(subjects) { subject ->
                        FilterChip(
                            selected = selectedSubject == subject,
                            onClick = { selectedSubject = subject },
                            label = { Text(subject) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AeroCyan.copy(alpha = 0.28f))
                        )
                    }
                }
            }

            // Topic List Preview
            items(filteredTopics.take(24), key = { it.id }) { topic ->
                val isSelected = topic.id == currentTopic.id
                AeroGlassCard(
                    accentGlow = if (isSelected) AeroCyan else null,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            topicIndex = filteredTopics.indexOfFirst { it.id == topic.id }.coerceAtLeast(0)
                            AquaSoundEngine.playTapBubble()
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(topic.title, style = MaterialTheme.typography.titleSmall)
                            Text(topic.subject, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        if (topic.isSecondary) {
                            Surface(shape = CircleShape, color = Color(0xFF6C5CE7).copy(alpha = 0.18f)) {
                                Text(
                                    text = "Secundaria",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // CPU Classmates + Mingle at Recess Button
            item {
                AeroGlassCard(
                    accentGlow = AeroSolarAmber,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.schoolClassmatesTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${activeDroid.friendIds().size}/${classmates.size} ♥",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(classmates, key = { it.id }) { peer ->
                                val isFriend = activeDroid.friendIds().contains(peer.id)
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isFriend) AeroMint.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.55f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isFriend) AeroMint else Color.White)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(10.dp).width(96.dp)
                                    ) {
                                        AquaDroidAvatar(
                                            elementType = peer.elementType,
                                            stage = EvolutionStage.NUCLEO,
                                            growthStage = if (peer.isSecondary) GrowthStage.TEEN else GrowthStage.CHILD,
                                            mood = if (isFriend) DroidMood.RADIANTE else DroidMood.FELIZ,
                                            hueShift = peer.hueShift,
                                            avatarSize = 54.dp
                                        )
                                        Text(peer.name, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                        Text(peer.gradeLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFF0A4366), maxLines = 1)
                                        if (isFriend) {
                                            Text("♥ ${strings.inSanctuary}", style = MaterialTheme.typography.labelSmall, color = AeroMint, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        ExpressiveSpringButton(
                            text = strings.schoolCheckFriendChance,
                            icon = Icons.Rounded.GroupAdd,
                            onClick = onMingleForFriend,
                            containerColor = AeroSolarAmber,
                            contentColor = Color(0xFF281800),
                            hapticsEnabled = progress.hapticsEnabled,
                            testTag = "school_mingle_friend_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FirstPersonEnrollmentFlow(
    droid: AquaDroidEntity,
    isHighSchool: Boolean,
    hapticsEnabled: Boolean,
    onCompleteEnroll: () -> Unit
) {
    val strings = LocalAppStrings.current
    var step by remember { mutableIntStateOf(0) } // 0: walk in FP, 1: sign form, 2: enter room
    val walkZoom = remember { Animatable(1f) }
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    val currentStroke = remember { mutableStateListOf<Offset>() }

    LaunchedEffect(step) {
        if (step == 0) {
            walkZoom.snapTo(1f)
            walkZoom.animateTo(1.38f, tween(2100, easing = FastOutSlowInEasing))
            step = 1
        } else if (step == 2) {
            AquaSoundEngine.playSchoolBell()
            delay(1300L)
            onCompleteEnroll()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (step) {
            0 -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(32.dp))
                        .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(32.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_marine_school_bg),
                        contentDescription = stringResource(R.string.cd_marine_school_bg),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = walkZoom.value
                                scaleY = walkZoom.value
                            }
                    )
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xCC062038),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = AeroCyanBright)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.schoolIntroWalk,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            1 -> {
                AeroGlassCard(
                    accentGlow = AeroCyanBright,
                    cornerRadius = 30.dp,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("school_enrollment_form")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Draw, contentDescription = null, tint = AeroCyanDeep)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isHighSchool) strings.highSchoolTitle else strings.schoolTitle,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(strings.schoolEnrollDocTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.72f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${strings.nameLabel}: ${droid.name} (${droid.growthStage.localizedName(strings.language)})", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF062038))
                                Text("${strings.schoolGradePrefix}: ${if (isHighSchool) "7° Secundaria Abisal" else "1° Primaria Marina"}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF0B466C))
                                Text(strings.schoolSignHereHint, style = MaterialTheme.typography.labelSmall, color = Color(0xFF0B466C))
                            }
                        }

                        // Interactive Finger-Drawing Signature Pad!
                        val hasSigned = strokes.isNotEmpty() || currentStroke.isNotEmpty()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White.copy(alpha = 0.94f))
                                .border(2.dp, if (hasSigned) AeroMint else AeroCyan, RoundedCornerShape(22.dp))
                                .testTag("school_signature_pad")
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { start ->
                                            currentStroke.clear()
                                            currentStroke.add(start)
                                            AquaSoundEngine.playSignPen()
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            currentStroke.add(change.position)
                                        },
                                        onDragEnd = {
                                            if (currentStroke.isNotEmpty()) {
                                                strokes.add(currentStroke.toList())
                                                currentStroke.clear()
                                            }
                                        }
                                    )
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawLine(
                                    Color(0xFF94A3B8),
                                    Offset(24f, size.height * 0.76f),
                                    Offset(size.width - 24f, size.height * 0.76f),
                                    2f
                                )
                                val allLists = strokes + listOf(currentStroke.toList())
                                allLists.forEach { pts ->
                                    if (pts.size > 1) {
                                        val path = Path().apply {
                                            moveTo(pts.first().x, pts.first().y)
                                            pts.drop(1).forEach { lineTo(it.x, it.y) }
                                        }
                                        drawPath(path, AeroCyanDeep, style = Stroke(7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                    } else if (pts.size == 1) {
                                        drawCircle(AeroCyanDeep, 4f, pts.first())
                                    }
                                }
                            }
                            if (!hasSigned) {
                                Text(
                                    text = "✍️ ${strings.schoolSignHereHint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B),
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    strokes.clear()
                                    currentStroke.clear()
                                },
                                modifier = Modifier.weight(0.8f)
                            ) {
                                Text(strings.schoolClearSign)
                            }
                            ExpressiveSpringButton(
                                text = strings.schoolSignConfirm,
                                icon = Icons.Rounded.Check,
                                onClick = { step = 2 },
                                containerColor = AeroMint,
                                hapticsEnabled = hapticsEnabled,
                                testTag = "school_sign_confirm_button",
                                modifier = Modifier.weight(1.3f)
                            )
                        }
                    }
                }
            }
            else -> {
                AeroGlassCard(
                    accentGlow = AeroMint,
                    cornerRadius = 30.dp,
                    contentPadding = PaddingValues(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AeroMint, modifier = Modifier.size(44.dp))
                        Text(strings.schoolEnterAnimText, style = MaterialTheme.typography.titleLarge)
                        AquaDroidAvatar(
                            elementType = droid.elementType,
                            stage = droid.stage,
                            growthStage = droid.growthStage,
                            mood = DroidMood.RADIANTE,
                            hueShift = droid.hueShift,
                            avatarSize = 150.dp
                        )
                    }
                }
            }
        }
    }
}
