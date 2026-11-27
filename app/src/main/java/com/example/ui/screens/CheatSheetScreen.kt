package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.Emerald80
import com.example.ui.theme.GrayText
import com.example.ui.theme.RadarGreen

data class CheatSheetGuide(
    val title: String,
    val category: String,
    val era: String,
    val valueRating: String, // "Grail ($$$$)", "High Profit ($$$)", "Reliable ($$)"
    val quickRule: String,
    val keyChecklist: List<String>,
    val redFlags: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheatSheetScreen(
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val guides = listOf(
        CheatSheetGuide(
            title = "Single Stitch vs Double Stitch Hem",
            category = "Vintage Tees",
            era = "Pre-1994 vs Post-1994",
            valueRating = "Grail Indicator ($$$$)",
            quickRule = "Single horizontal thread on sleeve cuffs and bottom hem = 90% chance pre-1994 vintage made in USA.",
            keyChecklist = listOf(
                "Inspect inside of the sleeve cuff: look for single visible stitched line",
                "Inspect bottom waistband hem: single line of stitching indicates older manufacturing before 1994",
                "Single stitch on collar is extremely rare (mostly 70s/early 80s)",
                "Made in USA or Crafted with Pride USA tag often accompanies single stitch"
            ),
            redFlags = listOf(
                "Modern reproductions sometimes fake single stitch on hem but have double stitch on sleeves",
                "Dry rot: gently tug fabric near armpit; if it tears like paper, do NOT buy"
            )
        ),
        CheatSheetGuide(
            title = "Vintage T-Shirt Tag Chronology",
            category = "Vintage Tees",
            era = "1970s - 1990s",
            valueRating = "High Profit ($$$)",
            quickRule = "Spotting Giant, Brockum, Screen Stars, or Winterland tags turns $4 thrift tees into $150-$400 grails.",
            keyChecklist = listOf(
                "Giant by Tultex: 1990s band tees (Nirvana, Soundgarden, rap tees). Made in USA.",
                "Brockum: High-end concert merch 1988-1994 (Rolling Stones, Metallica, Pink Floyd).",
                "Screen Stars: White woven tag with star = 1980s. 'Best' 50/50 blend = early 90s.",
                "Fruit of the Loom: Black tag with fruit cluster = 90s Made in USA goldmine.",
                "Hanes Beefy-T: Orange script font = 70s/80s; Blue bar = late 80s; Red box = 90s."
            ),
            redFlags = listOf(
                "Printed neck tags without woven labels are modern (post-2005)",
                "Gildan heavy cotton printed neck tag = modern reprint with no collector value"
            )
        ),
        CheatSheetGuide(
            title = "Levi's Denim & Big 'E' Dating",
            category = "Denim & Workwear",
            era = "1960s - 1980s",
            valueRating = "Grail ($$$$)",
            quickRule = "Capital 'E' on the red tab means pre-1971. Worth $300 - $2,500+",
            keyChecklist = listOf(
                "Look at Red Tab: 'LEVI'S' with capital 'E' = Pre-1971",
                "Redline Selvedge: Turn cuff inside out. White cloth strip with red ticker thread = Pre-1984",
                "Button Stamp: Look behind top waist button. Single digit (e.g. '6' or '555' Valencia) indicates vintage American mill",
                "Care tags: Began appearing in 1971. No care tag + Big E = 1960s vintage"
            ),
            redFlags = listOf(
                "Levi's Premium modern line uses capital E on new jeans, but has modern barcode paper tags inside left pocket"
            )
        ),
        CheatSheetGuide(
            title = "Carhartt Workwear & Detroit Jackets",
            category = "Denim & Workwear",
            era = "1980s - 2000s",
            valueRating = "High Profit ($$$)",
            quickRule = "Distressed J97 Detroit jackets and blanket-lined chore coats flip for $140-$280 in Tokyo & Depop.",
            keyChecklist = listOf(
                "Look for white union tag inside lower seam with 'Made in USA'",
                "Corduroy collar + heavy cotton duck canvas outer shell",
                "Southwest Aztec / Aztec tribal blanket lining is the rarest variant ($250+)",
                "Distressing and paint splatters add authenticity patina and value"
            ),
            redFlags = listOf(
                "Pristine condition modern Carhartt made in Nicaragua/Mexico flips for only $40-$50"
            )
        ),
        CheatSheetGuide(
            title = "Pyrex & Mid-Century Glassware",
            category = "Ceramics & Glass",
            era = "1950s - 1970s",
            valueRating = "Reliable ($$ - $$$)",
            quickRule = "Butterprint, Gooseberry, and Pink Daisy patterns fetch $60 - $250 per bowl set.",
            keyChecklist = listOf(
                "Amish Butterprint: Turquoise figures with roosters and wheat on white/turquoise",
                "Gooseberry: Pink leaves and berries on white glass or white on pink",
                "Check bottom stamp: Embossed 'PYREX MADE IN USA' with model number (#401, #444)",
                "Cinderella bowls: Feature pour spouts that double as convenient handles"
            ),
            redFlags = listOf(
                "DWD (Dishwasher Damage): Dull, chalky, scratched finish drastically cuts value by 70%",
                "Lower-case 'pyrex' logos are modern soda-lime glass with low collector interest"
            )
        ),
        CheatSheetGuide(
            title = "Vintage Point-and-Shoot Cameras",
            category = "Retro Tech",
            era = "1980s - 2000s",
            valueRating = "High Profit ($$$)",
            quickRule = "Olympus Stylus Epic (Mju II) or Yashica T4 found for $5 flips for $200-$400.",
            keyChecklist = listOf(
                "Olympus Stylus Epic / Mju II: Sliding clamshell cover, 35mm f/2.8 lens",
                "Yashica T3 / T4: Carl Zeiss Tessar lens (look for red 'T*' mark)",
                "Ricoh GR1 / Minolta TC-1: Luxury compact cameras",
                "Test lens extension: Pop in a CR123A battery to verify shutter clicks"
            ),
            redFlags = listOf(
                "Focus-free plastic novelty cameras with fixed aperture are worthless"
            )
        ),
        CheatSheetGuide(
            title = "Sterling Silver Hallmarks & Marks",
            category = "Jewelry & Metals",
            era = "All Eras",
            valueRating = "Precious Metal ($$ - $$$$)",
            quickRule = "Buy any piece stamped '925', 'STERLING', or with a Lion Passant. Melt or antique value!",
            keyChecklist = listOf(
                "'925' or '925/1000' = 92.5% pure silver",
                "'STERLING' or 'STER' = Solid sterling silver",
                "British hallmarks: Lion Passant (walking lion) guarantees sterling purity",
                "Mexican silver: Stamped 'MEXICO 925' or eagle bell stamp"
            ),
            redFlags = listOf(
                "'EPNS', 'EPBM', 'SILVERPLATE', 'IS', 'QUADRUPLE PLATE' = Electroplated brass/copper. DO NOT BUY for silver value!"
            )
        )
    )

    val categories = listOf("All", "Vintage Tees", "Denim & Workwear", "Ceramics & Glass", "Retro Tech", "Jewelry & Metals")

    val filteredGuides = guides.filter { guide ->
        val matchesCategory = selectedCategory == "All" || guide.category.equals(selectedCategory, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
                guide.title.contains(searchQuery, ignoreCase = true) ||
                guide.quickRule.contains(searchQuery, ignoreCase = true) ||
                guide.keyChecklist.any { it.contains(searchQuery, ignoreCase = true) }
        matchesCategory && matchesSearch
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Title Header
        Text(
            text = "THRIFTER'S BIBLE 📖",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "Field authentication cheat sheet to spot instant grails",
            color = GrayText,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search tags, single stitch, Pyrex, Levi's...", color = GrayText, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RadarGreen) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedBorderColor = RadarGreen,
                unfocusedBorderColor = DarkSurfaceBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RadarGreen,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Guide Cards List
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredGuides) { guide ->
                CheatSheetGuideCard(guide = guide)
            }
        }
    }
}

@Composable
fun CheatSheetGuideCard(guide: CheatSheetGuide) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DarkSurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Category, Era & Rating Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = RadarGreen.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = guide.category.uppercase(),
                        color = RadarGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = AmberGold.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = guide.valueRating,
                        color = AmberGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = guide.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Era: ${guide.era}",
                color = GrayText,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Rule Box (Always visible)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = DarkSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Bookmark,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = guide.quickRule,
                        color = Color(0xFFF3F4F6),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Expanded Details
            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "AUTHENTICATION SIGNALS:",
                    color = RadarGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    guide.keyChecklist.forEach { item ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = RadarGreen,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Text(
                                text = item,
                                color = Color.White,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "RED FLAGS / DO NOT BUY:",
                    color = AlertRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    guide.redFlags.forEach { flag ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = AlertRed,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Text(
                                text = flag,
                                color = Color(0xFFFCA5A5),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isExpanded) "Tap to collapse ▲" else "Tap for checklist & red flags ▼",
                color = GrayText,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}
