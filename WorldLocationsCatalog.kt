package com.example.data

data class CityLocation(
  val country: String,
  val countryCode: String,
  val city: String,
  val latitude: Double,
  val longitude: Double,
  val timeZoneId: String,
)

object WorldLocationsCatalog {
  val allCities: List<CityLocation> = listOf(
    // Saudi Arabia
    CityLocation("Saudi Arabia", "SA", "Makkah", 21.4225, 39.8262, "Asia/Riyadh"),
    CityLocation("Saudi Arabia", "SA", "Madinah", 24.5247, 39.5692, "Asia/Riyadh"),
    CityLocation("Saudi Arabia", "SA", "Riyadh", 24.7136, 46.6753, "Asia/Riyadh"),
    CityLocation("Saudi Arabia", "SA", "Jeddah", 21.4858, 39.1925, "Asia/Riyadh"),
    // Nigeria
    CityLocation("Nigeria", "NG", "Lagos", 6.5244, 3.3792, "Africa/Lagos"),
    CityLocation("Nigeria", "NG", "Abuja", 9.0765, 7.3986, "Africa/Lagos"),
    CityLocation("Nigeria", "NG", "Kano", 12.0022, 8.5920, "Africa/Lagos"),
    CityLocation("Nigeria", "NG", "Ibadan", 7.3775, 3.9470, "Africa/Lagos"),
    CityLocation("Nigeria", "NG", "Kaduna", 10.5105, 7.4165, "Africa/Lagos"),
    CityLocation("Nigeria", "NG", "Ilorin", 8.4799, 4.5418, "Africa/Lagos"),
    CityLocation("Nigeria", "NG", "Sokoto", 13.0059, 5.2476, "Africa/Lagos"),
    CityLocation("Nigeria", "NG", "Port Harcourt", 4.8156, 7.0498, "Africa/Lagos"),
    // United Arab Emirates
    CityLocation("United Arab Emirates", "AE", "Dubai", 25.2048, 55.2708, "Asia/Dubai"),
    CityLocation("United Arab Emirates", "AE", "Abu Dhabi", 24.4539, 54.3773, "Asia/Dubai"),
    // Egypt
    CityLocation("Egypt", "EG", "Cairo", 30.0444, 31.2357, "Africa/Cairo"),
    CityLocation("Egypt", "EG", "Alexandria", 31.2001, 29.9187, "Africa/Cairo"),
    // Morocco
    CityLocation("Morocco", "MA", "Casablanca", 33.5731, -7.5898, "Africa/Casablanca"),
    CityLocation("Morocco", "MA", "Fez", 34.0181, -5.0078, "Africa/Casablanca"),
    CityLocation("Morocco", "MA", "Rabat", 34.0209, -6.8416, "Africa/Casablanca"),
    // Algeria & Tunisia
    CityLocation("Algeria", "DZ", "Algiers", 36.7538, 3.0588, "Africa/Algiers"),
    CityLocation("Tunisia", "TN", "Tunis", 36.8065, 10.1815, "Africa/Tunis"),
    // Senegal, Ghana, Kenya, South Africa, Ethiopia, Sudan
    CityLocation("Senegal", "SN", "Dakar", 14.7167, -17.4677, "Africa/Dakar"),
    CityLocation("Ghana", "GH", "Accra", 5.6037, -0.1870, "Africa/Accra"),
    CityLocation("Kenya", "KE", "Nairobi", -1.2921, 36.8219, "Africa/Nairobi"),
    CityLocation("Ethiopia", "ET", "Addis Ababa", 9.0320, 38.7469, "Africa/Addis_Ababa"),
    CityLocation("Sudan", "SD", "Khartoum", 15.5007, 32.5599, "Africa/Khartoum"),
    CityLocation("South Africa", "ZA", "Johannesburg", -26.2041, 28.0473, "Africa/Johannesburg"),
    CityLocation("South Africa", "ZA", "Cape Town", -33.9249, 18.4241, "Africa/Johannesburg"),
    // Turkey
    CityLocation("Turkey", "TR", "Istanbul", 41.0082, 28.9784, "Europe/Istanbul"),
    CityLocation("Turkey", "TR", "Ankara", 39.9334, 32.8597, "Europe/Istanbul"),
    CityLocation("Turkey", "TR", "Konya", 37.8746, 32.4932, "Europe/Istanbul"),
    // Middle East & Levant
    CityLocation("Qatar", "QA", "Doha", 25.2854, 51.5310, "Asia/Qatar"),
    CityLocation("Kuwait", "KW", "Kuwait City", 29.3759, 47.9774, "Asia/Kuwait"),
    CityLocation("Oman", "OM", "Muscat", 23.5880, 58.3829, "Asia/Muscat"),
    CityLocation("Jordan", "JO", "Amman", 31.9454, 35.9284, "Asia/Amman"),
    CityLocation("Palestine", "PS", "Jerusalem", 31.7683, 35.2137, "Asia/Jerusalem"),
    CityLocation("Iraq", "IQ", "Baghdad", 33.3152, 44.3661, "Asia/Baghdad"),
    CityLocation("Iran", "IR", "Tehran", 35.6892, 51.3890, "Asia/Tehran"),
    // South & Southeast Asia
    CityLocation("Pakistan", "PK", "Karachi", 24.8607, 67.0011, "Asia/Karachi"),
    CityLocation("Pakistan", "PK", "Lahore", 31.5204, 74.3587, "Asia/Karachi"),
    CityLocation("Pakistan", "PK", "Islamabad", 33.6844, 73.0479, "Asia/Karachi"),
    CityLocation("India", "IN", "New Delhi", 28.6139, 77.2090, "Asia/Kolkata"),
    CityLocation("India", "IN", "Mumbai", 19.0760, 72.8777, "Asia/Kolkata"),
    CityLocation("India", "IN", "Hyderabad", 17.3850, 78.4867, "Asia/Kolkata"),
    CityLocation("Bangladesh", "BD", "Dhaka", 23.8103, 90.4125, "Asia/Dhaka"),
    CityLocation("Malaysia", "MY", "Kuala Lumpur", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
    CityLocation("Indonesia", "ID", "Jakarta", -6.2088, 106.8456, "Asia/Jakarta"),
    CityLocation("Indonesia", "ID", "Surabaya", -7.2575, 112.7521, "Asia/Jakarta"),
    CityLocation("Singapore", "SG", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
    CityLocation("Brunei", "BN", "Bandar Seri Begawan", 4.9031, 114.9398, "Asia/Brunei"),
    // East Asia
    CityLocation("China", "CN", "Beijing", 39.9042, 116.4074, "Asia/Shanghai"),
    CityLocation("China", "CN", "Shanghai", 31.2304, 121.4737, "Asia/Shanghai"),
    CityLocation("Japan", "JP", "Tokyo", 35.6762, 139.6503, "Asia/Tokyo"),
    CityLocation("South Korea", "KR", "Seoul", 37.5665, 126.9780, "Asia/Seoul"),
    // Europe
    CityLocation("United Kingdom", "GB", "London", 51.5074, -0.1278, "Europe/London"),
    CityLocation("United Kingdom", "GB", "Birmingham", 52.4862, -1.8904, "Europe/London"),
    CityLocation("United Kingdom", "GB", "Manchester", 53.4808, -2.2426, "Europe/London"),
    CityLocation("France", "FR", "Paris", 48.8566, 2.3522, "Europe/Paris"),
    CityLocation("France", "FR", "Marseille", 43.2965, 5.3698, "Europe/Paris"),
    CityLocation("Germany", "DE", "Berlin", 52.5200, 13.4050, "Europe/Berlin"),
    CityLocation("Germany", "DE", "Frankfurt", 50.1109, 8.6821, "Europe/Berlin"),
    CityLocation("Spain", "ES", "Madrid", 40.4168, -3.7038, "Europe/Madrid"),
    CityLocation("Spain", "ES", "Cordoba", 37.8882, -4.7794, "Europe/Madrid"),
    CityLocation("Italy", "IT", "Rome", 41.9028, 12.4964, "Europe/Rome"),
    CityLocation("Netherlands", "NL", "Amsterdam", 52.3676, 4.9041, "Europe/Amsterdam"),
    CityLocation("Belgium", "BE", "Brussels", 50.8503, 4.3517, "Europe/Brussels"),
    CityLocation("Switzerland", "CH", "Zurich", 47.3769, 8.5417, "Europe/Zurich"),
    CityLocation("Sweden", "SE", "Stockholm", 59.3293, 18.0686, "Europe/Stockholm"),
    CityLocation("Russia", "RU", "Moscow", 55.7558, 37.6173, "Europe/Moscow"),
    // Americas
    CityLocation("United States", "US", "New York", 40.7128, -74.0060, "America/New_York"),
    CityLocation("United States", "US", "Chicago", 41.8781, -87.6298, "America/Chicago"),
    CityLocation("United States", "US", "Houston", 29.7604, -95.3698, "America/Chicago"),
    CityLocation("United States", "US", "Los Angeles", 34.0522, -118.2437, "America/Los_Angeles"),
    CityLocation("United States", "US", "Washington D.C.", 38.9072, -77.0369, "America/New_York"),
    CityLocation("Canada", "CA", "Toronto", 43.6532, -79.3832, "America/Toronto"),
    CityLocation("Canada", "CA", "Montreal", 45.5017, -73.5673, "America/Toronto"),
    CityLocation("Canada", "CA", "Vancouver", 49.2827, -123.1207, "America/Vancouver"),
    CityLocation("Brazil", "BR", "Sao Paulo", -23.5505, -46.6333, "America/Sao_Paulo"),
    CityLocation("Mexico", "MX", "Mexico City", 19.4326, -99.1332, "America/Mexico_City"),
    CityLocation("Argentina", "AR", "Buenos Aires", -34.6037, -58.3816, "America/Argentina/Buenos_Aires"),
    // Oceania
    CityLocation("Australia", "AU", "Sydney", -33.8688, 151.2093, "Australia/Sydney"),
    CityLocation("Australia", "AU", "Melbourne", -37.8136, 144.9631, "Australia/Melbourne"),
    CityLocation("New Zealand", "NZ", "Auckland", -36.8509, 174.7645, "Pacific/Auckland"),
  )

  val countries: List<String> by lazy {
    allCities.map { it.country }.distinct().sorted()
  }

  fun citiesForCountry(country: String): List<CityLocation> =
    allCities.filter { it.country == country }

  val defaultCity: CityLocation = allCities.first { it.city == "Makkah" }
}
