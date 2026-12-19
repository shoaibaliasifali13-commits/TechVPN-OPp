package com.example.data

object ServerCatalog {
    val builtInServers: List<VpnServer> = listOf(
        // South Asia & Middle East
        VpnServer("pk-khi-1", "Pakistan", "PK", "Karachi", "🇵🇰", "PK-KHI-Edge-01", "khi01.free.techvpn.net", "198.51.100.11", 443, 24, 32, listOf("FASTEST", "GAMING"), region = "Asia"),
        VpnServer("pk-lhr-1", "Pakistan", "PK", "Lahore", "🇵🇰", "PK-LHR-Free-02", "lhr02.free.techvpn.net", "198.51.100.12", 51820, 29, 38, listOf("FASTEST"), region = "Asia"),
        VpnServer("in-bom-1", "India", "IN", "Mumbai", "🇮🇳", "IN-BOM-Turbo-01", "bom01.free.techvpn.net", "198.51.100.18", 443, 31, 44, listOf("FASTEST", "STREAMING"), region = "Asia"),
        VpnServer("in-del-1", "India", "IN", "New Delhi", "🇮🇳", "IN-DEL-Free-02", "del02.free.techvpn.net", "198.51.100.19", 1194, 36, 48, listOf("GAMING"), region = "Asia"),
        VpnServer("ae-dxb-1", "United Arab Emirates", "AE", "Dubai", "🇦🇪", "AE-DXB-Free-01", "dxb01.free.techvpn.net", "198.51.100.22", 443, 41, 35, listOf("FASTEST", "STREAMING"), region = "Middle East"),
        VpnServer("sa-ruh-1", "Saudi Arabia", "SA", "Riyadh", "🇸🇦", "SA-RUH-Edge-01", "ruh01.free.techvpn.net", "198.51.100.25", 51820, 46, 39, listOf("FASTEST"), region = "Middle East"),
        VpnServer("tr-ist-1", "Turkey", "TR", "Istanbul", "🇹🇷", "TR-IST-Free-01", "ist01.free.techvpn.net", "198.51.100.28", 443, 52, 41, listOf("STREAMING"), region = "Middle East"),
        VpnServer("bd-dac-1", "Bangladesh", "BD", "Dhaka", "🇧🇩", "BD-DAC-Free-01", "dac01.free.techvpn.net", "198.51.100.31", 443, 48, 46, listOf("FASTEST"), region = "Asia"),

        // Asia-Pacific
        VpnServer("sg-sin-1", "Singapore", "SG", "Singapore", "🇸🇬", "SG-SIN-Turbo-01", "sin01.free.techvpn.net", "198.51.100.41", 51820, 34, 29, listOf("FASTEST", "GAMING", "STREAMING"), region = "Asia-Pacific"),
        VpnServer("sg-sin-2", "Singapore", "SG", "Jurong", "🇸🇬", "SG-JUR-Free-02", "sin02.free.techvpn.net", "198.51.100.42", 443, 39, 36, listOf("P2P"), region = "Asia-Pacific"),
        VpnServer("jp-tyo-1", "Japan", "JP", "Tokyo", "🇯🇵", "JP-TYO-Stream-01", "tyo01.free.techvpn.net", "198.51.100.51", 443, 62, 42, listOf("STREAMING", "GAMING"), region = "Asia-Pacific"),
        VpnServer("jp-osa-1", "Japan", "JP", "Osaka", "🇯🇵", "JP-OSA-Free-02", "osa02.free.techvpn.net", "198.51.100.52", 51820, 68, 37, listOf("FASTEST"), region = "Asia-Pacific"),
        VpnServer("kr-icn-1", "South Korea", "KR", "Seoul", "🇰🇷", "KR-ICN-Game-01", "icn01.free.techvpn.net", "198.51.100.56", 51820, 64, 34, listOf("GAMING", "STREAMING"), region = "Asia-Pacific"),
        VpnServer("hk-hkg-1", "Hong Kong", "HK", "Hong Kong", "🇭🇰", "HK-HKG-Game-01", "hkg01.free.techvpn.net", "198.51.100.60", 443, 55, 49, listOf("GAMING", "P2P"), region = "Asia-Pacific"),
        VpnServer("my-kul-1", "Malaysia", "MY", "Kuala Lumpur", "🇲🇾", "MY-KUL-Fast-01", "kul01.free.techvpn.net", "198.51.100.63", 443, 44, 31, listOf("FASTEST"), region = "Asia-Pacific"),
        VpnServer("id-jkt-1", "Indonesia", "ID", "Jakarta", "🇮🇩", "ID-JKT-Free-01", "jkt01.free.techvpn.net", "198.51.100.66", 1194, 58, 43, listOf("STREAMING"), region = "Asia-Pacific"),
        VpnServer("th-bkk-1", "Thailand", "TH", "Bangkok", "🇹🇭", "TH-BKK-Free-01", "bkk01.free.techvpn.net", "198.51.100.69", 443, 53, 38, listOf("FASTEST"), region = "Asia-Pacific"),
        VpnServer("ph-mnl-1", "Philippines", "PH", "Manila", "🇵🇭", "PH-MNL-Free-01", "mnl01.free.techvpn.net", "198.51.100.72", 443, 74, 51, listOf("STREAMING"), region = "Asia-Pacific"),
        VpnServer("au-syd-1", "Australia", "AU", "Sydney", "🇦🇺", "AU-SYD-Fast-01", "syd01.free.techvpn.net", "198.51.100.75", 51820, 88, 33, listOf("STREAMING"), region = "Oceania"),
        VpnServer("nz-akl-1", "New Zealand", "NZ", "Auckland", "🇳🇿", "NZ-AKL-Free-01", "akl01.free.techvpn.net", "198.51.100.78", 443, 102, 27, listOf("STREAMING"), region = "Oceania"),

        // Europe
        VpnServer("uk-lon-1", "United Kingdom", "GB", "London", "🇬🇧", "UK-LON-Stream-01", "lon01.free.techvpn.net", "198.51.100.81", 51820, 58, 40, listOf("STREAMING", "FASTEST"), region = "Europe"),
        VpnServer("uk-man-1", "United Kingdom", "GB", "Manchester", "🇬🇧", "UK-MAN-Free-02", "man02.free.techvpn.net", "198.51.100.82", 443, 63, 35, listOf("P2P"), region = "Europe"),
        VpnServer("de-fra-1", "Germany", "DE", "Frankfurt", "🇩🇪", "DE-FRA-Core-01", "fra01.free.techvpn.net", "198.51.100.86", 51820, 54, 28, listOf("FASTEST", "P2P", "GAMING"), region = "Europe"),
        VpnServer("de-ber-1", "Germany", "DE", "Berlin", "🇩🇪", "DE-BER-Free-02", "ber02.free.techvpn.net", "198.51.100.87", 443, 59, 36, listOf("STREAMING"), region = "Europe"),
        VpnServer("nl-ams-1", "Netherlands", "NL", "Amsterdam", "🇳🇱", "NL-AMS-Core-01", "ams01.free.techvpn.net", "198.51.100.91", 51820, 56, 30, listOf("P2P", "FASTEST"), region = "Europe"),
        VpnServer("fr-par-1", "France", "FR", "Paris", "🇫🇷", "FR-PAR-Free-01", "par01.free.techvpn.net", "198.51.100.94", 443, 61, 42, listOf("STREAMING"), region = "Europe"),
        VpnServer("ch-zrh-1", "Switzerland", "CH", "Zurich", "🇨🇭", "CH-ZRH-Safe-01", "zrh01.free.techvpn.net", "198.51.100.97", 51820, 62, 24, listOf("P2P", "FASTEST"), region = "Europe"),
        VpnServer("se-sto-1", "Sweden", "SE", "Stockholm", "🇸🇪", "SE-STO-Free-01", "sto01.free.techvpn.net", "198.51.100.101", 443, 71, 29, listOf("P2P"), region = "Europe"),
        VpnServer("no-osl-1", "Norway", "NO", "Oslo", "🇳🇴", "NO-OSL-Safe-01", "osl01.free.techvpn.net", "198.51.100.104", 51820, 74, 26, listOf("P2P"), region = "Europe"),
        VpnServer("it-mil-1", "Italy", "IT", "Milan", "🇮🇹", "IT-MIL-Fast-01", "mil01.free.techvpn.net", "198.51.100.107", 443, 66, 38, listOf("STREAMING"), region = "Europe"),
        VpnServer("es-mad-1", "Spain", "ES", "Madrid", "🇪🇸", "ES-MAD-Free-01", "mad01.free.techvpn.net", "198.51.100.110", 443, 69, 44, listOf("STREAMING"), region = "Europe"),
        VpnServer("pl-waw-1", "Poland", "PL", "Warsaw", "🇵🇱", "PL-WAW-Fast-01", "waw01.free.techvpn.net", "198.51.100.113", 51820, 64, 33, listOf("GAMING"), region = "Europe"),
        VpnServer("ie-dub-1", "Ireland", "IE", "Dublin", "🇮🇪", "IE-DUB-Free-01", "dub01.free.techvpn.net", "198.51.100.116", 443, 67, 32, listOf("STREAMING"), region = "Europe"),
        VpnServer("fi-hel-1", "Finland", "FI", "Helsinki", "🇫🇮", "FI-HEL-Safe-01", "hel01.free.techvpn.net", "198.51.100.119", 51820, 76, 25, listOf("P2P"), region = "Europe"),

        // Americas & Africa
        VpnServer("us-nyc-1", "United States", "US", "New York", "🇺🇸", "US-NY-Turbo-01", "nyc01.free.techvpn.net", "198.51.100.131", 51820, 79, 45, listOf("STREAMING", "FASTEST"), region = "Americas"),
        VpnServer("us-lax-1", "United States", "US", "Los Angeles", "🇺🇸", "US-LA-Stream-02", "lax02.free.techvpn.net", "198.51.100.132", 443, 94, 48, listOf("STREAMING", "GAMING"), region = "Americas"),
        VpnServer("us-chi-1", "United States", "US", "Chicago", "🇺🇸", "US-CHI-Free-03", "chi03.free.techvpn.net", "198.51.100.133", 1194, 86, 39, listOf("P2P"), region = "Americas"),
        VpnServer("us-mia-1", "United States", "US", "Miami", "🇺🇸", "US-MIA-Fast-04", "mia04.free.techvpn.net", "198.51.100.134", 51820, 91, 36, listOf("STREAMING"), region = "Americas"),
        VpnServer("ca-tor-1", "Canada", "CA", "Toronto", "🇨🇦", "CA-TOR-Free-01", "tor01.free.techvpn.net", "198.51.100.141", 51820, 84, 31, listOf("STREAMING", "P2P"), region = "Americas"),
        VpnServer("ca-van-1", "Canada", "CA", "Vancouver", "🇨🇦", "CA-VAN-Free-02", "van02.free.techvpn.net", "198.51.100.142", 443, 98, 29, listOf("P2P"), region = "Americas"),
        VpnServer("br-gru-1", "Brazil", "BR", "São Paulo", "🇧🇷", "BR-GRU-Free-01", "gru01.free.techvpn.net", "198.51.100.151", 443, 138, 43, listOf("STREAMING"), region = "Americas"),
        VpnServer("mx-mex-1", "Mexico", "MX", "Mexico City", "🇲🇽", "MX-MEX-Free-01", "mex01.free.techvpn.net", "198.51.100.154", 443, 122, 39, listOf("STREAMING"), region = "Americas"),
        VpnServer("za-jnb-1", "South Africa", "ZA", "Johannesburg", "🇿🇦", "ZA-JNB-Free-01", "jnb01.free.techvpn.net", "198.51.100.161", 443, 118, 28, listOf("FASTEST"), region = "Africa"),
        VpnServer("eg-cai-1", "Egypt", "EG", "Cairo", "🇪🇬", "EG-CAI-Free-01", "cai01.free.techvpn.net", "198.51.100.164", 443, 72, 47, listOf("STREAMING"), region = "Africa")
    )

    fun bestServer(allServers: List<VpnServer>): VpnServer {
        return allServers.minByOrNull { it.pingMs + (it.loadPercent / 3) }
            ?: builtInServers.first()
    }
}
