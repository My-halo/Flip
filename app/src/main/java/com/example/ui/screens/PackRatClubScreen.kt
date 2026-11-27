package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LocalBuyerBounty
import com.example.data.model.PackRatMembership
import com.example.ui.MainViewModel
import com.example.ui.components.ChameleonControlBar
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.Emerald80
import com.example.ui.theme.GrayText
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.WarmParchmentGrey
import com.example.ui.theme.WeatheredStone

@Composable
fun PackRatClubScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val bounties by viewModel.buyerBounties.collectAsState()
    val membershipTier by viewModel.currentMembershipTier.collectAsState()

    var activeTab by remember { mutableStateOf("BOUNTIES") } // "BOUNTIES" or "MEMBERSHIP" or "DECLUTTER"
    var fulfilledMessage by remember { mutableStateOf<String?>(null) }
    var showReleaseInfoDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Screen Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Curio Guild & Bounties",
                    color = AntiqueParchmentText,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = OldPenmanshipFontFamily
                )
                Text(
                    text = "Turn historical treasures into cash & fulfill collector bounties",
                    color = WarmParchmentGrey,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Serif
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SaddleLeatherDark,
                    border = BorderStroke(1.dp, AntiqueBrass)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(14.dp))
                        Text(
                            text = membershipTier.uppercase(),
                            color = AntiqueBrass,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }
                }

                IconButton(
                    onClick = { showReleaseInfoDialog = true },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Release Specs & Privacy", tint = GrayText)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chameleon Buyer Psychology Bar
        ChameleonControlBar(viewModel = viewModel)

        Spacer(modifier = Modifier.height(14.dp))

        // Navigation Mode Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = activeTab == "BOUNTIES",
                onClick = { activeTab = "BOUNTIES" },
                label = { Text("Local Buyer Bounties (${bounties.size})", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(14.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RadarGreen,
                    selectedLabelColor = Color.Black
                ),
                modifier = Modifier.weight(1f)
            )

            FilterChip(
                selected = activeTab == "MEMBERSHIP",
                onClick = { activeTab = "MEMBERSHIP" },
                label = { Text("Pack Rat Pro Club", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(14.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AmberGold,
                    selectedLabelColor = Color.Black
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeTab == "BOUNTIES") {
            // Local Buyers Bounties Feed
            Text(
                text = "NEIGHBORHOOD BUYERS READY WITH CASH TODAY",
                color = GrayText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(bounties) { bounty ->
                    BuyerBountyCard(
                        bounty = bounty,
                        onFulfill = {
                            viewModel.fulfillBounty(bounty.id)
                            fulfilledMessage = "Connected with ${bounty.buyerName}! They are waiting for pickup."
                        }
                    )
                }
            }
        } else {
            // Membership Tiers Section
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Mascot Banner Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RusticObsidian),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RusticPewter)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_rustic_leather_vault),
                            contentDescription = "Antique Leather Journal Vault",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Column {
                            Text(
                                text = "CURIO GUILD MEMBERSHIP",
                                color = AntiqueBrass,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                            Text(
                                text = "The Explorer's Guild Ledger",
                                color = AntiqueParchmentText,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Normal,
                                fontFamily = OldPenmanshipFontFamily
                            )
                            Text(
                                text = "Directly matched with authentic antiquarians so historical finds find a worthy home.",
                                color = WarmParchmentGrey,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }
                }

                // Tier 1: Free
                MembershipTierCard(
                    tier = PackRatMembership(
                        tierName = "Attic Scavenger",
                        priceText = "FREE",
                        badge = "STARTER",
                        description = "For casual weekend thrifters & yard sale hunters.",
                        benefits = listOf(
                            "10 Gemini Live Vision scans/day",
                            "Basic resale comps & profit margins",
                            "Browse neighborhood garage clusters",
                            "3 local buyer connections per week"
                        ),
                        isCurrent = membershipTier == "Attic Scavenger"
                    ),
                    onSelect = { viewModel.setMembershipTier("Attic Scavenger") }
                )

                // Tier 2: Pack Rat Pro ($9.99/mo)
                MembershipTierCard(
                    tier = PackRatMembership(
                        tierName = "Pack Rat Pro",
                        priceText = "$9.99 / mo",
                        badge = "MOST POPULAR 🔥",
                        description = "For collectors & flippers turning junk into consistent profit.",
                        benefits = listOf(
                            "UNLIMITED Gemini 2.5 Flash live scans",
                            "Instant Local Buyer Cash Alerts (never sit in the sun)",
                            "Host unlimited Live Virtual Yard Sales from your couch",
                            "Priority Garage Cluster GPS notifications",
                            "1-Tap cross-post listing generator (eBay / FB Marketplace)"
                        ),
                        isCurrent = membershipTier == "Pack Rat Pro"
                    ),
                    highlightColor = RadarGreen,
                    onSelect = { viewModel.setMembershipTier("Pack Rat Pro") }
                )

                // Tier 3: Grail Syndicate ($19.99/mo)
                MembershipTierCard(
                    tier = PackRatMembership(
                        tierName = "Grail Syndicate",
                        priceText = "$19.99 / mo",
                        badge = "COMMERCIAL / ESTATE",
                        description = "For full-time flippers, estate pickers & warehouse hoarders.",
                        benefits = listOf(
                            "All Pack Rat Pro benefits included",
                            "Multi-room closet / attic bulk scanner",
                            "Exclusive estate cleanout early-access radar",
                            "VIP Local Cash buyer verification badge",
                            "Direct phone/SMS bounty routing"
                        ),
                        isCurrent = membershipTier == "Grail Syndicate"
                    ),
                    highlightColor = AmberGold,
                    onSelect = { viewModel.setMembershipTier("Grail Syndicate") }
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        if (fulfilledMessage != null) {
            AlertDialog(
                onDismissRequest = { fulfilledMessage = null },
                title = { Text("Local Buyer Connected! 🤝", color = Color.White, fontWeight = FontWeight.Bold) },
                text = { Text(fulfilledMessage!!, color = Color.White) },
                confirmButton = {
                    Button(
                        onClick = { fulfilledMessage = null },
                        colors = ButtonDefaults.buttonColors(containerColor = RadarGreen)
                    ) {
                        Text("Awesome", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = DarkSurface
            )
        }

        if (showReleaseInfoDialog) {
            AlertDialog(
                onDismissRequest = { showReleaseInfoDialog = false },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = RadarGreen)
                        Text("Release & Data Privacy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = RadarGreen.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, RadarGreen)
                        ) {
                            Text(
                                text = "PRODUCTION RELEASE v1.0.0 • READY FOR APP STORES",
                                color = RadarGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "Thrift & Grip",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Smart live scanner for thrift hunting and retail clearance arbitrage. Evaluates real-time market going rates, vintage authenticity signals, and rarity scores; locates active neighborhood garage clusters; connects with local cash buyers; streams virtual yard sales live; and features an adaptive chameleon visual psychology background.",
                            color = GrayText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        HorizontalDivider(color = DarkSurfaceBorder)

                        Text(
                            text = "ZERO SENSITIVE DATA POLICY",
                            color = AmberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = RadarGreen, modifier = Modifier.size(16.dp))
                                Text("No Personal Tracking: No personal emails, passwords, or device identifiers are collected or tracked.", color = Color.White, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = RadarGreen, modifier = Modifier.size(16.dp))
                                Text("Local Storage: Saved gripped items, prices, and notes remain private in on-device SQLite database.", color = Color.White, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = RadarGreen, modifier = Modifier.size(16.dp))
                                Text("Zero Sensitive Keys in APK: API credentials securely managed through BuildConfig/Secrets without hardcoding.", color = Color.White, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = RadarGreen, modifier = Modifier.size(16.dp))
                                Text("Least Privilege: Camera and vibrate permissions used exclusively for live scanner HUD & tactile grip alerts.", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showReleaseInfoDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = RadarGreen)
                    ) {
                        Text("Close", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = DarkSurface
            )
        }
    }
}

@Composable
fun BuyerBountyCard(
    bounty: LocalBuyerBounty,
    onFulfill: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DarkSurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Buyer Info + Urgency badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AmberGold,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = bounty.buyerAvatarInitial,
                                color = Color.Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(bounty.buyerName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.Verified, contentDescription = null, tint = RadarGreen, modifier = Modifier.size(14.dp))
                        }
                        Text("${bounty.distanceMiles} mi away • ${bounty.timeRemaining}", color = GrayText, fontSize = 10.sp)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = RadarGreen.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, RadarGreen)
                ) {
                    Text(
                        text = bounty.offeringPriceRange,
                        color = RadarGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Item Wanted
            Text(
                text = "HUNTING: ${bounty.itemWanted}",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "\"${bounty.notes}\"",
                color = Color(0xFFD1D5DB),
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action Button: Fulfill Bounty / Cash in!
            Button(
                onClick = onFulfill,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (bounty.isFulfilled) DarkSurfaceVariant else RadarGreen),
                shape = RoundedCornerShape(10.dp),
                enabled = !bounty.isFulfilled
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = if (bounty.isFulfilled) GrayText else Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (bounty.isFulfilled) "Bounty Claimed ✓" else "I Have This! Claim $${bounty.maxBudget.toInt()} Cash 💰",
                    color = if (bounty.isFulfilled) GrayText else Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun MembershipTierCard(
    tier: PackRatMembership,
    highlightColor: Color = RadarGreen,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (tier.isCurrent) 2.dp else 1.dp, if (tier.isCurrent) highlightColor else DarkSurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = highlightColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = tier.badge,
                        color = highlightColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = tier.priceText,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tier.tierName,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = tier.description,
                color = GrayText,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tier.benefits.forEach { benefit ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = highlightColor, modifier = Modifier.size(16.dp))
                        Text(benefit, color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tier.isCurrent) DarkSurfaceVariant else highlightColor
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (tier.isCurrent) "Current Membership Active ✓" else "Upgrade to ${tier.tierName}",
                    color = if (tier.isCurrent) Color.White else Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
