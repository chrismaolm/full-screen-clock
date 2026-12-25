package com.example.domain.model

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

/**
 * Five core weather categories driving both the bottom micro-animation palette
 * and the 4 randomized micro-landscape stage scripts (20 total scenarios).
 */
enum class WeatherType(val key: String, val label: String) {
    SUNNY("sunny", "晴天"),
    CLOUDY("cloudy", "阴天"),
    RAIN_SNOW("rain_snow", "雨雪"),
    WINDY("windy", "刮风"),
    STORM("storm", "雷电")
}

/**
 * All 20 curated micro-landscape stage scripts (4 per weather category).
 */
enum class WeatherScenario(
    val weatherType: WeatherType,
    val code: String,
    val title: String,
    val subtitle: String
) {
    // Sunny (4)
    SUNNY_PICNIC(WeatherType.SUNNY, "A", "公园野餐与日光浴", "铺开野餐垫晒太阳，暖色光尘漂浮"),
    SUNNY_KITE(WeatherType.SUNNY, "B", "放风筝与追蝴蝶", "牵着风筝奔跑，蝴蝶在草地旁轻舞"),
    SUNNY_BIKE(WeatherType.SUNNY, "C", "骑行与小狗散步", "悠闲穿过舞台，轮下扬起阳光微尘"),
    SUNNY_BUBBLES(WeatherType.SUNNY, "D", "追泡泡的小孩", "拍打半透明肥皂泡，破裂化作光点"),

    // Cloudy (4)
    CLOUDY_BENCH(WeatherType.CLOUDY, "A", "长椅发呆与热咖啡", "捧着热气咖啡杯，灰白云层缓缓掠过"),
    CLOUDY_BALLOON(WeatherType.CLOUDY, "B", "缓慢漂流的气球", "素雅灰蓝中保留一抹温柔亮色"),
    CLOUDY_CAT(WeatherType.CLOUDY, "C", "屋檐下的打盹小猫", "路灯下呼吸起伏，几片羽毛悠然飘落"),
    CLOUDY_FREEZE(WeatherType.CLOUDY, "D", "木头人捉迷藏", "一转身，小伙伴定格成滑稽姿势"),

    // Rain / Snow (4)
    RAIN_SNOW_SKATE(WeatherType.RAIN_SNOW, "A", "冰面滑冰留痕", "戴围巾滑行转圈，冰面留出白色弧痕"),
    RAIN_SNOW_UMBRELLA(WeatherType.RAIN_SNOW, "B", "撑伞踩水坑", "透明雨伞走过雨帘，地面荡开水波"),
    RAIN_SNOW_SNOWMAN(WeatherType.RAIN_SNOW, "C", "堆雪人与霜花", "携手推雪球打招呼，角落霜花闪烁"),
    RAIN_SNOW_SNOWBALL(WeatherType.RAIN_SNOW, "D", "打雪仗闹剧", "矮雪墙后互掷雪球，溅起蓬松白雾"),

    // Windy (4)
    WINDY_HAT(WeatherType.WINDY, "A", "迎风追帽子的旅人", "按住帽子小跑，追赶飘飞的围巾"),
    WINDY_LEAVES(WeatherType.WINDY, "B", "落叶旋风舞", "树叶螺旋横穿舞台，旅人侧身前行"),
    WINDY_WINDMILL(WeatherType.WINDY, "C", "风车与摇曳芒草", "小风车加速旋转，草丛同步大幅起伏"),
    WINDY_SUPERHERO(WeatherType.WINDY, "D", "披着床单当超人", "披风迎风猎猎起飞，小狗一旁跃起"),

    // Thunderstorm (4)
    STORM_EAVES(WeatherType.STORM, "A", "闪电照亮屋檐", "远处闪电划过，照亮檐下剪影"),
    STORM_SQUALL(WeatherType.STORM, "B", "乌云聚散与斜风急雨", "倾斜急雨落下，低空云层翻涌溅水"),
    STORM_LANTERN(WeatherType.STORM, "C", "抱膝躲雨的小动物", "温暖灯笼微光摇晃，守护檐下同伴"),
    STORM_COUNT(WeatherType.STORM, "D", "窗边数闪电的小孩", "捂耳缩团数秒，雷过后偷笑探头");

    companion object {
        fun forType(type: WeatherType): List<WeatherScenario> =
            entries.filter { it.weatherType == type }

        fun randomFor(type: WeatherType, exclude: WeatherScenario? = null, rng: Random = Random.Default): WeatherScenario {
            val candidates = forType(type)
            val filtered = if (exclude != null && candidates.size > 1) {
                candidates.filter { it != exclude }
            } else {
                candidates
            }
            return filtered[rng.nextInt(filtered.size)]
        }
    }
}

/**
 * Independent lightweight micro-animations rendered strictly below the main clock digits.
 */
enum class MicroAnimKind(val label: String) {
    BREATHING_ORBS("呼吸光点"),
    MINI_TICK_DIAL("微缩指针"),
    CHARGE_RIPPLE("充电波纹"),
    STAR_TWINKLE("星芒闪烁"),
    HORIZON_WAVE("微光律动");

    companion object {
        fun randomExcept(current: MicroAnimKind?, rng: Random = Random.Default): MicroAnimKind {
            val list = if (current != null && entries.size > 1) entries.filter { it != current } else entries
            return list[rng.nextInt(list.size)]
        }
    }
}

data class DayForecast(
    val weatherType: WeatherType,
    val tempLowC: Int,
    val tempHighC: Int,
    val currentTempC: Int,
    val humidityPercent: Int,
    val windKmh: Int,
    val conditionLabel: String,
    val adviceClothing: String,
    val adviceCommute: String,
    val adviceSleep: String
)

data class CityWeatherPreset(
    val id: String,
    val name: String,
    val today: DayForecast,
    val tomorrow: DayForecast
)

val DefaultCityWeatherPresets: List<CityWeatherPreset> = listOf(
    CityWeatherPreset(
        id = "beijing",
        name = "北京",
        today = DayForecast(
            weatherType = WeatherType.RAIN_SNOW,
            tempLowC = -4,
            tempHighC = 2,
            currentTempC = -1,
            humidityPercent = 62,
            windKmh = 14,
            conditionLabel = "零星小雪",
            adviceClothing = "羽绒外套配围巾，注意保暖",
            adviceCommute = "路面微滑，出行预留余量",
            adviceSleep = "室内偏干，床头可放温水"
        ),
        tomorrow = DayForecast(
            weatherType = WeatherType.SUNNY,
            tempLowC = -3,
            tempHighC = 5,
            currentTempC = 3,
            humidityPercent = 35,
            windKmh = 9,
            conditionLabel = "晴朗微凉",
            adviceClothing = "轻便大衣，午后阳光舒适",
            adviceCommute = "能见度佳，适合早起出行",
            adviceSleep = "夜间清冷，建议开启微暖光"
        )
    ),
    CityWeatherPreset(
        id = "shanghai",
        name = "上海",
        today = DayForecast(
            weatherType = WeatherType.CLOUDY,
            tempLowC = 7,
            tempHighC = 13,
            currentTempC = 10,
            humidityPercent = 71,
            windKmh = 11,
            conditionLabel = "多云阴天",
            adviceClothing = "针织叠穿风衣，早晚防凉",
            adviceCommute = "体感温和，适宜慢步通勤",
            adviceSleep = "微湿轻凉，搭配低亮度柔暗"
        ),
        tomorrow = DayForecast(
            weatherType = WeatherType.RAIN_SNOW,
            tempLowC = 6,
            tempHighC = 11,
            currentTempC = 8,
            humidityPercent = 86,
            windKmh = 16,
            conditionLabel = "细雨绵绵",
            adviceClothing = "防水外套，避免裤脚受潮",
            adviceCommute = "记得随身带伞，注意积水",
            adviceSleep = "雨声助眠，适合静夜琥珀光"
        )
    ),
    CityWeatherPreset(
        id = "shenzhen",
        name = "深圳",
        today = DayForecast(
            weatherType = WeatherType.SUNNY,
            tempLowC = 16,
            tempHighC = 23,
            currentTempC = 21,
            humidityPercent = 54,
            windKmh = 12,
            conditionLabel = "晴空暖阳",
            adviceClothing = "薄长袖或衬衫，轻松透气",
            adviceCommute = "紫外线中等，午后适度遮阳",
            adviceSleep = "体感舒爽，开窗微风正好"
        ),
        tomorrow = DayForecast(
            weatherType = WeatherType.STORM,
            tempLowC = 15,
            tempHighC = 21,
            currentTempC = 18,
            humidityPercent = 88,
            windKmh = 28,
            conditionLabel = "局地雷阵雨",
            adviceClothing = "速干衣裤，备一件薄外搭",
            adviceCommute = "雷电时段尽量避开户外空地",
            adviceSleep = "关好门窗，调低屏幕亮度"
        )
    ),
    CityWeatherPreset(
        id = "hangzhou",
        name = "杭州",
        today = DayForecast(
            weatherType = WeatherType.WINDY,
            tempLowC = 4,
            tempHighC = 11,
            currentTempC = 8,
            humidityPercent = 50,
            windKmh = 24,
            conditionLabel = "阵风微寒",
            adviceClothing = "防风夹克与高领内搭",
            adviceCommute = "骑行留意侧风，收好随身物",
            adviceSleep = "风声轻鸣，注意肩颈保暖"
        ),
        tomorrow = DayForecast(
            weatherType = WeatherType.CLOUDY,
            tempLowC = 5,
            tempHighC = 12,
            currentTempC = 9,
            humidityPercent = 64,
            windKmh = 10,
            conditionLabel = "云层舒缓",
            adviceClothing = "柔和毛衣配休闲外套",
            adviceCommute = "空气清润，出行节奏舒适",
            adviceSleep = "推荐雾绿或冰蓝色温"
        )
    ),
    CityWeatherPreset(
        id = "chengdu",
        name = "成都",
        today = DayForecast(
            weatherType = WeatherType.STORM,
            tempLowC = 10,
            tempHighC = 15,
            currentTempC = 12,
            humidityPercent = 84,
            windKmh = 20,
            conditionLabel = "夜雨伴雷",
            adviceClothing = "保暖卫衣与防雨外层",
            adviceCommute = "晚间雨势较急，尽量少驾车",
            adviceSleep = "静谧暗蓝背景最护眼"
        ),
        tomorrow = DayForecast(
            weatherType = WeatherType.WINDY,
            tempLowC = 9,
            tempHighC = 16,
            currentTempC = 13,
            humidityPercent = 58,
            windKmh = 22,
            conditionLabel = "雨后起风",
            adviceClothing = "轻便冲锋衣，防风又利落",
            adviceCommute = "空气清新，记得系紧帽子",
            adviceSleep = "适宜早休，关闭多余灯光"
        )
    )
)

data class WeatherStagePalette(
    val skyTop: Color,
    val skyBottom: Color,
    val horizonColor: Color,
    val silhouette: Color,
    val silhouetteSoft: Color,
    val accent: Color,
    val particle: Color,
    val groundGlow: Color
)

/**
 * Low-saturation, calm atmospheric palettes crafted so both bright daytime charging
 * and ultra-dim OLED ambient mode blend seamlessly behind the minimalist clock.
 */
object WeatherPalettes {
    fun forType(type: WeatherType, isAmbientMode: Boolean): WeatherStagePalette {
        val base = when (type) {
            WeatherType.SUNNY -> WeatherStagePalette(
                skyTop = Color(0xFF0E1B2B),
                skyBottom = Color(0xFF1F364C),
                horizonColor = Color(0xFFEBD2A4).copy(alpha = 0.24f),
                silhouette = Color(0xFFEDE4D2),
                silhouetteSoft = Color(0xFFCBBFA8),
                accent = Color(0xFFE7BC78),
                particle = Color(0xFFFFE5A8),
                groundGlow = Color(0xFFE7BC78).copy(alpha = 0.14f)
            )
            WeatherType.CLOUDY -> WeatherStagePalette(
                skyTop = Color(0xFF131922),
                skyBottom = Color(0xFF232D3B),
                horizonColor = Color(0xFFBFC8D6).copy(alpha = 0.18f),
                silhouette = Color(0xFFD5DCE6),
                silhouetteSoft = Color(0xFF9AA7B8),
                accent = Color(0xFFD49A8A),
                particle = Color(0xFFD0D8E4),
                groundGlow = Color(0xFF9AA7B8).copy(alpha = 0.08f)
            )
            WeatherType.RAIN_SNOW -> WeatherStagePalette(
                skyTop = Color(0xFF0E1624),
                skyBottom = Color(0xFF1B2B3F),
                horizonColor = Color(0xFFCFE0F2).copy(alpha = 0.26f),
                silhouette = Color(0xFFE4ECF4),
                silhouetteSoft = Color(0xFF9EB4CC),
                accent = Color(0xFFB48C86),
                particle = Color(0xFFEBF4FF),
                groundGlow = Color(0xFFA9C8E8).copy(alpha = 0.12f)
            )
            WeatherType.WINDY -> WeatherStagePalette(
                skyTop = Color(0xFF111D24),
                skyBottom = Color(0xFF20333C),
                horizonColor = Color(0xFFC2D4CC).copy(alpha = 0.22f),
                silhouette = Color(0xFFE1ECE8),
                silhouetteSoft = Color(0xFF9CB4AA),
                accent = Color(0xFFCFA77F),
                particle = Color(0xFFE5F0EC),
                groundGlow = Color(0xFFAEC8BE).copy(alpha = 0.09f)
            )
            WeatherType.STORM -> WeatherStagePalette(
                skyTop = Color(0xFF080C15),
                skyBottom = Color(0xFF131C2E),
                horizonColor = Color(0xFF8EA4C8).copy(alpha = 0.20f),
                silhouette = Color(0xFFC9D5E8),
                silhouetteSoft = Color(0xFF7D90B0),
                accent = Color(0xFFE6BE7A),
                particle = Color(0xFFB8C9E6),
                groundGlow = Color(0xFF7D90B0).copy(alpha = 0.09f)
            )
        }
        return if (isAmbientMode) {
            base.copy(
                skyTop = Color(0xFF020305),
                skyBottom = Color(0xFF080B10),
                horizonColor = base.horizonColor.copy(alpha = base.horizonColor.alpha * 0.55f),
                silhouette = base.silhouette.copy(alpha = 0.52f),
                silhouetteSoft = base.silhouetteSoft.copy(alpha = 0.36f),
                accent = base.accent.copy(alpha = 0.48f),
                particle = base.particle.copy(alpha = 0.44f),
                groundGlow = base.groundGlow.copy(alpha = base.groundGlow.alpha * 0.45f)
            )
        } else {
            base
        }
    }
}

/**
 * Refined low-saturation Morandi & gentle vintage accent colors for layered characters,
 * hats, scarves, bags, umbrellas, balloons, kites, lanterns, and playful props.
 * Automatically dims and desaturates in ambient/night low-brightness mode.
 */
object MorandiPalette {
    val HazeBlue = Color(0xFF7B95AE)
    val OatBeige = Color(0xFFD6C6B2)
    val CreamWhite = Color(0xFFEEE8DC)
    val MustardYellow = Color(0xFFD8AF5E)
    val DustyRose = Color(0xFFC98D92)
    val SageGreen = Color(0xFF8AA896)
    val NavyBlue = Color(0xFF42546E)
    val BrickRed = Color(0xFFB8635A)
    val KhakiCoat = Color(0xFFB5A082)
    val CharcoalPants = Color(0xFF4A505A)
    val CocoaBrown = Color(0xFF6B5344)
    val SoftSkin = Color(0xFFE7CEB7)
    val WarmHair = Color(0xFF4A3B33)

    // Translucent retro/macaron balloon & kite tints
    val CoralOrange = Color(0xFFDC8D72)
    val MintGreen = Color(0xFF8EC2B0)
    val CreamYellow = Color(0xFFE9D396)
    val SakuraPink = Color(0xFFDFB0B8)
    val SkyCyan = Color(0xFF8CBFD6)

    // Nature / prop accents
    val AmberLeaf = Color(0xFFD49E58)
    val RustRed = Color(0xFFB5604F)
    val CarrotOrange = Color(0xFFD97D45)
    val CalicoOrange = Color(0xFFD29361)
    val LanternGlow = Color(0xFFF0C678)
    val WoodHandle = Color(0xFF7A5B47)
    val RainCoatYellow = Color(0xFFE0C26C)
    val OverallsDenim = Color(0xFF627E9B)

    fun adapt(color: Color, isAmbientMode: Boolean, alphaScale: Float = 1f): Color {
        val base = if (!isAmbientMode) {
            color
        } else {
            val luma = 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
            val gray = Color(luma * 0.62f, luma * 0.62f, luma * 0.65f, color.alpha)
            Color(
                red = color.red * 0.28f + gray.red * 0.72f,
                green = color.green * 0.28f + gray.green * 0.72f,
                blue = color.blue * 0.28f + gray.blue * 0.72f,
                alpha = color.alpha * 0.68f
            )
        }
        return base.copy(alpha = (base.alpha * alphaScale).coerceIn(0f, 1f))
    }
}
