package ir.radioonline.app.data

/**
 * Official IRIB (IranSeda) radio channels.
 *
 * All streams are the official Telewebion CDN HLS playlists
 * (https://ncdn.telewebion.ir/<descriptor>/live/playlist.m3u8) and the logos come from
 * the Telewebion channels CDN. To add a station: append a [Station] to [builtIn] with a
 * new unique [Station.id]. Streams can stop working at any time; remove or replace a
 * station here when that happens.
 */
object Stations {

    private const val STREAM_BASE = "https://ncdn.telewebion.ir"
    private const val LOGO_BASE = "https://static.telewebion.ir/channelsLogo"

    private fun stream(descriptor: String): String =
        "$STREAM_BASE/$descriptor/live/playlist.m3u8"

    private fun logo(hash: String): String = "$LOGO_BASE/$hash/default"

    val builtIn: List<Station> = listOf(
        // ---------------- خبر و گفتگو ----------------
        Station(
            id = "irib_radioiran",
            name = "رادیو ایران",
            url = stream("radioiran"),
            category = StationCategory.NEWS,
            description = "شبکه‌ی سراسری رادیو ایران",
            logoUrl = logo("MGJkNGU4MTYzOWE3MGQ5NmU2ODk0Yzc5OGRhOTNjOTk2MTllNjAwYmYyMzE0NjUyMTg0ZDZhMTQwZDMzZDhhNQ")
        ),
        Station(
            id = "irib_radiopayam",
            name = "رادیو پیام",
            url = stream("radiopayam"),
            category = StationCategory.NEWS,
            description = "اخبار، ترافیک و اطلاع‌رسانی",
            logoUrl = logo("OGRiM2I1ZjY3ZmNlOTdlMTgwYjk1MTg1YWY3MDYyYWIwMzZiYzJjNzgzNTViYTIzYWMwNTg3MzFlYjRmZTNhNQ")
        ),
        Station(
            id = "irib_radiogoftogo",
            name = "رادیو گفتگو",
            url = stream("radiogoftogo"),
            category = StationCategory.NEWS,
            description = "گفتگو و مناظره‌های خبری",
            logoUrl = logo("YThmMDY0MTQ4MWEzNzdjNDUxNmJhZjdlODNjNWY4ODNkMmQzNDI4OTBhYjYyZDgyZDI0MDdlMzU4MTlmOWZmZQ")
        ),
        Station(
            id = "irib_radiotehran",
            name = "رادیو تهران",
            url = stream("radiotehran"),
            category = StationCategory.NEWS,
            description = "شبکه‌ی استانی تهران",
            logoUrl = logo("6bd4f383-6b4d-45b6-b69c-5e030a93a042")
        ),
        Station(
            id = "irib_radioeghtesad",
            name = "رادیو اقتصاد",
            url = stream("radioeghtesad"),
            category = StationCategory.NEWS,
            description = "اخبار و تحلیل اقتصادی",
            logoUrl = logo("MjdiMjY4YzEzYmI2ZjY1OWQ1NzRlZGY2NTNiYzBkMTMxOTFjZDMyOWJmYWU1MGM1YTc1ODRlNDUwNTIyOGRlNA")
        ),

        // ---------------- موسیقی و سرگرمی ----------------
        Station(
            id = "irib_radioava",
            name = "رادیو آوا",
            url = stream("radioava"),
            category = StationCategory.MUSIC,
            description = "موسیقی و ترانه‌های ایرانی",
            logoUrl = logo("ODk2OGQ4OGUzODRiYTVkYTNkZTk1ODcxNDdmY2NhOTdjNjdiMmFjM2Q1NDljMzY5YjZkODFjZTU4MGQxNmE4YQ")
        ),
        Station(
            id = "irib_radiojavan",
            name = "رادیو جوان",
            url = stream("radiojavan"),
            category = StationCategory.MUSIC,
            description = "موسیقی جوانان",
            logoUrl = logo("YzFkOTVmNDI3NTI4MDkzYTEwMWQzNDIyNzhhZmM3NzhmMzc4MTExOTVjYzJmYzI1OWMwOTE5MzM0ZTVkZTVjYQ")
        ),
        Station(
            id = "irib_radiosaba",
            name = "رادیو صبا",
            url = stream("radiosaba"),
            category = StationCategory.MUSIC,
            description = "موسیقی سنتی و فضای شاد",
            logoUrl = logo("NDAyZGMwOTgyNTZmMTNlNDRmNjJkMWUzZTlhNmEwMzJiODhmZmFiNTIzZDRiMTVhNDA0MDZlYTljOGM3Y2MyNQ")
        ),
        Station(
            id = "irib_radionamayesh",
            name = "رادیو نمایش",
            url = stream("radionamayesh"),
            category = StationCategory.MUSIC,
            description = "نمایش رادیویی و داستان",
            logoUrl = logo("ZmNjYWM4YWFkM2VhMmJiMWY1NzRhMWVmY2VlODljZWFmYWZiZGY4NWQ0OTAxYmU2YjQ3OGFlNjk0YTU1YTc4YQ")
        ),
        Station(
            id = "irib_radiofarhang",
            name = "رادیو فرهنگ",
            url = stream("radiofarhang"),
            category = StationCategory.MUSIC,
            description = "فرهنگ، ادب و هنر",
            logoUrl = logo("2016a911-5b68-4e64-a68b-b130fc065546")
        ),

        // ---------------- مذهبی ----------------
        Station(
            id = "irib_radioquran",
            name = "رادیو قرآن",
            url = stream("radioquran"),
            category = StationCategory.RELIGIOUS,
            description = "تلاوت و معارف قرآن کریم",
            logoUrl = logo("MDE1ZjBhNzk0ZDJlNjRmY2IyNGRmY2E2MDMzOGEwYTI4N2EwZTIwYWZmODBiNGZjODE4ZGYwNGM2YTVkNjdkYw")
        ),
        Station(
            id = "irib_radiotartil",
            name = "رادیو ترتیل",
            url = stream("radiotartil"),
            category = StationCategory.RELIGIOUS,
            description = "ترتیل قرآن کریم",
            logoUrl = logo("YjAxZWZlYzljYTdkOGUwY2FkMjIzZjUzM2EyODkwMDkwMmQzOGViODAzYTFlYWMyZTlkYjIyNzI3YzZhZGVmNg")
        ),
        Station(
            id = "irib_radiomaaref",
            name = "رادیو معارف",
            url = stream("radiomaaref"),
            category = StationCategory.RELIGIOUS,
            description = "معارف اسلامی و دینی",
            logoUrl = logo("MzQ3NmE5NjZiYTY1Y2NjNTlmODk3ZmRjNDc1OTVjNWEyMTM5Mzc3MThiMjExYTU3Y2I5OGZlZDE5OThlNTE3MA")
        ),
        Station(
            id = "irib_radioziarat",
            name = "رادیو زیارت",
            url = stream("radioziarat"),
            category = StationCategory.RELIGIOUS,
            description = "پخش زنده از حرم‌ها و اماکن زیارتی",
            logoUrl = logo("MjRhZTBhMDU2YmJmMDVlN2RjNTAyZDMyMjc5ZTlmMDg4ZjU0ZDJiM2Y2Yzk3ZTMzMDY4YTQxNjdlNWY1NjJmMA")
        ),

        // ---------------- ورزش و سلامت ----------------
        Station(
            id = "irib_radiovarzesh",
            name = "رادیو ورزش",
            url = stream("radiovarzesh"),
            category = StationCategory.SPORT,
            description = "اخبار و گزارش‌های ورزشی",
            logoUrl = logo("YjZlMmQyMmM3MDkxNmRkOTYwNWM3MDBmM2FmOGEyZWRjNTE5NjliN2Y2Njc5N2JlNjY4NTZmYTMzOWE2ZTc4Yw")
        ),
        Station(
            id = "irib_radiosalamat",
            name = "رادیو سلامت",
            url = stream("radiosalamat"),
            category = StationCategory.SPORT,
            description = "سلامت، تغذیه و پزشکی",
            logoUrl = logo("MTFkZDZlMWM2OTJlYWJiZDFkMWZjZTc2ZmRjYmJiODhlOTUzNWZiN2MzYWFhNGExOTk4ZjBhYzA3ZmEwOGY4Mw")
        )
    )
}
