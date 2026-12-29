package ir.radioonline.app.data

/**
 * Curated list of Iranian online radio stations.
 *
 * To add a station: append a [Station] to [builtIn] with a new unique [Station.id].
 * All URLs below were checked and answered with an audio stream (HTTPS, so they also
 * work on modern Android versions). Streams can stop working at any time; remove or
 * replace a station here when that happens.
 */
object Stations {

    val builtIn: List<Station> = listOf(
        // ---------------- خبر و گفتگو ----------------
        Station(
            id = "iranintl",
            name = "ایران اینترنشنال",
            url = "https://stream.radiojar.com/iintl_c",
            category = StationCategory.NEWS,
            description = "خبر و تحلیل از ایران و جهان"
        ),
        Station(
            id = "radiofarda",
            name = "رادیو فردا",
            url = "https://stream.radiojar.com/cp13r2cpn3quv",
            category = StationCategory.NEWS,
            description = "خبر، تحلیل و گفتگو"
        ),
        Station(
            id = "radiozza",
            name = "رادیو زن زندگی آزادی",
            url = "https://listen.radioking.com/radio/526993/stream/585379",
            category = StationCategory.NEWS,
            description = "خبر، سیاست و موسیقی"
        ),
        Station(
            id = "mojahed",
            name = "رادیو مجاهد",
            url = "https://s2.radio.co/s830691c74/listen",
            category = StationCategory.NEWS,
            description = "خبر و گفتگو"
        ),
        Station(
            id = "mojdeh",
            name = "رادیو مژده",
            url = "https://ic2326.c1261.fastserv.com/rm128",
            category = StationCategory.NEWS,
            description = "موسیقی و گفتگوی فارسی"
        ),
        Station(
            id = "parstoday_en",
            name = "پارس تودی (انگلیسی)",
            url = "https://live4.presstv.ir/irib/irib8/playlist.m3u8",
            category = StationCategory.NEWS,
            description = "رادیو انگلیسی صداوسیما"
        ),
        Station(
            id = "iranradio_en",
            name = "ایران رادیو (انگلیسی)",
            url = "https://live.iranradio.ir:8000/live-en.mp3",
            category = StationCategory.NEWS,
            description = "برنامه‌های انگلیسی ایران رادیو"
        ),

        // ---------------- موسیقی و پاپ ----------------
        Station(
            id = "navahang",
            name = "رادیو نواهنگ",
            url = "https://navairan.com/;stream.nsv",
            category = StationCategory.MUSIC,
            description = "موسیقی پاپ و ایرانی"
        ),
        Station(
            id = "faaz",
            name = "رادیو فاز",
            url = "https://free.rcast.net/230792",
            category = StationCategory.MUSIC,
            description = "موسیقی و میکس"
        ),
        Station(
            id = "simorgh2",
            name = "رادیو سیمرغ ۲",
            url = "https://stream.zeno.fm/jl8n7thgcdftv",
            category = StationCategory.MUSIC,
            description = "موسیقی ایرانی"
        ),
        Station(
            id = "yarplus2",
            name = "رادیو یار پلاس ۲",
            url = "https://stream.zeno.fm/yxemzpoaocavv",
            category = StationCategory.MUSIC,
            description = "موسیقی و درخواست آهنگ"
        ),
        Station(
            id = "yarla",
            name = "رادیو یار لس‌آنجلس",
            url = "https://stream.zeno.fm/oyb5oh6ne3tuv",
            category = StationCategory.MUSIC,
            description = "موسیقی ایرانی"
        ),
        Station(
            id = "radio_go",
            name = "رادیو گو",
            url = "https://stream.zeno.fm/v5kxmagseg0uv",
            category = StationCategory.MUSIC,
            description = "موسیقی پاپ"
        ),
        Station(
            id = "hamrah",
            name = "رادیو همراه",
            url = "https://stream.zenolive.com/gxdq0awu30duv.aac",
            category = StationCategory.MUSIC,
            description = "موسیقی و همراهی"
        ),
        Station(
            id = "avazfarsi",
            name = "آواز فارسی",
            url = "https://radio.avazfarsi.com:8000/radio.mp3",
            category = StationCategory.MUSIC,
            description = "بهترین موسیقی فارسی ۲۴ ساعته"
        ),
        Station(
            id = "shadi",
            name = "رادیو شادی",
            url = "https://ice9.securenetsystems.net/SHADI",
            category = StationCategory.MUSIC,
            description = "موسیقی شاد فارسی"
        ),
        Station(
            id = "meher",
            name = "رادیو مهر",
            url = "https://streams.radio.co/s08eb94fbc/listen",
            category = StationCategory.MUSIC,
            description = "موسیقی ایرانی"
        ),
        Station(
            id = "farsifrequency",
            name = "فرکانس فارسی",
            url = "https://stream.zeno.fm/3q0k3nxazjkvv",
            category = StationCategory.MUSIC,
            description = "موسیقی و برنامه‌های فارسی"
        ),
        Station(
            id = "maestro",
            name = "رادیو ماسترو",
            url = "https://radio.themaestroradio.com/listen/maestro_iran_iraq/radio.mp3",
            category = StationCategory.MUSIC,
            description = "پاپ ایرانی، عراقی و منطقه‌ای"
        ),
        Station(
            id = "persianvibe",
            name = "پرشین وایب رادیو",
            url = "https://radio.aydayazdani.com/stream",
            category = StationCategory.MUSIC,
            description = "موسیقی پرشین"
        ),

        // ---------------- سنتی و اصیل ----------------
        Station(
            id = "simorgh",
            name = "رادیو سیمرغ (موسیقی اصیل)",
            url = "https://stream.zeno.fm/9svfnobkrxrvv",
            category = StationCategory.TRADITIONAL,
            description = "موسیقی اصیل و سنتی ایرانی"
        ),
        Station(
            id = "javdan",
            name = "رادیو جاودان",
            url = "https://a7.asurahosting.com/listen/radio_javdan/radio.mp3",
            category = StationCategory.TRADITIONAL,
            description = "نوستالژی، پاپ و موسیقی سنتی"
        ),

        // ---------------- قرآن و مذهبی ----------------
        Station(
            id = "quran_fa",
            name = "ترجمه فارسی قرآن",
            url = "https://serverkw.quran-uni.com:8144/;",
            category = StationCategory.QURAN,
            description = "ترجمه و تلاوت قرآن به فارسی"
        ),
        Station(
            id = "quran_ar",
            name = "رادیو قرآن (عربی)",
            url = "https://stream.radiojar.com/8s5u5tpdtwzuv",
            category = StationCategory.QURAN,
            description = "تلاوت قرآن کریم"
        ),

        // ---------------- استانی و محلی ----------------
        Station(
            id = "gachsaran",
            name = "رادیو گچساران",
            url = "https://radio.gachsaran.org/gach",
            category = StationCategory.LOCAL,
            description = "موسیقی فولکلور و محلی"
        ),
        Station(
            id = "hamsafar",
            name = "رادیو همسفر",
            url = "https://n0a.radiojar.com/pyea7q9h5ehvv",
            category = StationCategory.LOCAL,
            description = "همراه جاده؛ موسیقی و گفتگو"
        )
    )
}
